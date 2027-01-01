package com.kelompok4.umkm.akun;

import com.kelompok4.umkm.enums.Role;
import com.kelompok4.umkm.enums.Status;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Peran karyawan operasional dengan akses kasir, penyesuaian stok, pembelian bahan, dan laporan terbatas.
 */
public class Employee extends Pengguna {

    public Employee() {
        this.role = Role.EMPLOYEE;
    }

    public Employee(int idPengguna, String namaPengguna, String kataSandi, String salt,
                    String namaLengkap, Status status, LocalDateTime terakhirLogin) {
        super(idPengguna, namaPengguna, kataSandi, salt, namaLengkap, Role.EMPLOYEE, status, terakhirLogin);
    }

    @Override
    public String getHakAkses() {
        return "Akses operasional: Dashboard Ringkas, Kasir, Riwayat Penjualan, Info & Penyesuaian Stok Produk/Bahan, Pembelian Bahan, serta Laporan Transaksi dan Stok.";
    }

    @Override
    public List<String> getMenu() {
        return List.of(
                "Dashboard",
                "Kasir",
                "Riwayat Transaksi",
                "Produk",
                "Bahan Baku",
                "Laporan"
        );
    }
}
