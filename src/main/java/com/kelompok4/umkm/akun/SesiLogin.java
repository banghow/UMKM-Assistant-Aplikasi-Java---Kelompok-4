package com.kelompok4.umkm.akun;

import java.time.LocalDateTime;

/**
 * Pengelola sesi login aktif dengan pola Singleton.
 * Menggunakan ThreadLocal agar aman saat diakses paralel per permintaan HTTP Servlet,
 * sekaligus mempertahankan kompatibilitas untuk pengujian unit langsung.
 */
public class SesiLogin {

    private static final SesiLogin instance = new SesiLogin();

    private Pengguna penggunaAktif;
    private LocalDateTime waktuMasuk;

    private final ThreadLocal<Pengguna> penggunaPerRequest = new ThreadLocal<>();
    private final ThreadLocal<LocalDateTime> waktuPerRequest = new ThreadLocal<>();

    private SesiLogin() {
    }

    public static SesiLogin getInstance() {
        return instance;
    }

    public void mulai(Pengguna p) {
        LocalDateTime sekarang = LocalDateTime.now();
        this.penggunaAktif = p;
        this.waktuMasuk = sekarang;
        this.penggunaPerRequest.set(p);
        this.waktuPerRequest.set(sekarang);
    }

    public void ikatRequest(Pengguna p) {
        if (p == null) {
            bersihkanRequest();
            return;
        }
        this.penggunaPerRequest.set(p);
        this.waktuPerRequest.set(LocalDateTime.now());
    }

    public void bersihkanRequest() {
        this.penggunaPerRequest.remove();
        this.waktuPerRequest.remove();
    }

    public void akhiri() {
        this.penggunaAktif = null;
        this.waktuMasuk = null;
        bersihkanRequest();
    }

    public Pengguna getPenggunaAktif() {
        Pengguna aktifRequest = penggunaPerRequest.get();
        if (aktifRequest != null) {
            return aktifRequest;
        }
        return penggunaAktif;
    }

    public LocalDateTime getWaktuMasuk() {
        LocalDateTime waktuRequest = waktuPerRequest.get();
        if (waktuRequest != null) {
            return waktuRequest;
        }
        return waktuMasuk;
    }

    public boolean isLogin() {
        return getPenggunaAktif() != null;
    }

    public boolean punyaAkses(String menu) {
        Pengguna aktif = getPenggunaAktif();
        if (aktif == null || menu == null) {
            return false;
        }
        for (String item : aktif.getMenu()) {
            if (item.equalsIgnoreCase(menu.trim())) {
                return true;
            }
        }
        return false;
    }
}
