package com.kelompok4.umkm.produk;

import com.kelompok4.umkm.enums.JenisPerubahan;
import com.kelompok4.umkm.enums.Status;

import java.time.LocalDateTime;

/**
 * Entitas produk jual UMKM (mewarisi aturan stok dari ItemInventori).
 */
public class Produk extends ItemInventori {

    private int idProduk;
    private String namaProduk;
    private double hargaSatuan;
    private String satuan;

    public Produk() {
        super();
    }

    public Produk(int idProduk, String namaProduk, double hargaSatuan, String satuan,
                  int stokAwal, int batasMinimum, int idPengguna) {
        super();
        this.idProduk = idProduk;
        this.namaProduk = namaProduk;
        this.hargaSatuan = hargaSatuan;
        this.satuan = satuan;
        this.stokAwal = stokAwal;
        this.stok = stokAwal;
        this.stokMasuk = 0;
        this.stokKeluar = 0;
        this.batasMinimum = batasMinimum;
        this.status = Status.AKTIF;
        this.jenisPerubahan = JenisPerubahan.STOK_AWAL;
        this.jumlahPerubahan = stokAwal;
        this.alasanPerubahan = "Stok awal produk";
        this.waktuPerubahan = LocalDateTime.now();
        this.diubahOleh = idPengguna;
    }

    @Override
    public String getNama() {
        return namaProduk;
    }

    @Override
    public String getSatuan() {
        return satuan;
    }

    public boolean ubahHarga(double harga) {
        if (harga <= 0) {
            return false;
        }
        this.hargaSatuan = harga;
        return true;
    }

    public double hitungSubtotal(int jumlah) {
        if (jumlah <= 0) {
            return 0;
        }
        return this.hargaSatuan * jumlah;
    }

    public boolean bisaDijual(int jumlah) {
        return isAktif() && jumlah > 0 && this.stok >= jumlah;
    }

    public int getIdProduk() {
        return idProduk;
    }

    public void setIdProduk(int idProduk) {
        this.idProduk = idProduk;
    }

    public String getNamaProduk() {
        return namaProduk;
    }

    public void setNamaProduk(String namaProduk) {
        this.namaProduk = namaProduk;
    }

    public double getHargaSatuan() {
        return hargaSatuan;
    }

    public void setHargaSatuan(double hargaSatuan) {
        this.hargaSatuan = hargaSatuan;
    }

    public void setSatuan(String satuan) {
        this.satuan = satuan;
    }

    public int getStokBulat() {
        return (int) Math.round(this.stok);
    }

    public int getBatasMinimumBulat() {
        return (int) Math.round(this.batasMinimum);
    }
}
