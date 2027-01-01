package com.kelompok4.umkm.enums;

/**
 * Kategori aturan analisis pada UMKM Assistant.
 */
public enum JenisInsight {
    STOK_MENIPIS("Stok Menipis"),
    PENGELUARAN_MELEBIHI_PEMASUKAN("Pengeluaran Melebihi Pemasukan"),
    PRODUK_TERLARIS("Produk Terlaris"),
    TREN_PENJUALAN("Tren Penjualan");

    private final String label;

    JenisInsight(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static JenisInsight fromLabel(String text) {
        if (text == null) {
            return null;
        }
        for (JenisInsight item : values()) {
            if (item.label.equalsIgnoreCase(text.trim()) || item.name().equalsIgnoreCase(text.trim())) {
                return item;
            }
        }
        return null;
    }
}
