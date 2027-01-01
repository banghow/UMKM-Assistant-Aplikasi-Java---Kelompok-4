package com.kelompok4.umkm.akun;

import com.kelompok4.umkm.dao.PenggunaDao;
import com.kelompok4.umkm.enums.Role;
import com.kelompok4.umkm.enums.Status;

import java.time.LocalDateTime;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Peran pengelola akun sistem yang hanya mengakses manajemen pengguna.
 */
public class Administrator extends Pengguna {

    private static final Pattern POLA_USERNAME = Pattern.compile("^[a-zA-Z0-9_]{4,30}$");
    private final PenggunaDao penggunaDao;

    public Administrator() {
        this(new PenggunaDao());
    }

    public Administrator(PenggunaDao penggunaDao) {
        this.role = Role.ADMINISTRATOR;
        this.penggunaDao = penggunaDao;
    }

    public Administrator(int idPengguna, String namaPengguna, String kataSandi, String salt,
                         String namaLengkap, Status status, LocalDateTime terakhirLogin) {
        this(idPengguna, namaPengguna, kataSandi, salt, namaLengkap, status, terakhirLogin, new PenggunaDao());
    }

    public Administrator(int idPengguna, String namaPengguna, String kataSandi, String salt,
                         String namaLengkap, Status status, LocalDateTime terakhirLogin, PenggunaDao penggunaDao) {
        super(idPengguna, namaPengguna, kataSandi, salt, namaLengkap, Role.ADMINISTRATOR, status, terakhirLogin);
        this.penggunaDao = penggunaDao;
    }

    @Override
    public String getHakAkses() {
        return "Akses khusus Manajemen Akun Pengguna (tidak mengakses menu operasional bisnis).";
    }

    @Override
    public List<String> getMenu() {
        return List.of("Manajemen Pengguna");
    }

    public String tambahAkun(String nama, String sandi, String namaLengkap, Role role) {
        String namaBersih = nama == null ? "" : nama.trim();
        String lengkapBersih = namaLengkap == null ? "" : namaLengkap.trim();

        if (!POLA_USERNAME.matcher(namaBersih).matches()) {
            return "Nama pengguna harus 4-30 karakter dan hanya boleh huruf, angka, atau garis bawah.";
        }
        if (sandi == null || sandi.length() < 8 || sandi.length() > 50) {
            return "Kata sandi harus terdiri dari 8 sampai 50 karakter.";
        }
        if (lengkapBersih.isEmpty() || lengkapBersih.length() > 100) {
            return "Nama lengkap wajib diisi (maksimal 100 karakter).";
        }
        if (role == null) {
            return "Role pengguna wajib dipilih.";
        }
        if (penggunaDao.cariByNamaPengguna(namaBersih) != null) {
            return "Nama pengguna '" + namaBersih + "' sudah digunakan akun lain.";
        }

        String saltBaru = PasswordHasher.buatSalt();
        String hashSandi = PasswordHasher.hash(saltBaru, sandi);

        Pengguna baru = AuthService.buatPenggunaDariRole(
                0, namaBersih, hashSandi, saltBaru, lengkapBersih, role, Status.AKTIF, null
        );
        boolean tersimpan = penggunaDao.simpan(baru);
        if (!tersimpan) {
            return "Gagal menyimpan akun baru ke database.";
        }
        return "OK: Akun '" + namaBersih + "' berhasil ditambahkan sebagai " + role.getLabel() + ".";
    }

    public String ubahAkun(int id, String namaLengkap, Role role, Status status, String sandiBaru) {
        Pengguna target = penggunaDao.cariById(id);
        if (target == null) {
            return "Akun pengguna tidak ditemukan.";
        }
        String lengkapBersih = namaLengkap == null ? "" : namaLengkap.trim();
        if (lengkapBersih.isEmpty() || lengkapBersih.length() > 100) {
            return "Nama lengkap wajib diisi (maksimal 100 karakter).";
        }
        if (role == null || status == null) {
            return "Role dan status akun wajib dipilih.";
        }
        if (id == this.getIdPengguna() && status == Status.NONAKTIF) {
            return "Akun yang sedang aktif login tidak dapat dinonaktifkan sendiri.";
        }

        String saltBaru = target.getSalt();
        String hashBaru = target.getKataSandi();
        if (sandiBaru != null && !sandiBaru.isEmpty()) {
            if (sandiBaru.length() < 8 || sandiBaru.length() > 50) {
                return "Kata sandi baru harus terdiri dari 8 sampai 50 karakter.";
            }
            saltBaru = PasswordHasher.buatSalt();
            hashBaru = PasswordHasher.hash(saltBaru, sandiBaru);
        }

        target.setNamaLengkap(lengkapBersih);
        target.setRole(role);
        target.setStatus(status);
        target.setSalt(saltBaru);
        target.setKataSandi(hashBaru);

        boolean berhasil = penggunaDao.perbarui(target);
        if (!berhasil) {
            return "Gagal memperbarui data akun.";
        }
        return "OK: Data akun '" + target.getNamaPengguna() + "' berhasil diperbarui.";
    }

    public String hapusAkun(int id) {
        Pengguna target = penggunaDao.cariById(id);
        if (target == null) {
            return "Akun pengguna tidak ditemukan.";
        }
        if (id == this.getIdPengguna()) {
            return "Akun yang sedang login tidak dapat dihapus.";
        }
        if (target.getTerakhirLogin() == null) {
            boolean terhapus = penggunaDao.hapus(id);
            if (!terhapus) {
                return "Gagal menghapus akun pengguna.";
            }
            return "OK: Akun '" + target.getNamaPengguna() + "' berhasil dihapus permanen (belum pernah login).";
        }

        target.setStatus(Status.NONAKTIF);
        boolean dinonaktifkan = penggunaDao.perbarui(target);
        if (!dinonaktifkan) {
            return "Gagal menonaktifkan akun pengguna.";
        }
        return "OK: Akun '" + target.getNamaPengguna() + "' sudah pernah login sehingga dinonaktifkan agar riwayat tetap utuh.";
    }

    public List<Pengguna> daftarAkun() {
        return penggunaDao.ambilSemua();
    }
}
