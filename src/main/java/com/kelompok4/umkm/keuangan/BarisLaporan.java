package com.kelompok4.umkm.keuangan;

/**
 * Satu baris data terstruktur pada seluruh jenis laporan.
 */
public class BarisLaporan {

    private String label;
    private double jumlah;
    private double nilai;
    private String satuan;
    private String keterangan;

    public BarisLaporan(String label, double jumlah, double nilai) {
        this(label, jumlah, nilai, "", "");
    }

    public BarisLaporan(String label, double jumlah, double nilai, String satuan, String keterangan) {
        this.label = label;
        this.jumlah = jumlah;
        this.nilai = nilai;
        this.satuan = satuan != null ? satuan : "";
        this.keterangan = keterangan != null ? keterangan : "";
    }

    public String getLabel() {
        return label;
    }

    public double getJumlah() {
        return jumlah;
    }

    public double getNilai() {
        return nilai;
    }

    public String getSatuan() {
        return satuan;
    }

    public String getKeterangan() {
        return keterangan;
    }
}
