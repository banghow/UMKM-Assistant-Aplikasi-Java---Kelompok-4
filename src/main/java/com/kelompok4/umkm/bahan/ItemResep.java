package com.kelompok4.umkm.bahan;

/**
 * Satu item takaran bahan baku per porsi produk di dalam Resep (komposisi dari Resep).
 */
public class ItemResep {

    private BahanBaku bahan;
    private double jumlahPerPorsi;

    public ItemResep(BahanBaku bahan, double jumlahPerPorsi) {
        this.bahan = bahan;
        this.jumlahPerPorsi = Math.round(jumlahPerPorsi * 1000.0) / 1000.0;
    }

    public double hitungKebutuhan(int jumlahPorsi) {
        if (jumlahPorsi <= 0 || jumlahPerPorsi <= 0) {
            return 0;
        }
        return Math.round((jumlahPorsi * jumlahPerPorsi) * 1000.0) / 1000.0;
    }

    public boolean isValid() {
        return bahan != null && bahan.bolehDipakaiResep() && jumlahPerPorsi > 0;
    }

    public BahanBaku getBahan() {
        return bahan;
    }

    public void setBahan(BahanBaku bahan) {
        this.bahan = bahan;
    }

    public double getJumlahPerPorsi() {
        return jumlahPerPorsi;
    }

    public void setJumlahPerPorsi(double jumlahPerPorsi) {
        this.jumlahPerPorsi = Math.round(jumlahPerPorsi * 1000.0) / 1000.0;
    }
}
