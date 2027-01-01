package com.kelompok4.umkm.transaksi;

import com.kelompok4.umkm.analisis.Insight;
import com.kelompok4.umkm.enums.JenisTransaksi;
import com.kelompok4.umkm.enums.SumberTransaksi;

import java.time.LocalDateTime;

/**
 * Kelas abstrak induk seluruh pencatatan arus kas: TransaksiPenjualan maupun CatatanKeuangan.
 */
public abstract class Transaksi {

    protected int idTransaksi;
    protected LocalDateTime tanggal;
    protected JenisTransaksi jenis;
    protected String kategori;
    protected double total;
    protected String keterangan;
    protected MetodePembayaran metode;
    protected int idPengguna;
    protected Insight insight;
    protected String namaPengguna;

    protected Transaksi() {
        this.tanggal = LocalDateTime.now();
    }

    public abstract SumberTransaksi getSumber();

    public abstract boolean bolehDiubahLewatKeuangan();

    public abstract String getRingkasan();

    public double getTotal() {
        return total;
    }

    public boolean isPemasukan() {
        return this.jenis == JenisTransaksi.PEMASUKAN;
    }

    public void setInsight(Insight i) {
        this.insight = i;
    }

    public Insight getInsight() {
        return insight;
    }

    public int getIdTransaksi() {
        return idTransaksi;
    }

    public void setIdTransaksi(int idTransaksi) {
        this.idTransaksi = idTransaksi;
    }

    public LocalDateTime getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDateTime tanggal) {
        this.tanggal = tanggal;
    }

    public JenisTransaksi getJenis() {
        return jenis;
    }

    public void setJenis(JenisTransaksi jenis) {
        this.jenis = jenis;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    public MetodePembayaran getMetode() {
        return metode;
    }

    public void setMetode(MetodePembayaran metode) {
        this.metode = metode;
    }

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
}
