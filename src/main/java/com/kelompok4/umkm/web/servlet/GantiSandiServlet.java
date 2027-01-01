package com.kelompok4.umkm.web.servlet;

import com.kelompok4.umkm.akun.Pengguna;
import com.kelompok4.umkm.dao.PenggunaDao;
import com.kelompok4.umkm.web.filter.AuthFilter;
import com.kelompok4.umkm.web.util.WebHelper;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Controller penggantian kata sandi untuk seluruh peran yang sedang login (Owner, Employee, Administrator).
 */
@WebServlet("/ganti-sandi")
public class GantiSandiServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("activeNav", "Ganti Sandi");
        request.getRequestDispatcher("/WEB-INF/views/ganti-sandi.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        Pengguna aktif = WebHelper.getPenggunaAktif(request);
        String sandiLama = request.getParameter("sandiLama");
        String sandiBaru = request.getParameter("sandiBaru");
        String konfirmasi = request.getParameter("konfirmasiSandi");

        if (sandiBaru == null || !sandiBaru.equals(konfirmasi)) {
            WebHelper.setFlashError(request, "Konfirmasi kata sandi baru tidak cocok.");
            response.sendRedirect(request.getContextPath() + "/ganti-sandi");
            return;
        }
        if (aktif == null || !aktif.gantiKataSandi(sandiLama, sandiBaru)) {
            WebHelper.setFlashError(request, "Kata sandi lama salah atau kata sandi baru tidak 8-50 karakter.");
            response.sendRedirect(request.getContextPath() + "/ganti-sandi");
            return;
        }

        new PenggunaDao().perbarui(aktif);
        request.getSession().setAttribute(AuthFilter.SESSION_USER_KEY, aktif);
        WebHelper.setFlashSukses(request, "Kata sandi berhasil diperbarui dengan salt baru.");
        response.sendRedirect(request.getContextPath() + "/ganti-sandi");
    }
}
