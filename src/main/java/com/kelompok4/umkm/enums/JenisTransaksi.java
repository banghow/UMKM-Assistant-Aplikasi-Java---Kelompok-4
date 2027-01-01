package com.kelompok4.umkm.enums;

/**
 * Arah arus kas pada transaksi.
 */
public enum JenisTransaksi {
    PEMASUKAN("Pemasukan"),
    PENGELUARAN("Pengeluaran");

    private final String label;

    JenisTransaksi(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static JenisTransaksi fromLabel(String text) {
        if (text == null) {
            return null;
        }
        for (JenisTransaksi item : values()) {
            if (item.label.equalsIgnoreCase(text.trim()) || item.name().equalsIgnoreCase(text.trim())) {
                return item;
            }
        }
        return null;
    }
}
