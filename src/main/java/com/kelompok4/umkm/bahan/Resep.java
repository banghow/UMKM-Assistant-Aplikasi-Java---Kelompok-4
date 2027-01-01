package com.kelompok4.umkm.bahan;

import com.kelompok4.umkm.produk.Produk;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Resep produk yang memetakan satu Produk dengan kumpulan ItemResep bahan baku.
 */
public class Resep {

    private Produk produk;
    private final List<ItemResep> daftarBahan;

    public Resep(Produk produk) {
        this.produk = produk;
        this.daftarBahan = new ArrayList<>();
    }

    public boolean tambahBahan(BahanBaku b, double jumlahPerPorsi) {
        if (b == null || !b.bolehDipakaiResep() || jumlahPerPorsi <= 0) {
            return false;
        }
        for (ItemResep item : daftarBahan) {
            if (item.getBahan() != null && item.getBahan().getIdBahan() == b.getIdBahan()) {
                return false;
            }
        }
        daftarBahan.add(new ItemResep(b, jumlahPerPorsi));
        return true;
    }

    public void hapusBahan(int idBahan) {
        daftarBahan.removeIf(item -> item.getBahan() != null && item.getBahan().getIdBahan() == idBahan);
    }

    public boolean isValid() {
        if (produk == null || daftarBahan.isEmpty()) {
            return false;
        }
        List<Integer> terpakai = new ArrayList<>();
        for (ItemResep item : daftarBahan) {
            if (!item.isValid()) {
                return false;
            }
            int idB = item.getBahan().getIdBahan();
            if (terpakai.contains(idB)) {
                return false;
            }
            terpakai.add(idB);
        }
        return true;
    }

    public Map<BahanBaku, Double> hitungKebutuhan(int jumlahProduk) {
        Map<BahanBaku, Double> kebutuhan = new LinkedHashMap<>();
        if (jumlahProduk <= 0) {
            return kebutuhan;
        }
        for (ItemResep item : daftarBahan) {
            if (item.getBahan() != null && item.getJumlahPerPorsi() > 0) {
                double butuh = item.hitungKebutuhan(jumlahProduk);
                double sebelum = kebutuhan.getOrDefault(item.getBahan(), 0.0);
                double total = Math.round((sebelum + butuh) * 1000.0) / 1000.0;
                kebutuhan.put(item.getBahan(), total);
            }
        }
        return kebutuhan;
    }

    public Produk getProduk() {
        return produk;
    }

    public void setProduk(Produk produk) {
        this.produk = produk;
    }

    public List<ItemResep> getDaftarBahan() {
        return daftarBahan;
    }
}
