package com.kelompok4.umkm.produk;

import com.kelompok4.umkm.enums.JenisPerubahan;
import com.kelompok4.umkm.enums.KondisiStok;
import com.kelompok4.umkm.enums.Status;

import java.time.LocalDateTime;

/**
 * Kelas abstrak untuk item yang memiliki pelacakan stok (Produk dan BahanBaku).
 * Menjamin aturan: stok = stokAwal + stokMasuk - stokKeluar dan tidak pernah negatif.
 */
public abstract class ItemInventori {

    protected double stok;
    protected double stokAwal;
    protected double stokMasuk;
    protected double stokKeluar;
    protected double batasMinimum;
    protected Status status;
    protected JenisPerubahan jenisPerubahan;
    protected double jumlahPerubahan;
    protected String alasanPerubahan;
    protected LocalDateTime waktuPerubahan;
    protected int diubahOleh;

    protected ItemInventori() {
        this.status = Status.AKTIF;
        this.jenisPerubahan = JenisPerubahan.STOK_AWAL;
        this.waktuPerubahan = LocalDateTime.now();
    }

    public abstract String getNama();

    public abstract String getSatuan();

    public KondisiStok getKondisiStok() {
        if (stok <= 0.0001) {
            return KondisiStok.HABIS;
        }
        if (stok <= batasMinimum + 1e-9) {
            return KondisiStok.MENIPIS;
        }
        return KondisiStok.AMAN;
    }

    public void tambahStok(double jumlah, JenisPerubahan jenis, int idPengguna) {
        if (jumlah <= 0) {
            return;
        }
        JenisPerubahan jenisEfektif = jenis != null ? jenis : JenisPerubahan.PENYESUAIAN;
        if (jenisEfektif == JenisPerubahan.PEMBATALAN || jenisEfektif == JenisPerubahan.PERUBAHAN_TRANSAKSI) {
            if (this.stokKeluar >= jumlah) {
                this.stokKeluar = round3(this.stokKeluar - jumlah);
            } else {
                double sisa = round3(jumlah - this.stokKeluar);
                this.stokKeluar = 0;
                this.stokMasuk = round3(this.stokMasuk + sisa);
            }
        } else {
            this.stokMasuk = round3(this.stokMasuk + jumlah);
        }
        hitungUlangStok();
        this.jenisPerubahan = jenisEfektif;
        this.jumlahPerubahan = round3(jumlah);
        this.waktuPerubahan = LocalDateTime.now();
        this.diubahOleh = idPengguna;
    }

    public boolean kurangiStok(double jumlah, JenisPerubahan jenis, int idPengguna) {
        if (jumlah <= 0) {
            return false;
        }
        if (this.stok + 1e-9 < jumlah) {
            return false;
        }
        this.stokKeluar = round3(this.stokKeluar + jumlah);
        hitungUlangStok();
        if (this.stok < 0) {
            this.stok = 0;
        }
        this.jenisPerubahan = jenis != null ? jenis : JenisPerubahan.PENJUALAN;
        this.jumlahPerubahan = round3(-jumlah);
        this.waktuPerubahan = LocalDateTime.now();
        this.diubahOleh = idPengguna;
        return true;
    }

    public boolean sesuaikanStok(double stokBaru, String alasan, int idPengguna) {
        if (stokBaru < 0 || alasan == null || alasan.trim().isEmpty()) {
            return false;
        }
        double selisih = round3(stokBaru - this.stok);
        if (selisih > 0) {
            this.stokMasuk = round3(this.stokMasuk + selisih);
        } else if (selisih < 0) {
            this.stokKeluar = round3(this.stokKeluar + Math.abs(selisih));
        }
        hitungUlangStok();
        this.jenisPerubahan = JenisPerubahan.PENYESUAIAN;
        this.jumlahPerubahan = selisih;
        this.alasanPerubahan = alasan.trim();
        this.waktuPerubahan = LocalDateTime.now();
        this.diubahOleh = idPengguna;
        return true;
    }

    public boolean isAktif() {
        return this.status == Status.AKTIF;
    }

    public boolean bolehDihapus() {
        return Math.abs(this.stokKeluar) < 1e-9;
    }

    protected void hitungUlangStok() {
        this.stok = round3(this.stokAwal + this.stokMasuk - this.stokKeluar);
    }

    protected double round3(double nilai) {
        return Math.round(nilai * 1000.0) / 1000.0;
    }

    public double getStok() {
        return stok;
    }

    public void setStok(double stok) {
        this.stok = stok;
    }

    public double getStokAwal() {
        return stokAwal;
    }

    public void setStokAwal(double stokAwal) {
        this.stokAwal = stokAwal;
    }

    public double getStokMasuk() {
        return stokMasuk;
    }

    public void setStokMasuk(double stokMasuk) {
        this.stokMasuk = stokMasuk;
    }

    public double getStokKeluar() {
        return stokKeluar;
    }

    public void setStokKeluar(double stokKeluar) {
        this.stokKeluar = stokKeluar;
    }

    public double getBatasMinimum() {
        return batasMinimum;
    }

    public void setBatasMinimum(double batasMinimum) {
        this.batasMinimum = batasMinimum;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public JenisPerubahan getJenisPerubahan() {
        return jenisPerubahan;
    }

    public void setJenisPerubahan(JenisPerubahan jenisPerubahan) {
        this.jenisPerubahan = jenisPerubahan;
    }

    public double getJumlahPerubahan() {
        return jumlahPerubahan;
    }

    public void setJumlahPerubahan(double jumlahPerubahan) {
        this.jumlahPerubahan = jumlahPerubahan;
    }

    public String getAlasanPerubahan() {
        return alasanPerubahan;
    }

    public void setAlasanPerubahan(String alasanPerubahan) {
        this.alasanPerubahan = alasanPerubahan;
    }

    public LocalDateTime getWaktuPerubahan() {
        return waktuPerubahan;
    }

    public void setWaktuPerubahan(LocalDateTime waktuPerubahan) {
        this.waktuPerubahan = waktuPerubahan;
    }

    public int getDiubahOleh() {
        return diubahOleh;
    }

    public void setDiubahOleh(int diubahOleh) {
        this.diubahOleh = diubahOleh;
    }
}
