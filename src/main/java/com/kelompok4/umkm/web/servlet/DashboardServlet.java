package com.kelompok4.umkm.web.servlet;

import com.kelompok4.umkm.akun.Pengguna;
import com.kelompok4.umkm.analisis.Dashboard;
import com.kelompok4.umkm.analisis.DashboardEmployee;
import com.kelompok4.umkm.analisis.DashboardOwner;
import com.kelompok4.umkm.web.util.WebHelper;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Controller Dashboard polimorfik untuk Owner dan Employee (Fitur 6).
 */
@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Pengguna aktif = WebHelper.getPenggunaAktif(request);
        Dashboard dashboard = Dashboard.untuk(aktif);
        dashboard.susun();

        request.setAttribute("activeNav", "Dashboard");
        request.setAttribute("dashboard", dashboard);

        if (dashboard instanceof DashboardOwner) {
            request.setAttribute("dashOwner", (DashboardOwner) dashboard);
            request.getRequestDispatcher("/WEB-INF/views/dashboard-owner.jsp").forward(request, response);
        } else {
            request.setAttribute("dashEmployee", (DashboardEmployee) dashboard);
            request.getRequestDispatcher("/WEB-INF/views/dashboard-employee.jsp").forward(request, response);
        }
    }
}
