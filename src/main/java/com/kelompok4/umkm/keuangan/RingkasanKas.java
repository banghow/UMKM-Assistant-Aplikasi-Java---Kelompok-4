package com.kelompok4.umkm.keuangan;

import com.kelompok4.umkm.transaksi.Transaksi;

import java.util.List;

/**
 * Ringkasan arus kas (total pemasukan, total pengeluaran, dan selisih kas) pada periode tertentu.
 */
public class RingkasanKas {

    private final double totalPemasukan;
    private final double totalPengeluaran;

    public RingkasanKas(double totalPemasukan, double totalPengeluaran) {
        this.totalPemasukan = Math.round(totalPemasukan * 100.0) / 100.0;
        this.totalPengeluaran = Math.round(totalPengeluaran * 100.0) / 100.0;
    }

    public double getSelisihKas() {
        return Math.round((totalPemasukan - totalPengeluaran) * 100.0) / 100.0;
    }

    public static RingkasanKas hitung(List<Transaksi> data) {
        double masuk = 0;
        double keluar = 0;
        if (data != null) {
            for (Transaksi t : data) {
                if (t != null) {
                    if (t.isPemasukan()) {
                        masuk += t.getTotal();
                    } else {
                        keluar += t.getTotal();
                    }
                }
            }
        }
        return new RingkasanKas(masuk, keluar);
    }

    public double getTotalPemasukan() {
        return totalPemasukan;
    }

    public double getTotalPengeluaran() {
        return totalPengeluaran;
    }
}
