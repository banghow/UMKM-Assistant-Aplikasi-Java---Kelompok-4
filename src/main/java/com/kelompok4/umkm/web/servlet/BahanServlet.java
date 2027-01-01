package com.kelompok4.umkm.web.servlet;

import com.kelompok4.umkm.akun.Pengguna;
import com.kelompok4.umkm.bahan.BahanBaku;
import com.kelompok4.umkm.bahan.BahanManager;
import com.kelompok4.umkm.enums.KondisiStok;
import com.kelompok4.umkm.enums.Role;
import com.kelompok4.umkm.enums.Status;
import com.kelompok4.umkm.web.util.WebHelper;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Controller Bahan Baku & Stok Bahan (Fitur 3).
 * Owner mengelola master bahan baku, pembelian, dan penyesuaian stok;
 * Employee mencatat pembelian dan penyesuaian stok serta memantau stok menipis.
 */
@WebServlet("/bahan")
public class BahanServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String kataKunci = request.getParameter("q");
        KondisiStok kondisi = KondisiStok.fromLabel(request.getParameter("kondisi"));

        BahanManager manager = new BahanManager();
        List<BahanBaku> daftarBahan = manager.cariBahan(kataKunci, kondisi);

        request.setAttribute("activeNav", "Bahan Baku");
        request.setAttribute("daftarBahan", daftarBahan);
        request.setAttribute("q", kataKunci != null ? kataKunci : "");
        request.setAttribute("kondisiTerpilih", kondisi != null ? kondisi.getLabel() : "");
        request.setAttribute("daftarKondisi", KondisiStok.values());
        request.setAttribute("daftarStatus", Status.values());
        request.getRequestDispatcher("/WEB-INF/views/bahan.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        Pengguna aktif = WebHelper.getPenggunaAktif(request);
        String aksi = request.getParameter("aksi");
        BahanManager manager = new BahanManager();
        String hasil;

        if ("beli".equals(aksi)) {
            int id = WebHelper.parseInt(request.getParameter("idBahan"), 0);
            double jumlahBeli = WebHelper.parseDouble(request.getParameter("jumlahBeli"), 0);
            String ket = request.getParameter("keterangan");
            hasil = manager.catatPembelian(id, jumlahBeli, ket, aktif.getIdPengguna());
        } else if ("sesuaikan".equals(aksi)) {
            int id = WebHelper.parseInt(request.getParameter("idBahan"), 0);
            double stokBaru = WebHelper.parseDouble(request.getParameter("stokBaru"), -1);
            String alasan = request.getParameter("alasanPerubahan");
            hasil = manager.sesuaikanStok(id, stokBaru, alasan, aktif.getIdPengguna());
        } else if (aktif.getRole() != Role.OWNER) {
            hasil = "Hanya Owner yang berhak menambah, mengubah, atau menghapus data bahan baku.";
        } else if ("tambah".equals(aksi)) {
            String nama = request.getParameter("namaBahan");
            String satuan = request.getParameter("satuan");
            double stokAwal = WebHelper.parseDouble(request.getParameter("stokAwal"), -1);
            double batasMin = WebHelper.parseDouble(request.getParameter("batasMinimum"), -1);
            hasil = manager.tambahBahan(nama, satuan, stokAwal, batasMin, aktif.getIdPengguna());
        } else if ("ubah".equals(aksi)) {
            int id = WebHelper.parseInt(request.getParameter("idBahan"), 0);
            String nama = request.getParameter("namaBahan");
            String satuan = request.getParameter("satuan");
            Status status = Status.fromLabel(request.getParameter("status"));
            double batasMin = WebHelper.parseDouble(request.getParameter("batasMinimum"), -1);
            hasil = manager.ubahBahan(id, nama, satuan, status, batasMin);
        } else if ("hapus".equals(aksi)) {
            int id = WebHelper.parseInt(request.getParameter("idBahan"), 0);
            hasil = manager.hapusBahan(id);
        } else {
            hasil = "Aksi bahan baku tidak dikenali.";
        }

        WebHelper.setFlashHasil(request, hasil);
        response.sendRedirect(request.getContextPath() + "/bahan");
    }
}
