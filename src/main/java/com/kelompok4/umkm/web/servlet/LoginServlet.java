package com.kelompok4.umkm.web.servlet;

import com.kelompok4.umkm.akun.AuthService;
import com.kelompok4.umkm.akun.Pengguna;
import com.kelompok4.umkm.enums.Role;
import com.kelompok4.umkm.web.filter.AuthFilter;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Controller halaman login dan verifikasi autentikasi pengguna (Fitur 1).
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        Pengguna aktif = session != null ? (Pengguna) session.getAttribute(AuthFilter.SESSION_USER_KEY) : null;
        if (aktif != null && aktif.isAktif()) {
            redirectSesuaiRole(aktif, request, response);
            return;
        }

        if ("nonaktif".equals(request.getParameter("err"))) {
            request.setAttribute("loginError", "Akun Anda dinonaktifkan. Hubungi Administrator.");
        }
        request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = request.getParameter("namaPengguna");
        String sandi = request.getParameter("kataSandi");

        if (username == null || username.trim().isEmpty() || sandi == null || sandi.isEmpty()) {
            request.setAttribute("loginError", "Nama pengguna dan kata sandi wajib diisi.");
            request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
            return;
        }

        AuthService authService = new AuthService();
        Pengguna user = authService.verifikasiLogin(username, sandi);
        if (user == null) {
            request.setAttribute("loginError", "Nama pengguna atau kata sandi salah");
            request.setAttribute("lastUsername", username.trim());
            request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
            return;
        }

        HttpSession session = request.getSession(true);
        session.setAttribute(AuthFilter.SESSION_USER_KEY, user);
        redirectSesuaiRole(user, request, response);
    }

    private void redirectSesuaiRole(Pengguna user, HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        if (user.getRole() == Role.ADMINISTRATOR) {
            response.sendRedirect(request.getContextPath() + "/akun");
        } else {
            response.sendRedirect(request.getContextPath() + "/dashboard");
        }
    }
}
