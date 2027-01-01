package com.kelompok4.umkm.enums;

/**
 * Sumber pencatatan transaksi (kasir penjualan atau input keuangan manual).
 */
public enum SumberTransaksi {
    PENJUALAN("Penjualan"),
    MANUAL("Manual");

    private final String label;

    SumberTransaksi(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static SumberTransaksi fromLabel(String text) {
        if (text == null) {
            return null;
        }
        for (SumberTransaksi item : values()) {
            if (item.label.equalsIgnoreCase(text.trim()) || item.name().equalsIgnoreCase(text.trim())) {
                return item;
            }
        }
        return null;
    }
}
