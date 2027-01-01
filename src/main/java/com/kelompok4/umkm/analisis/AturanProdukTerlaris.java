package com.kelompok4.umkm.analisis;

import com.kelompok4.umkm.enums.JenisInsight;

/**
 * Aturan informasional untuk menampilkan produk terlaris pada periode yang dianalisis.
 */
public class AturanProdukTerlaris implements AturanInsight {

    @Override
    public boolean cek(HasilAnalisis h) {
        return h != null && h.getProdukTerlaris() != null && h.getProdukTerlaris().getJumlahTerjual() > 0;
    }

    @Override
    public String buatPesan(HasilAnalisis h) {
        if (!cek(h)) {
            return "Belum ada produk terjual pada periode ini.";
        }
        ProdukTerlaris top = h.getProdukTerlaris();
        return "Produk terlaris periode ini adalah \"" + top.getNamaProduk()
                + "\" dengan total terjual " + top.getJumlahTerjual() + " porsi/unit.";
    }

    @Override
    public String buatRekomendasi(HasilAnalisis h) {
        if (!cek(h)) {
            return "";
        }
        return "Pastikan bahan baku resep untuk \"" + h.getProdukTerlaris().getNamaProduk()
                + "\" selalu tersedia agar penjualan tetap optimal.";
    }

    @Override
    public JenisInsight getJenis() {
        return JenisInsight.PRODUK_TERLARIS;
    }

    @Override
    public boolean isPeringatan() {
        return false;
    }
}
