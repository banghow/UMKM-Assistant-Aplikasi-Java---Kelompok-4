package com.kelompok4.umkm.analisis;

import com.kelompok4.umkm.enums.JenisInsight;

/**
 * Aturan informasional untuk membaca tren kenaikan atau penurunan omzet penjualan terhadap periode sebelumnya.
 */
public class AturanTrenPenjualan implements AturanInsight {

    @Override
    public boolean cek(HasilAnalisis h) {
        return h != null && h.getPerubahanPenjualan() != null;
    }

    @Override
    public String buatPesan(HasilAnalisis h) {
        if (!cek(h)) {
            return "Belum tersedia pembanding penjualan pada periode sebelumnya.";
        }
        double persen = h.getPerubahanPenjualan();
        if (persen >= 0) {
            return String.format("Tren penjualan naik sebesar %.1f%% dibandingkan periode sebelumnya.", persen);
        }
        return String.format("Tren penjualan turun sebesar %.1f%% dibandingkan periode sebelumnya.", Math.abs(persen));
    }

    @Override
    public String buatRekomendasi(HasilAnalisis h) {
        if (!cek(h)) {
            return "";
        }
        if (h.getPerubahanPenjualan() >= 0) {
            return "Pertahankan kualitas layanan kasir dan ketersediaan menu unggulan.";
        }
        return "Evaluasi jam ramai pelanggan dan pertimbangkan paket promo untuk menaikkan penjualan.";
    }

    @Override
    public JenisInsight getJenis() {
        return JenisInsight.TREN_PENJUALAN;
    }

    @Override
    public boolean isPeringatan() {
        return false;
    }
}
