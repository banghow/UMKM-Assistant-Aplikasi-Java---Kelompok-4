package com.kelompok4.umkm.enums;

/**
 * Peran pengguna pada UMKM Assistant.
 */
public enum Role {
    OWNER("Owner"),
    EMPLOYEE("Employee"),
    ADMINISTRATOR("Administrator");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static Role fromLabel(String text) {
        if (text == null) {
            return null;
        }
        for (Role item : values()) {
            if (item.label.equalsIgnoreCase(text.trim()) || item.name().equalsIgnoreCase(text.trim())) {
                return item;
            }
        }
        return null;
    }
}
