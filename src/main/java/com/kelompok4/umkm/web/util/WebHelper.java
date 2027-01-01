package com.kelompok4.umkm.web.util;

import com.kelompok4.umkm.akun.Pengguna;
import com.kelompok4.umkm.web.filter.AuthFilter;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Utilitas pembantu untuk controller Servlet dan tampilan JSP (parsing parameter, flash message, dan pemformatan).
 */
public class WebHelper {

    private static final Locale ID_LOCALE = new Locale("id", "ID");
    private static final DateTimeFormatter FMT_TGL_JAM = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", ID_LOCALE);
    private static final DateTimeFormatter FMT_TGL = DateTimeFormatter.ofPattern("dd MMM yyyy", ID_LOCALE);

    private WebHelper() {
    }

    public static Pengguna getPenggunaAktif(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object obj = session.getAttribute(AuthFilter.SESSION_USER_KEY);
        return obj instanceof Pengguna ? (Pengguna) obj : null;
    }

    public static void setFlashSukses(HttpServletRequest request, String pesan) {
        request.getSession().setAttribute("flashSukses", pesan);
    }

    public static void setFlashError(HttpServletRequest request, String pesan) {
        request.getSession().setAttribute("flashError", pesan);
    }

    public static void setFlashHasil(HttpServletRequest request, String hasilOperasi) {
        if (hasilOperasi == null) {
            return;
        }
        if (hasilOperasi.startsWith("OK:")) {
            setFlashSukses(request, hasilOperasi.substring(3).trim());
        } else {
            setFlashError(request, hasilOperasi);
        }
    }

    public static void pindahFlashKeRequest(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return;
        }
        Object ok = session.getAttribute("flashSukses");
        if (ok != null) {
            request.setAttribute("flashSukses", ok);
            session.removeAttribute("flashSukses");
        }
        Object err = session.getAttribute("flashError");
        if (err != null) {
            request.setAttribute("flashError", err);
            session.removeAttribute("flashError");
        }
    }

    public static int parseInt(String val, int fallback) {
        if (val == null || val.trim().isEmpty()) {
            return fallback;
        }
        try {
            return Integer.parseInt(val.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    public static double parseDouble(String val, double fallback) {
        if (val == null || val.trim().isEmpty()) {
            return fallback;
        }
        try {
            String normalized = val.trim().replace(",", ".");
            return Double.parseDouble(normalized);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    public static LocalDate parseDate(String val, LocalDate fallback) {
        if (val == null || val.trim().isEmpty()) {
            return fallback;
        }
        try {
            return LocalDate.parse(val.trim());
        } catch (Exception e) {
            return fallback;
        }
    }

    public static String rp(double nilai) {
        NumberFormat nf = NumberFormat.getInstance(ID_LOCALE);
        long bulat = Math.round(nilai);
        if (bulat < 0) {
            return "-Rp " + nf.format(Math.abs(bulat));
        }
        return "Rp " + nf.format(bulat);
    }

    public static String qty(double nilai) {
        if (Math.abs(nilai - Math.round(nilai)) < 1e-6) {
            return NumberFormat.getInstance(ID_LOCALE).format(Math.round(nilai));
        }
        String formatted = String.format(Locale.US, "%.3f", nilai).replaceAll("0+$", "").replaceAll("\\.$", "");
        return formatted.replace('.', ',');
    }

    public static String waktu(LocalDateTime dt) {
        return dt != null ? dt.format(FMT_TGL_JAM) : "-";
    }

    public static String tanggal(LocalDateTime dt) {
        return dt != null ? dt.format(FMT_TGL) : "-";
    }

    public static String tanggal(LocalDate d) {
        return d != null ? d.format(FMT_TGL) : "-";
    }
}
