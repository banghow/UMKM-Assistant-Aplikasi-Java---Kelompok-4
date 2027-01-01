package com.kelompok4.umkm.web.servlet;

import com.kelompok4.umkm.akun.Pengguna;
import com.kelompok4.umkm.akun.Periode;
import com.kelompok4.umkm.enums.JenisLaporan;
import com.kelompok4.umkm.keuangan.BarisLaporan;
import com.kelompok4.umkm.keuangan.Laporan;
import com.kelompok4.umkm.keuangan.LaporanFactory;
import com.kelompok4.umkm.web.util.WebHelper;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller Laporan Bisnis & Ekspor CSV menggunakan LaporanFactory (Fitur 5).
 */
@WebServlet("/laporan")
public class LaporanServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Pengguna aktif = WebHelper.getPenggunaAktif(request);

        List<JenisLaporan> jenisDiizinkan = new ArrayList<>();
        for (JenisLaporan j : JenisLaporan.values()) {
            if (LaporanFactory.boleh(j, aktif.getRole())) {
                jenisDiizinkan.add(j);
            }
        }

        JenisLaporan jenis = JenisLaporan.fromLabel(request.getParameter("jenis"));
        if (jenis == null || !LaporanFactory.boleh(jenis, aktif.getRole())) {
            jenis = JenisLaporan.TRANSAKSI;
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

        Laporan laporan = LaporanFactory.buat(jenis, periode, aktif);

        if ("csv".equalsIgnoreCase(request.getParameter("format"))) {
            kirimCsv(response, laporan, jenis);
            return;
        }

        request.setAttribute("activeNav", "Laporan");
        request.setAttribute("laporan", laporan);
        request.setAttribute("jenisTerpilih", jenis.getLabel());
        request.setAttribute("jenisDiizinkan", jenisDiizinkan);
        request.setAttribute("tanggalAwal", periode.getTanggalAwal().toString());
        request.setAttribute("tanggalAkhir", periode.getTanggalAkhir().toString());
        request.getRequestDispatcher("/WEB-INF/views/laporan.jsp").forward(request, response);
    }

    private void kirimCsv(HttpServletResponse response, Laporan laporan, JenisLaporan jenis) throws IOException {
        String filename = "laporan-" + jenis.getLabel().toLowerCase() + ".csv";
        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + filename + "\"");

        PrintWriter out = response.getWriter();
        // UTF-8 BOM agar Excel membaca karakter dengan rapi
        out.write('\uFEFF');
        out.println("\"" + escapeCsv(laporan.getJudul()) + "\"");
        out.println("Periode," + laporan.getPeriode().getTanggalAwal() + " s/d " + laporan.getPeriode().getTanggalAkhir());
        out.println("Label,Jumlah,Satuan,Nilai,Keterangan");
        for (BarisLaporan b : laporan.getBaris()) {
            out.println("\"" + escapeCsv(b.getLabel()) + "\","
                    + b.getJumlah() + ","
                    + "\"" + escapeCsv(b.getSatuan()) + "\","
                    + b.getNilai() + ","
                    + "\"" + escapeCsv(b.getKeterangan()) + "\"");
        }
        out.println("TOTAL,,," + laporan.getTotalLaporan() + ",");
        out.flush();
    }

    private String escapeCsv(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("\"", "\"\"");
    }
}
