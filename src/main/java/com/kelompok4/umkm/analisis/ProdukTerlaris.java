package com.kelompok4.umkm.analisis;

/**
 * Data produk terlaris beserta total porsi terjual dalam periode analisis.
 */
public class ProdukTerlaris {

    private String namaProduk;
    private int jumlahTerjual;

    public ProdukTerlaris(String namaProduk, int jumlahTerjual) {
        this.namaProduk = namaProduk;
        this.jumlahTerjual = jumlahTerjual;
    }

    public String getNamaProduk() {
        return namaProduk;
    }

    public int getJumlahTerjual() {
        return jumlahTerjual;
    }
}
