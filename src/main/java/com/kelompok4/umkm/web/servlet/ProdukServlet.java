package com.kelompok4.umkm.web.servlet;

import com.kelompok4.umkm.akun.Pengguna;
import com.kelompok4.umkm.enums.KondisiStok;
import com.kelompok4.umkm.enums.Role;
import com.kelompok4.umkm.enums.Status;
import com.kelompok4.umkm.produk.Produk;
import com.kelompok4.umkm.produk.ProdukManager;
import com.kelompok4.umkm.web.util.WebHelper;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Controller Produk & Stok (Fitur 2).
 * Owner dapat mengelola master produk + penyesuaian stok; Employee dapat memantau dan menyesuaikan stok.
 */
@WebServlet("/produk")
public class ProdukServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String kataKunci = request.getParameter("q");
        KondisiStok kondisi = KondisiStok.fromLabel(request.getParameter("kondisi"));

        ProdukManager manager = new ProdukManager();
        List<Produk> daftarProduk = manager.cariProduk(kataKunci, kondisi);

        request.setAttribute("activeNav", "Produk");
        request.setAttribute("daftarProduk", daftarProduk);
        request.setAttribute("q", kataKunci != null ? kataKunci : "");
        request.setAttribute("kondisiTerpilih", kondisi != null ? kondisi.getLabel() : "");
        request.setAttribute("daftarKondisi", KondisiStok.values());
        request.setAttribute("daftarStatus", Status.values());
        request.getRequestDispatcher("/WEB-INF/views/produk.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        Pengguna aktif = WebHelper.getPenggunaAktif(request);
        String aksi = request.getParameter("aksi");
        ProdukManager manager = new ProdukManager();
        String hasil;

        if ("sesuaikan".equals(aksi)) {
            int id = WebHelper.parseInt(request.getParameter("idProduk"), 0);
            int stokBaru = WebHelper.parseInt(request.getParameter("stokBaru"), -1);
            String alasan = request.getParameter("alasanPerubahan");
            hasil = manager.sesuaikanStok(id, stokBaru, alasan, aktif.getIdPengguna());
        } else if (aktif.getRole() != Role.OWNER) {
            hasil = "Hanya Owner yang berhak menambah, mengubah, atau menghapus produk.";
        } else if ("tambah".equals(aksi)) {
            String nama = request.getParameter("namaProduk");
            double harga = WebHelper.parseDouble(request.getParameter("hargaSatuan"), 0);
            String satuan = request.getParameter("satuan");
            int stokAwal = WebHelper.parseInt(request.getParameter("stokAwal"), -1);
            int batasMin = WebHelper.parseInt(request.getParameter("batasMinimum"), -1);
            hasil = manager.tambahProduk(nama, harga, satuan, stokAwal, batasMin, aktif.getIdPengguna());
        } else if ("ubah".equals(aksi)) {
            int id = WebHelper.parseInt(request.getParameter("idProduk"), 0);
            String nama = request.getParameter("namaProduk");
            double harga = WebHelper.parseDouble(request.getParameter("hargaSatuan"), 0);
            String satuan = request.getParameter("satuan");
            Status status = Status.fromLabel(request.getParameter("status"));
            int batasMin = WebHelper.parseInt(request.getParameter("batasMinimum"), -1);
            hasil = manager.ubahProduk(id, nama, harga, satuan, status, batasMin);
        } else if ("hapus".equals(aksi)) {
            int id = WebHelper.parseInt(request.getParameter("idProduk"), 0);
            hasil = manager.hapusProduk(id);
        } else {
            hasil = "Aksi produk tidak dikenali.";
        }

        WebHelper.setFlashHasil(request, hasil);
        response.sendRedirect(request.getContextPath() + "/produk");
    }
}
