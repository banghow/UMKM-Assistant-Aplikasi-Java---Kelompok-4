package com.kelompok4.umkm.enums;

/**
 * Status aktif/nonaktif untuk pengguna, produk, bahan baku, dan metode pembayaran.
 */
public enum Status {
    AKTIF("Aktif"),
    NONAKTIF("Nonaktif");

    private final String label;

    Status(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static Status fromLabel(String text) {
        if (text == null) {
            return null;
        }
        for (Status item : values()) {
            if (item.label.equalsIgnoreCase(text.trim()) || item.name().equalsIgnoreCase(text.trim())) {
                return item;
            }
        }
        return null;
    }
}
