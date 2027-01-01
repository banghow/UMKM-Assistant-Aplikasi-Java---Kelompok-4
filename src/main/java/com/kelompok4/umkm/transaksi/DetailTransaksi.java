package com.kelompok4.umkm.transaksi;

import com.kelompok4.umkm.produk.Produk;

/**
 * Satu baris rincian item pada TransaksiPenjualan (komposisi dari TransaksiPenjualan).
 * Menyimpan salinan hargaSatuan saat transaksi agar riwayat tidak berubah ketika harga produk diperbarui.
 */
public class DetailTransaksi {

    private int idDetail;
    private Produk produk;
    private int jumlah;
    private double hargaSatuan;
    private double subtotal;

    public DetailTransaksi() {
    }

    public DetailTransaksi(int idDetail, Produk produk, int jumlah, double hargaSatuan) {
        this.idDetail = idDetail;
        this.produk = produk;
        this.jumlah = jumlah;
        this.hargaSatuan = hargaSatuan;
        hitungSubtotal();
    }

    public double hitungSubtotal() {
        this.subtotal = Math.round((this.jumlah * this.hargaSatuan) * 100.0) / 100.0;
        return this.subtotal;
    }

    public void ubahJumlah(int jumlahBaru) {
        if (jumlahBaru > 0) {
            this.jumlah = jumlahBaru;
            hitungSubtotal();
        }
    }

    public int getIdDetail() {
        return idDetail;
    }

    public void setIdDetail(int idDetail) {
        this.idDetail = idDetail;
    }

    public Produk getProduk() {
        return produk;
    }

    public void setProduk(Produk produk) {
        this.produk = produk;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        this.jumlah = jumlah;
    }

    public double getHargaSatuan() {
        return hargaSatuan;
    }

    public void setHargaSatuan(double hargaSatuan) {
        this.hargaSatuan = hargaSatuan;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }
}
