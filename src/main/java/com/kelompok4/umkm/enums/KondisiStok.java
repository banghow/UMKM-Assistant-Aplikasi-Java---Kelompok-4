package com.kelompok4.umkm.enums;

/**
 * Kondisi ketersediaan stok pada produk maupun bahan baku.
 */
public enum KondisiStok {
    HABIS("Habis"),
    MENIPIS("Menipis"),
    AMAN("Aman");

    private final String label;

    KondisiStok(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static KondisiStok fromLabel(String text) {
        if (text == null) {
            return null;
        }
        for (KondisiStok item : values()) {
            if (item.label.equalsIgnoreCase(text.trim()) || item.name().equalsIgnoreCase(text.trim())) {
                return item;
            }
        }
        return null;
    }
}
