package com.kelompok4.umkm.analisis;

import com.kelompok4.umkm.akun.Periode;
import com.kelompok4.umkm.bahan.BahanBaku;
import com.kelompok4.umkm.produk.Produk;

import java.util.ArrayList;
import java.util.List;

/**
 * Hasil agregasi data penjualan, stok menipis, dan arus kas untuk dievaluasi oleh UmkmAssistant.
 */
public class HasilAnalisis {

    private Periode periode;
    private ProdukTerlaris produkTerlaris;
    private Double perubahanPenjualan;
    private List<Produk> produkStokMenipis;
    private List<BahanBaku> bahanStokMenipis;
    private double totalPemasukan;
    private double totalPengeluaran;
    private double penjualanPeriodeIni;
    private double penjualanPeriodeLalu;

    public HasilAnalisis(Periode periode,
                         ProdukTerlaris produkTerlaris,
                         Double perubahanPenjualan,
                         List<Produk> produkStokMenipis,
                         List<BahanBaku> bahanStokMenipis,
                         double totalPemasukan,
                         double totalPengeluaran) {
        this.periode = periode;
        this.produkTerlaris = produkTerlaris;
        this.perubahanPenjualan = perubahanPenjualan;
        this.produkStokMenipis = produkStokMenipis != null ? produkStokMenipis : new ArrayList<>();
        this.bahanStokMenipis = bahanStokMenipis != null ? bahanStokMenipis : new ArrayList<>();
        this.totalPemasukan = totalPemasukan;
        this.totalPengeluaran = totalPengeluaran;
    }

    public Double getPerubahanPenjualan() {
        return perubahanPenjualan;
    }

    public boolean adaStokMenipis() {
        return !produkStokMenipis.isEmpty() || !bahanStokMenipis.isEmpty();
    }

    public boolean pengeluaranLebihBesar() {
        return totalPengeluaran > totalPemasukan;
    }

    public Periode getPeriode() {
        return periode;
    }

    public ProdukTerlaris getProdukTerlaris() {
        return produkTerlaris;
    }

    public List<Produk> getProdukStokMenipis() {
        return produkStokMenipis;
    }

    public List<BahanBaku> getBahanStokMenipis() {
        return bahanStokMenipis;
    }

    public double getTotalPemasukan() {
        return totalPemasukan;
    }

    public double getTotalPengeluaran() {
        return totalPengeluaran;
    }

    public double getSelisihKas() {
        return Math.round((totalPemasukan - totalPengeluaran) * 100.0) / 100.0;
    }

    public double getPenjualanPeriodeIni() {
        return penjualanPeriodeIni;
    }

    public void setPenjualanPeriodeIni(double penjualanPeriodeIni) {
        this.penjualanPeriodeIni = penjualanPeriodeIni;
    }

    public double getPenjualanPeriodeLalu() {
        return penjualanPeriodeLalu;
    }

    public void setPenjualanPeriodeLalu(double penjualanPeriodeLalu) {
        this.penjualanPeriodeLalu = penjualanPeriodeLalu;
    }
}
