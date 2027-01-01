package com.kelompok4.umkm.analisis;

import com.kelompok4.umkm.akun.Employee;
import com.kelompok4.umkm.akun.Owner;
import com.kelompok4.umkm.akun.Pengguna;
import com.kelompok4.umkm.dao.TransaksiDao;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Kelas abstrak Dashboard dengan Factory Method untuk(Pengguna) sesuai peran.
 */
public abstract class Dashboard {

    protected Pengguna pengguna;
    protected LocalDateTime tanggalBuat;
    protected int jumlahTransaksiHariIni;

    protected Dashboard(Pengguna pengguna) {
        this.pengguna = pengguna;
        this.tanggalBuat = LocalDateTime.now();
    }

    public abstract void susun();

    public abstract String getJudul();

    public static Dashboard untuk(Pengguna p) {
        if (p instanceof Owner) {
            return new DashboardOwner(p);
        }
        if (p instanceof Employee) {
            return new DashboardEmployee(p);
        }
        throw new IllegalArgumentException("Dashboard hanya tersedia untuk peran Owner dan Employee.");
    }

    protected int hitungTransaksiHariIni() {
        return new TransaksiDao().hitungTransaksiHariIni(LocalDate.now());
    }

    public Pengguna getPengguna() {
        return pengguna;
    }

    public LocalDateTime getTanggalBuat() {
        return tanggalBuat;
    }

    public int getJumlahTransaksiHariIni() {
        return jumlahTransaksiHariIni;
    }
}
