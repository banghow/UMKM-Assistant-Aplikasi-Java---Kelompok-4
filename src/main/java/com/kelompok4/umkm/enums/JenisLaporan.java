package com.kelompok4.umkm.enums;

/**
 * Jenis laporan yang dapat dihasilkan melalui LaporanFactory.
 */
public enum JenisLaporan {
    TRANSAKSI("Transaksi"),
    PENJUALAN("Penjualan"),
    PEMASUKAN("Pemasukan"),
    PENGELUARAN("Pengeluaran"),
    STOK("Stok");

    private final String label;

    JenisLaporan(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static JenisLaporan fromLabel(String text) {
        if (text == null) {
            return null;
        }
        for (JenisLaporan item : values()) {
            if (item.label.equalsIgnoreCase(text.trim()) || item.name().equalsIgnoreCase(text.trim())) {
                return item;
            }
        }
        return null;
    }
}
