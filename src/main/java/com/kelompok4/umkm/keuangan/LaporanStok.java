package com.kelompok4.umkm.keuangan;

import com.kelompok4.umkm.akun.Pengguna;
import com.kelompok4.umkm.akun.Periode;
import com.kelompok4.umkm.produk.ItemInventori;
import com.kelompok4.umkm.produk.Produk;

import java.util.ArrayList;
import java.util.List;

/**
 * Laporan posisi dan kondisi stok gabungan Produk dan Bahan Baku melalui polimorfisme ItemInventori.
 */
public class LaporanStok extends Laporan {

    private final List<ItemInventori> daftarItem;

    public LaporanStok(Periode periode, Pengguna pembuat, List<ItemInventori> daftarItem) {
        super(periode, pembuat);
        this.daftarItem = daftarItem != null ? daftarItem : new ArrayList<>();
    }

    @Override
    protected List<BarisLaporan> ambilData() {
        List<BarisLaporan> hasil = new ArrayList<>();
        for (ItemInventori item : daftarItem) {
            if (item != null) {
                String jenisItem = (item instanceof Produk) ? "Produk" : "Bahan Baku";
                String info = jenisItem + " | Kondisi: " + item.getKondisiStok().getLabel()
                        + " | Batas Min: " + formatAngka(item.getBatasMinimum()) + " " + item.getSatuan();
                hasil.add(new BarisLaporan(
                        item.getNama(),
                        item.getStok(),
                        item.getBatasMinimum(),
                        item.getSatuan(),
                        info
                ));
            }
        }
        return hasil;
    }

    @Override
    protected double hitungTotal() {
        // Mengikuti Data Dictionary: total_laporan untuk Laporan Stok adalah jumlah baris item produk dan bahan
        return baris.size();
    }

    @Override
    public String getJudul() {
        return "Laporan Posisi & Kondisi Stok";
    }

    private String formatAngka(double v) {
        if (Math.abs(v - Math.round(v)) < 1e-6) {
            return String.valueOf((long) Math.round(v));
        }
        return String.format("%.3f", v).replaceAll("0+$", "").replaceAll("\\.$", "");
    }
}
