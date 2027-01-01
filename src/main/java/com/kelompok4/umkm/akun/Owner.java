package com.kelompok4.umkm.akun;

import com.kelompok4.umkm.enums.Role;
import com.kelompok4.umkm.enums.Status;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Peran pemilik usaha dengan akses penuh ke seluruh fitur bisnis.
 */
public class Owner extends Pengguna {

    public Owner() {
        this.role = Role.OWNER;
    }

    public Owner(int idPengguna, String namaPengguna, String kataSandi, String salt,
                 String namaLengkap, Status status, LocalDateTime terakhirLogin) {
        super(idPengguna, namaPengguna, kataSandi, salt, namaLengkap, Role.OWNER, status, terakhirLogin);
    }

    @Override
    public String getHakAkses() {
        return "Akses penuh menu bisnis: Dashboard & Insight, Kasir, Ubah/Hapus Transaksi, Produk & Bahan, Resep, Keuangan, Laporan lengkap, dan Analisis UMKM Assistant.";
    }

    @Override
    public List<String> getMenu() {
        return List.of(
                "Dashboard",
                "Kasir",
                "Riwayat Transaksi",
                "Produk",
                "Bahan Baku",
                "Resep",
                "Keuangan",
                "Laporan",
                "Analisis"
        );
    }
}
