package com.kelompok4.umkm.web.servlet;

import com.kelompok4.umkm.akun.Pengguna;
import com.kelompok4.umkm.akun.Periode;
import com.kelompok4.umkm.analisis.AnalisisData;
import com.kelompok4.umkm.analisis.HasilAnalisis;
import com.kelompok4.umkm.analisis.UmkmAssistant;
import com.kelompok4.umkm.bahan.BahanManager;
import com.kelompok4.umkm.dao.MetodePembayaranDao;
import com.kelompok4.umkm.produk.Produk;
import com.kelompok4.umkm.produk.ProdukManager;
import com.kelompok4.umkm.transaksi.DetailTransaksi;
import com.kelompok4.umkm.transaksi.MetodePembayaran;
import com.kelompok4.umkm.transaksi.PengelolaTransaksi;
import com.kelompok4.umkm.transaksi.Struk;
import com.kelompok4.umkm.transaksi.TransaksiPenjualan;
import com.kelompok4.umkm.web.util.WebHelper;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/**
 * Controller Kasir Penjualan (POS) - mengelola keranjang TransaksiPenjualan,
 * validasi stok produk + resep bahan baku, simpan atomik, cetak Struk, dan evaluasi UmkmAssistant (Fitur 4).
 */
@WebServlet("/kasir")
public class KasirServlet extends HttpServlet {

    private static final String SESSION_CART_KEY = "keranjangKasir";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        ProdukManager produkManager = new ProdukManager();
        BahanManager bahanManager = new BahanManager();
        MetodePembayaranDao metodeDao = new MetodePembayaranDao();

        TransaksiPenjualan keranjang = ambilAtauBuatKeranjang(request.getSession());
        sinkronkanHargaKeranjang(keranjang, produkManager);

        List<Produk> produkAktif = produkManager.getProdukAktif();
        List<MetodePembayaran> metodeAktif = metodeDao.ambilSemuaAktif();

