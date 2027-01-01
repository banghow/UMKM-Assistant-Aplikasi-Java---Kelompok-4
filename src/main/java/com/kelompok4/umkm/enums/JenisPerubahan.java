package com.kelompok4.umkm.enums;

/**
 * Jenis penyebab perubahan stok terakhir pada ItemInventori (Produk & BahanBaku).
 */
public enum JenisPerubahan {
    STOK_AWAL("Stok Awal"),
    PENJUALAN("Penjualan"),
    PERUBAHAN_TRANSAKSI("Perubahan Transaksi"),
    PEMBATALAN("Pembatalan"),
    PENYESUAIAN("Penyesuaian"),
    PEMBELIAN("Pembelian"),
    PEMAKAIAN("Pemakaian");

    private final String label;

    JenisPerubahan(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static JenisPerubahan fromLabel(String text) {
        if (text == null) {
            return null;
        }
        for (JenisPerubahan item : values()) {
            if (item.label.equalsIgnoreCase(text.trim()) || item.name().equalsIgnoreCase(text.trim())) {
                return item;
            }
        }
        return null;
    }
}
