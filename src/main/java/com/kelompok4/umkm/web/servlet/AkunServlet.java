package com.kelompok4.umkm.web.servlet;

import com.kelompok4.umkm.akun.Administrator;
import com.kelompok4.umkm.akun.Pengguna;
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
 * Controller Manajemen Pengguna (khusus Administrator - Fitur 1).
 */
@WebServlet("/akun")
public class AkunServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Administrator admin = (Administrator) WebHelper.getPenggunaAktif(request);
        List<Pengguna> daftarAkun = admin.daftarAkun();

        request.setAttribute("activeNav", "Manajemen Pengguna");
        request.setAttribute("daftarAkun", daftarAkun);
        request.setAttribute("roles", Role.values());
        request.setAttribute("statuses", Status.values());
        request.getRequestDispatcher("/WEB-INF/views/akun.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        Administrator admin = (Administrator) WebHelper.getPenggunaAktif(request);
        String aksi = request.getParameter("aksi");
        String hasil;

        if ("tambah".equals(aksi)) {
            String namaPengguna = request.getParameter("namaPengguna");
            String kataSandi = request.getParameter("kataSandi");
            String namaLengkap = request.getParameter("namaLengkap");
            Role role = Role.fromLabel(request.getParameter("role"));
            hasil = admin.tambahAkun(namaPengguna, kataSandi, namaLengkap, role);
        } else if ("ubah".equals(aksi)) {
            int id = WebHelper.parseInt(request.getParameter("idPengguna"), 0);
            String namaLengkap = request.getParameter("namaLengkap");
            Role role = Role.fromLabel(request.getParameter("role"));
            Status status = Status.fromLabel(request.getParameter("status"));
            String sandiBaru = request.getParameter("sandiBaru");
            hasil = admin.ubahAkun(id, namaLengkap, role, status, sandiBaru);
        } else if ("hapus".equals(aksi)) {
            int id = WebHelper.parseInt(request.getParameter("idPengguna"), 0);
            hasil = admin.hapusAkun(id);
        } else {
            hasil = "Aksi manajemen pengguna tidak dikenali.";
        }

        WebHelper.setFlashHasil(request, hasil);
        response.sendRedirect(request.getContextPath() + "/akun");
    }
}
