package com.kelompok4.umkm.web.servlet;

import com.kelompok4.umkm.akun.Periode;
import com.kelompok4.umkm.analisis.AnalisisData;
import com.kelompok4.umkm.analisis.AturanInsight;
import com.kelompok4.umkm.analisis.HasilAnalisis;
import com.kelompok4.umkm.analisis.Insight;
import com.kelompok4.umkm.analisis.UmkmAssistant;
import com.kelompok4.umkm.dao.TransaksiDao;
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
 * Controller Analisis Data & Mesin Insight Rule-Based UMKM Assistant (khusus Owner - Fitur 6).
 */
@WebServlet("/analisis")
public class AnalisisServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        LocalDate hariIni = LocalDate.now();
        LocalDate defaultAwal = hariIni.withDayOfMonth(1);
        LocalDate tanggalAwal = WebHelper.parseDate(request.getParameter("tanggalAwal"), defaultAwal);
        LocalDate tanggalAkhir = WebHelper.parseDate(request.getParameter("tanggalAkhir"), hariIni);
        Periode periode = new Periode(tanggalAwal, tanggalAkhir);
        if (!periode.isValid()) {
            WebHelper.setFlashError(request, "Tanggal awal tidak boleh melebihi tanggal akhir.");
            periode = new Periode(defaultAwal, hariIni);
        }

        AnalisisData analisis = new AnalisisData(periode);
        HasilAnalisis hasil = analisis.jalankan();
        UmkmAssistant assistant = new UmkmAssistant();
        List<AturanInsight> aturanTerpenuhi = assistant.terapkanAturan(hasil);
        Insight ringkasanInsight = assistant.susunInsight(hasil, aturanTerpenuhi);
        List<Insight> kartuInsight = assistant.buatDaftarInsight(hasil);

        request.setAttribute("activeNav", "Analisis");
        request.setAttribute("hasil", hasil);
        request.setAttribute("periodeLalu", periode.periodeSebelumnya());
        request.setAttribute("ringkasanInsight", ringkasanInsight);
        request.setAttribute("kartuInsight", kartuInsight);
        request.setAttribute("semuaAturan", assistant.getDaftarAturan());
        request.setAttribute("tanggalAwal", periode.getTanggalAwal().toString());
        request.setAttribute("tanggalAkhir", periode.getTanggalAkhir().toString());
        request.getRequestDispatcher("/WEB-INF/views/analisis.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        LocalDate hariIni = LocalDate.now();
        LocalDate tanggalAwal = WebHelper.parseDate(request.getParameter("tanggalAwal"), hariIni.withDayOfMonth(1));
        LocalDate tanggalAkhir = WebHelper.parseDate(request.getParameter("tanggalAkhir"), hariIni);
        Periode periode = new Periode(tanggalAwal, tanggalAkhir);
        if (!periode.isValid()) {
            periode = Periode.bulanan(hariIni.getMonthValue(), hariIni.getYear());
        }

        AnalisisData analisis = new AnalisisData(periode);
        HasilAnalisis hasil = analisis.jalankan();
        TransaksiDao transaksiDao = new TransaksiDao();
        UmkmAssistant assistant = new UmkmAssistant(transaksiDao);
        Transaksi terbaru = transaksiDao.cariTransaksiTerbaru();

        if (terbaru == null) {
            WebHelper.setFlashError(request, "Belum ada transaksi penjualan terbaru untuk menyimpan insight.");
        } else {
            assistant.proses(hasil, terbaru);
            if (terbaru.getInsight() != null && terbaru.getInsight().isPeringatan()) {
                WebHelper.setFlashSukses(request, "Insight peringatan (" + terbaru.getInsight().getJenisInsight().getLabel()
                        + ") berhasil dievaluasi dan disimpan ke transaksi #" + terbaru.getIdTransaksi() + ".");
            } else {
                WebHelper.setFlashSukses(request, "Evaluasi selesai: tidak ada peringatan kritis yang perlu disimpan.");
            }
        }
        response.sendRedirect(request.getContextPath() + "/analisis?tanggalAwal=" + periode.getTanggalAwal()
                + "&tanggalAkhir=" + periode.getTanggalAkhir());
    }
}
