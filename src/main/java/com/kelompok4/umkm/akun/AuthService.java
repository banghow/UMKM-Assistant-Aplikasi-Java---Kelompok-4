package com.kelompok4.umkm.akun;

import com.kelompok4.umkm.dao.PenggunaDao;
import com.kelompok4.umkm.enums.Role;
import com.kelompok4.umkm.enums.Status;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Layanan autentikasi pengguna, verifikasi login, dan pembuatan objek Pengguna sesuai peran.
 */
public class AuthService {

    private final PenggunaDao penggunaDao;

    public AuthService() {
        this(new PenggunaDao());
    }

    public AuthService(PenggunaDao penggunaDao) {
        this.penggunaDao = penggunaDao;
    }

    /**
     * Memverifikasi username dan kata sandi.
     * Mengembalikan null jika akun tidak ditemukan, nonaktif, atau kata sandi keliru.
     */
    public Pengguna verifikasiLogin(String nama, String sandi) {
        if (nama == null || nama.trim().isEmpty() || sandi == null || sandi.isEmpty()) {
            return null;
        }
        Pengguna p = penggunaDao.cariByNamaPengguna(nama.trim());
        if (p == null || !p.isAktif() || !p.cocokKataSandi(sandi)) {
            return null;
        }
        p.catatLogin();
        penggunaDao.perbaruiTerakhirLogin(p.getIdPengguna(), p.getTerakhirLogin());
        SesiLogin.getInstance().mulai(p);
        return p;
    }

    public String tentukanHakAkses(Pengguna p) {
        if (p == null) {
            return "Tidak memiliki akses";
        }
        return p.getHakAkses();
    }

    public static Pengguna buatPengguna(Map<String, Object> data) {
        if (data == null) {
            return null;
        }
        int id = toInt(data.get("id_pengguna"));
        String namaPengguna = toStr(data.get("nama_pengguna"));
        String kataSandi = toStr(data.get("kata_sandi"));
        String salt = toStr(data.get("salt"));
        String namaLengkap = toStr(data.get("nama_lengkap"));
        Role role = data.get("role") instanceof Role
                ? (Role) data.get("role")
                : Role.fromLabel(toStr(data.get("role")));
        Status status = data.get("status") instanceof Status
                ? (Status) data.get("status")
                : Status.fromLabel(toStr(data.get("status")));
        LocalDateTime terakhirLogin = data.get("terakhir_login") instanceof LocalDateTime
                ? (LocalDateTime) data.get("terakhir_login")
                : null;

        return buatPenggunaDariRole(id, namaPengguna, kataSandi, salt, namaLengkap, role, status, terakhirLogin);
    }

    public static Pengguna buatPenggunaDariRole(int id, String namaPengguna, String kataSandi, String salt,
                                                String namaLengkap, Role role, Status status,
                                                LocalDateTime terakhirLogin) {
        if (role == Role.OWNER) {
            return new Owner(id, namaPengguna, kataSandi, salt, namaLengkap, status, terakhirLogin);
        }
        if (role == Role.ADMINISTRATOR) {
            return new Administrator(id, namaPengguna, kataSandi, salt, namaLengkap, status, terakhirLogin);
        }
        return new Employee(id, namaPengguna, kataSandi, salt, namaLengkap, status, terakhirLogin);
    }

    private static int toInt(Object val) {
        if (val instanceof Number) {
            return ((Number) val).intValue();
        }
        if (val instanceof String && !((String) val).trim().isEmpty()) {
            return Integer.parseInt(((String) val).trim());
        }
        return 0;
    }

    private static String toStr(Object val) {
        return val == null ? null : String.valueOf(val);
    }
}
