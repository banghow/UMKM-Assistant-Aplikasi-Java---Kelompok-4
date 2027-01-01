package com.kelompok4.umkm.web.filter;

import com.kelompok4.umkm.akun.Pengguna;
import com.kelompok4.umkm.akun.SesiLogin;
import com.kelompok4.umkm.dao.PenggunaDao;
import com.kelompok4.umkm.enums.Role;
import com.kelompok4.umkm.web.util.WebHelper;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Filter autentikasi dan kontrol hak akses berbasis peran (RBAC) serta sinkronisasi SesiLogin per request.
 */
@WebFilter("/*")
public class AuthFilter implements Filter {

    public static final String SESSION_USER_KEY = "penggunaLogin";

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String contextPath = request.getContextPath();
        String uri = request.getRequestURI();
        String path = uri.substring(contextPath.length());

        if (isPublicPath(path)) {
            if (path.startsWith("/assets/")) {
                response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
                response.setHeader("Pragma", "no-cache");
                response.setDateHeader("Expires", 0);
            }
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = request.getSession(false);
        Pengguna sesiUser = session != null ? (Pengguna) session.getAttribute(SESSION_USER_KEY) : null;

        if (sesiUser == null) {
            response.sendRedirect(contextPath + "/login");
            return;
        }

        Pengguna terbaru = new PenggunaDao().cariById(sesiUser.getIdPengguna());
        if (terbaru == null || !terbaru.isAktif()) {
            if (session != null) {
                session.invalidate();
            }
            response.sendRedirect(contextPath + "/login?err=nonaktif");
            return;
        }

        session.setAttribute(SESSION_USER_KEY, terbaru);
        request.setAttribute("penggunaAktif", terbaru);
        request.setAttribute("menuAktif", terbaru.getMenu());
        request.setAttribute("pathAktif", path);
        WebHelper.pindahFlashKeRequest(request);

        if (!bolehAksesPath(terbaru.getRole(), path)) {
            WebHelper.setFlashError(request, "Akses ditolak: peran " + terbaru.getRole().getLabel() + " tidak diizinkan membuka halaman tersebut.");
            if (terbaru.getRole() == Role.ADMINISTRATOR) {
                response.sendRedirect(contextPath + "/akun");
            } else {
                response.sendRedirect(contextPath + "/dashboard");
            }
            return;
        }

        SesiLogin.getInstance().ikatRequest(terbaru);
        try {
            chain.doFilter(request, response);
        } finally {
            SesiLogin.getInstance().bersihkanRequest();
        }
    }

    private boolean isPublicPath(String path) {
        return path.equals("/")
                || path.equals("/index.jsp")
                || path.equals("/login")
                || path.startsWith("/assets/");
    }

    private boolean bolehAksesPath(Role role, String path) {
        if (path.equals("/logout") || path.equals("/ganti-sandi")) {
            return true;
        }
        if (role == Role.ADMINISTRATOR) {
            return path.startsWith("/akun");
        }
        if (role == Role.OWNER) {
            return path.startsWith("/dashboard")
                    || path.startsWith("/kasir")
                    || path.startsWith("/transaksi")
                    || path.startsWith("/produk")
                    || path.startsWith("/bahan")
                    || path.startsWith("/resep")
                    || path.startsWith("/keuangan")
                    || path.startsWith("/laporan")
                    || path.startsWith("/analisis");
        }
        if (role == Role.EMPLOYEE) {
            return path.startsWith("/dashboard")
                    || path.startsWith("/kasir")
                    || path.startsWith("/transaksi")
                    || path.startsWith("/produk")
                    || path.startsWith("/bahan")
                    || path.startsWith("/laporan");
        }
        return false;
    }
}
