package com.kelompok4.umkm.akun;

import com.kelompok4.umkm.enums.Role;
import com.kelompok4.umkm.enums.Status;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Kelas abstrak dasar seluruh akun pengguna UMKM Assistant.
 * Menerapkan enkapsulasi kredensial (hash + salt) dan polimorfisme hak akses serta menu per peran.
 */
public abstract class Pengguna {

    private int idPengguna;
    private String namaPengguna;
    private String kataSandi;
    private String salt;
    private String namaLengkap;
    protected Role role;
    private Status status;
    private LocalDateTime terakhirLogin;

    protected Pengguna() {
        this.status = Status.AKTIF;
    }

    protected Pengguna(int idPengguna, String namaPengguna, String kataSandi, String salt,
                       String namaLengkap, Role role, Status status, LocalDateTime terakhirLogin) {
        this.idPengguna = idPengguna;
        this.namaPengguna = namaPengguna;
        this.kataSandi = kataSandi;
        this.salt = salt;
        this.namaLengkap = namaLengkap;
        this.role = role;
        this.status = status != null ? status : Status.AKTIF;
        this.terakhirLogin = terakhirLogin;
    }

    public boolean cocokKataSandi(String sandi) {
        return PasswordHasher.cocok(this.salt, sandi, this.kataSandi);
    }

    public boolean gantiKataSandi(String lama, String baru) {
        if (!cocokKataSandi(lama)) {
            return false;
        }
        if (baru == null || baru.length() < 8 || baru.length() > 50) {
            return false;
        }
        String saltBaru = PasswordHasher.buatSalt();
        this.salt = saltBaru;
        this.kataSandi = PasswordHasher.hash(saltBaru, baru);
        return true;
    }

    public void catatLogin() {
        this.terakhirLogin = LocalDateTime.now();
    }

    public boolean isAktif() {
        return this.status == Status.AKTIF;
    }

    public Role getRole() {
        return role;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public abstract String getHakAkses();

    public abstract List<String> getMenu();

    public int getIdPengguna() {
        return idPengguna;
    }

    public void setIdPengguna(int idPengguna) {
        this.idPengguna = idPengguna;
    }

    public String getNamaPengguna() {
        return namaPengguna;
    }

    public void setNamaPengguna(String namaPengguna) {
        this.namaPengguna = namaPengguna;
    }

    public String getKataSandi() {
        return kataSandi;
    }

    public void setKataSandi(String kataSandi) {
        this.kataSandi = kataSandi;
    }

    public String getSalt() {
        return salt;
    }

    public void setSalt(String salt) {
        this.salt = salt;
    }

    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap = namaLengkap;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public LocalDateTime getTerakhirLogin() {
        return terakhirLogin;
    }

    public void setTerakhirLogin(LocalDateTime terakhirLogin) {
        this.terakhirLogin = terakhirLogin;
    }
}
