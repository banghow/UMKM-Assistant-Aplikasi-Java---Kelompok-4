package com.kelompok4.umkm.analisis;

import com.kelompok4.umkm.bahan.BahanBaku;
import com.kelompok4.umkm.enums.JenisInsight;
import com.kelompok4.umkm.produk.Produk;

import java.util.ArrayList;
import java.util.List;

/**
 * Aturan peringatan jika ada produk atau bahan baku aktif yang stoknya menipis atau habis.
 */
public class AturanStokMenipis implements AturanInsight {

    @Override
    public boolean cek(HasilAnalisis h) {
        return h != null && h.adaStokMenipis();
    }

    @Override
    public String buatPesan(HasilAnalisis h) {
        if (!cek(h)) {
            return "Seluruh stok produk dan bahan baku aktif masih dalam kondisi aman.";
        }
        List<String> rincian = new ArrayList<>();
        for (Produk p : h.getProdukStokMenipis()) {
            rincian.add(p.getNamaProduk() + " (" + p.getStokBulat() + "/" + p.getBatasMinimumBulat() + " " + p.getSatuan() + ")");
        }
        for (BahanBaku b : h.getBahanStokMenipis()) {
            rincian.add(b.getNamaBahan() + " (" + formatAngka(b.getStok()) + "/" + formatAngka(b.getBatasMinimum()) + " " + b.getSatuan() + ")");
        }
        return "Stok menipis atau habis pada: " + String.join(", ", rincian) + ".";
    }

    @Override
    public String buatRekomendasi(HasilAnalisis h) {
        if (!cek(h)) {
            return "";
        }
        return "Segera lakukan pembelian bahan atau penambahan stok produk yang menipis dan catat pengeluarannya di menu Keuangan.";
    }

    @Override
    public JenisInsight getJenis() {
        return JenisInsight.STOK_MENIPIS;
    }

    @Override
    public boolean isPeringatan() {
        return true;
    }

    private String formatAngka(double angka) {
        if (Math.abs(angka - Math.round(angka)) < 1e-6) {
            return String.valueOf((long) Math.round(angka));
        }
        return String.format("%.3f", angka).replaceAll("0+$", "").replaceAll("\\.$", "");
    }
}
