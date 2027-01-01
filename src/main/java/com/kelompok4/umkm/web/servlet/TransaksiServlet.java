package com.kelompok4.umkm.web.servlet;

import com.kelompok4.umkm.akun.Pengguna;
import com.kelompok4.umkm.akun.Periode;
import com.kelompok4.umkm.enums.Role;
import com.kelompok4.umkm.transaksi.PengelolaTransaksi;
import com.kelompok4.umkm.transaksi.Struk;
import com.kelompok4.umkm.transaksi.TransaksiPenjualan;
import com.kelompok4.umkm.web.util.WebHelper;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/**
 * Controller Riwayat Transaksi Penjualan, Ubah/Hapus Transaksi (Owner), dan Cetak Struk (Fitur 4).
 */
@WebServlet("/transaksi")
public class TransaksiServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Pengguna aktif = WebHelper.getPenggunaAktif(request);
        PengelolaTransaksi pengelola = new PengelolaTransaksi();

        int idStruk = WebHelper.parseInt(request.getParameter("struk"), 0);
        if (idStruk > 0) {
            TransaksiPenjualan trx = pengelola.cariById(idStruk);
            if (trx == null) {
                WebHelper.setFlashError(request, "Transaksi #" + idStruk + " tidak ditemukan.");
                response.sendRedirect(request.getContextPath() + "/transaksi");
                return;
            }
            Struk struk = new Struk(trx, trx.getNamaPengguna());
            request.setAttribute("activeNav", "Riwayat Transaksi");
            request.setAttribute("struk", struk);
            request.getRequestDispatcher("/WEB-INF/views/struk.jsp").forward(request, response);
            return;
        }

        LocalDate hariIni = LocalDate.now();
        LocalDate defaultAwal = hariIni.withDayOfMonth(1);
        LocalDate tanggalAwal = WebHelper.parseDate(request.getParameter("tanggalAwal"), defaultAwal);
        LocalDate tanggalAkhir = WebHelper.parseDate(request.getParameter("tanggalAkhir"), hariIni);
        Periode periode = new Periode(tanggalAwal, tanggalAkhir);
        if (!periode.isValid()) {
            WebHelper.setFlashError(request, "Tanggal awal tidak boleh melebihi tanggal akhir.");
            periode = new Periode(defaultAwal, hariIni);
        }

        List<TransaksiPenjualan> riwayat = pengelola.riwayat(periode, aktif);
        double totalNilai = 0;
        for (TransaksiPenjualan t : riwayat) {
            totalNilai += t.getTotal();
        }

        request.setAttribute("activeNav", "Riwayat Transaksi");
        request.setAttribute("riwayat", riwayat);
        request.setAttribute("totalNilai", totalNilai);
        request.setAttribute("tanggalAwal", periode.getTanggalAwal().toString());
        request.setAttribute("tanggalAkhir", periode.getTanggalAkhir().toString());
        request.getRequestDispatcher("/WEB-INF/views/transaksi.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        Pengguna aktif = WebHelper.getPenggunaAktif(request);
        if (aktif.getRole() != Role.OWNER) {
            WebHelper.setFlashError(request, "Hanya Owner yang berhak mengubah atau menghapus transaksi.");
            response.sendRedirect(request.getContextPath() + "/transaksi");
            return;
        }

        String aksi = request.getParameter("aksi");
        PengelolaTransaksi pengelola = new PengelolaTransaksi();
        String hasil;

        if ("ubah".equals(aksi)) {
            int idTransaksi = WebHelper.parseInt(request.getParameter("idTransaksi"), 0);
            int idProduk = WebHelper.parseInt(request.getParameter("idProduk"), 0);
            int jumlahBaru = WebHelper.parseInt(request.getParameter("jumlahBaru"), 0);
            hasil = pengelola.ubahTransaksi(idTransaksi, idProduk, jumlahBaru);
        } else if ("hapus".equals(aksi)) {
            int idTransaksi = WebHelper.parseInt(request.getParameter("idTransaksi"), 0);
            hasil = pengelola.hapusTransaksi(idTransaksi);
        } else {
            hasil = "Aksi transaksi tidak dikenali.";
        }

        WebHelper.setFlashHasil(request, hasil);
        response.sendRedirect(request.getContextPath() + "/transaksi");
    }
}
