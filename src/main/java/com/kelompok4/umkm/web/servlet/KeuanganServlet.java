package com.kelompok4.umkm.web.servlet;

import com.kelompok4.umkm.akun.Pengguna;
import com.kelompok4.umkm.akun.Periode;
import com.kelompok4.umkm.dao.MetodePembayaranDao;
import com.kelompok4.umkm.enums.JenisTransaksi;
import com.kelompok4.umkm.keuangan.PengelolaKeuangan;
import com.kelompok4.umkm.keuangan.RingkasanKas;
import com.kelompok4.umkm.transaksi.MetodePembayaran;
import com.kelompok4.umkm.transaksi.Transaksi;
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
 * Controller Catatan Keuangan & Ringkasan Kas (khusus Owner - Fitur 5).
 */
@WebServlet("/keuangan")
public class KeuanganServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        LocalDate hariIni = LocalDate.now();
        String mode = request.getParameter("mode");
        if (mode == null || mode.isEmpty()) {
            mode = "bulanan";
        }
        int bulan = WebHelper.parseInt(request.getParameter("bulan"), hariIni.getMonthValue());
        int tahun = WebHelper.parseInt(request.getParameter("tahun"), hariIni.getYear());

        Periode periode;
        if ("tahunan".equals(mode)) {
            periode = Periode.tahunan(tahun);
        } else {
            mode = "bulanan";
            periode = Periode.bulanan(bulan, tahun);
        }
        if (!periode.isValid()) {
            periode = Periode.bulanan(hariIni.getMonthValue(), hariIni.getYear());
            bulan = hariIni.getMonthValue();
            tahun = hariIni.getYear();
        }

        JenisTransaksi jenisFilter = JenisTransaksi.fromLabel(request.getParameter("jenis"));

        PengelolaKeuangan pengelola = new PengelolaKeuangan();
        RingkasanKas ringkasan = pengelola.hitungRingkasan(periode);
        List<Transaksi> daftarKeuangan = pengelola.riwayat(periode, jenisFilter);
        List<MetodePembayaran> metodeAktif = new MetodePembayaranDao().ambilSemuaAktif();

        request.setAttribute("activeNav", "Keuangan");
        request.setAttribute("mode", mode);
        request.setAttribute("bulan", bulan);
        request.setAttribute("tahun", tahun);
        request.setAttribute("jenisTerpilih", jenisFilter != null ? jenisFilter.getLabel() : "");
        request.setAttribute("ringkasan", ringkasan);
        request.setAttribute("daftarKeuangan", daftarKeuangan);
        request.setAttribute("metodeAktif", metodeAktif);
        request.setAttribute("daftarJenis", JenisTransaksi.values());
        request.setAttribute("hariIniStr", hariIni.toString());
        request.getRequestDispatcher("/WEB-INF/views/keuangan.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        Pengguna aktif = WebHelper.getPenggunaAktif(request);
        String aksi = request.getParameter("aksi");
        PengelolaKeuangan pengelola = new PengelolaKeuangan();
        MetodePembayaranDao metodeDao = new MetodePembayaranDao();
        String hasil;

        if ("tambah".equals(aksi)) {
            LocalDate tanggal = WebHelper.parseDate(request.getParameter("tanggal"), null);
            JenisTransaksi jenis = JenisTransaksi.fromLabel(request.getParameter("jenis"));
            String kategori = request.getParameter("kategori");
            double total = WebHelper.parseDouble(request.getParameter("total"), 0);
            String ket = request.getParameter("keterangan");
            int idMetode = WebHelper.parseInt(request.getParameter("idMetodePembayaran"), 0);
            MetodePembayaran metode = metodeDao.cariById(idMetode);
            hasil = pengelola.tambahCatatan(tanggal, jenis, kategori, total, ket, metode, aktif.getIdPengguna());
        } else if ("ubah".equals(aksi)) {
            int id = WebHelper.parseInt(request.getParameter("idTransaksi"), 0);
            LocalDate tanggal = WebHelper.parseDate(request.getParameter("tanggal"), null);
            String kategori = request.getParameter("kategori");
            double total = WebHelper.parseDouble(request.getParameter("total"), 0);
            String ket = request.getParameter("keterangan");
            int idMetode = WebHelper.parseInt(request.getParameter("idMetodePembayaran"), 0);
            MetodePembayaran metode = metodeDao.cariById(idMetode);
            hasil = pengelola.ubahCatatan(id, tanggal, kategori, total, ket, metode);
        } else if ("hapus".equals(aksi)) {
            int id = WebHelper.parseInt(request.getParameter("idTransaksi"), 0);
            hasil = pengelola.hapusCatatan(id);
        } else {
            hasil = "Aksi keuangan tidak dikenali.";
        }

        WebHelper.setFlashHasil(request, hasil);
        response.sendRedirect(request.getContextPath() + "/keuangan");
    }
}
