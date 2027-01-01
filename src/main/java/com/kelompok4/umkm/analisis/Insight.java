package com.kelompok4.umkm.analisis;

import com.kelompok4.umkm.enums.JenisInsight;

/**
 * Hasil evaluasi aturan UMKM Assistant yang dapat ditampilkan di dashboard atau disimpan ke transaksi.
 */
public class Insight {

    private JenisInsight jenisInsight;
    private String pesanInsight;
    private String rekomendasi;

    public Insight(JenisInsight jenisInsight, String pesanInsight, String rekomendasi) {
        this.jenisInsight = jenisInsight;
        this.pesanInsight = pesanInsight;
        this.rekomendasi = rekomendasi;
    }

    public String getRingkasan() {
        String label = jenisInsight != null ? jenisInsight.getLabel() : "Informasi";
        if (rekomendasi != null && !rekomendasi.trim().isEmpty()) {
            return "[" + label + "] " + pesanInsight + " | Rekomendasi: " + rekomendasi;
        }
        return "[" + label + "] " + pesanInsight;
    }

    public boolean isPeringatan() {
        return jenisInsight == JenisInsight.STOK_MENIPIS
                || jenisInsight == JenisInsight.PENGELUARAN_MELEBIHI_PEMASUKAN;
    }

    public JenisInsight getJenisInsight() {
        return jenisInsight;
    }

    public void setJenisInsight(JenisInsight jenisInsight) {
        this.jenisInsight = jenisInsight;
    }

    public String getPesanInsight() {
        return pesanInsight;
    }

    public void setPesanInsight(String pesanInsight) {
        this.pesanInsight = pesanInsight;
    }

    public String getRekomendasi() {
        return rekomendasi;
    }

    public void setRekomendasi(String rekomendasi) {
        this.rekomendasi = rekomendasi;
    }
}
