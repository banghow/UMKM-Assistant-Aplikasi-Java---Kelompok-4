package com.kelompok4.umkm.enums;

/**
 * Golongan metode pembayaran.
 */
public enum JenisMetode {
    TUNAI("Tunai"),
    NON_TUNAI("Non-Tunai");

    private final String label;

    JenisMetode(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static JenisMetode fromLabel(String text) {
        if (text == null) {
            return null;
        }
        for (JenisMetode item : values()) {
            if (item.label.equalsIgnoreCase(text.trim()) || item.name().equalsIgnoreCase(text.trim())) {
                return item;
            }
        }
        return null;
    }
}