        request.setAttribute("activeNav", "Kasir");
        request.setAttribute("produkAktif", produkAktif);
        request.setAttribute("metodeAktif", metodeAktif);
        request.setAttribute("keranjang", keranjang);
        request.setAttribute("semuaResep", bahanManager.ambilSemuaResep());
        request.getRequestDispatcher("/WEB-INF/views/kasir.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Pengguna aktif = WebHelper.getPenggunaAktif(request);
        String aksi = request.getParameter("aksi");

        ProdukManager produkManager = new ProdukManager();
        BahanManager bahanManager = new BahanManager();
        PengelolaTransaksi pengelola = new PengelolaTransaksi(produkManager, bahanManager);
        HttpSession session = request.getSession();
        TransaksiPenjualan keranjang = ambilAtauBuatKeranjang(session);

        if ("tambahItem".equals(aksi)) {
            int idProduk = WebHelper.parseInt(request.getParameter("idProduk"), 0);
            int jumlah = WebHelper.parseInt(request.getParameter("jumlah"), 0);
            Produk produk = produkManager.cariById(idProduk);
            if (produk == null || !produk.isAktif()) {
                WebHelper.setFlashError(request, "Produk tidak ditemukan atau berstatus Nonaktif.");
            } else if (jumlah <= 0) {
                WebHelper.setFlashError(request, "Jumlah produk harus lebih dari 0.");
            } else {
                keranjang.tambahItem(produk, jumlah);
                String cekStok = pengelola.validasiStok(keranjang);
                if (!cekStok.isEmpty()) {
                    WebHelper.setFlashError(request, "Peringatan stok: " + cekStok);
                } else {
                    WebHelper.setFlashSukses(request, jumlah + " " + produk.getSatuan() + " '" + produk.getNamaProduk() + "' ditambahkan ke keranjang.");
                }
            }
            response.sendRedirect(request.getContextPath() + "/kasir");
            return;
        }

        if ("ubahJumlah".equals(aksi)) {
            int idProduk = WebHelper.parseInt(request.getParameter("idProduk"), 0);
            int jumlahBaru = WebHelper.parseInt(request.getParameter("jumlah"), 0);
            if (jumlahBaru <= 0) {
                keranjang.hapusItem(idProduk);
                WebHelper.setFlashSukses(request, "Item dihapus dari keranjang.");
            } else {
                for (DetailTransaksi d : keranjang.getDetail()) {
                    if (d.getProduk() != null && d.getProduk().getIdProduk() == idProduk) {
                        d.ubahJumlah(jumlahBaru);
                    }
                }
                keranjang.hitungTotal();
                String cekStok = pengelola.validasiStok(keranjang);
                if (!cekStok.isEmpty()) {
                    WebHelper.setFlashError(request, "Peringatan stok: " + cekStok);
                } else {
                    WebHelper.setFlashSukses(request, "Jumlah item keranjang diperbarui.");
                }
            }
            response.sendRedirect(request.getContextPath() + "/kasir");
            return;
        }

        if ("hapusItem".equals(aksi)) {
            int idProduk = WebHelper.parseInt(request.getParameter("idProduk"), 0);
            keranjang.hapusItem(idProduk);
            WebHelper.setFlashSukses(request, "Item dihapus dari keranjang.");
            response.sendRedirect(request.getContextPath() + "/kasir");
            return;
        }

        if ("kosongkan".equals(aksi)) {
            session.setAttribute(SESSION_CART_KEY, pengelola.buatTransaksiBaru());
            WebHelper.setFlashSukses(request, "Keranjang kasir dikosongkan.");
            response.sendRedirect(request.getContextPath() + "/kasir");
            return;
        }

        if ("simpan".equals(aksi)) {
            int idMetode = WebHelper.parseInt(request.getParameter("idMetodePembayaran"), 0);
            String keterangan = request.getParameter("keterangan");
            keranjang.setKeterangan(keterangan != null && !keterangan.trim().isEmpty() ? keterangan.trim() : null);

            MetodePembayaran metode = new MetodePembayaranDao().cariById(idMetode);
            try {
                Struk struk = pengelola.simpanTransaksi(keranjang, metode, aktif);

                // Evaluasi otomatis aturan UMKM Assistant setelah transaksi tersimpan
                LocalDate hariIni = LocalDate.now();
                Periode periodeBulan = Periode.bulanan(hariIni.getMonthValue(), hariIni.getYear());
                HasilAnalisis hasilAnalisis = new AnalisisData(periodeBulan).jalankan();
                new UmkmAssistant().proses(hasilAnalisis, struk.getTransaksi());

                session.setAttribute(SESSION_CART_KEY, pengelola.buatTransaksiBaru());
                request.setAttribute("activeNav", "Kasir");
                request.setAttribute("struk", struk);
                request.getRequestDispatcher("/WEB-INF/views/struk.jsp").forward(request, response);
            } catch (IllegalArgumentException ex) {
                WebHelper.setFlashError(request, ex.getMessage());
                response.sendRedirect(request.getContextPath() + "/kasir");
            }
            return;
        }

        response.sendRedirect(request.getContextPath() + "/kasir");
    }

    private TransaksiPenjualan ambilAtauBuatKeranjang(HttpSession session) {
        Object obj = session.getAttribute(SESSION_CART_KEY);
        if (obj instanceof TransaksiPenjualan) {
            return (TransaksiPenjualan) obj;
        }
        TransaksiPenjualan baru = new PengelolaTransaksi().buatTransaksiBaru();
        session.setAttribute(SESSION_CART_KEY, baru);
        return baru;
    }

    private void sinkronkanHargaKeranjang(TransaksiPenjualan keranjang, ProdukManager produkManager) {
        for (DetailTransaksi d : keranjang.getDetail()) {
            if (d.getProduk() != null) {
                Produk terbaru = produkManager.cariById(d.getProduk().getIdProduk());
                if (terbaru != null) {
                    d.setProduk(terbaru);
                    d.setHargaSatuan(terbaru.getHargaSatuan());
                    d.hitungSubtotal();
                }
            }
        }
        keranjang.hitungTotal();
    }
}
