package com.kelompok4.umkm.keuangan;

import com.kelompok4.umkm.akun.Pengguna;
import com.kelompok4.umkm.akun.Periode;
import com.kelompok4.umkm.transaksi.Transaksi;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Laporan seluruh arus kas keluar (pengeluaran operasional dan belanja bahan).
 */
public class LaporanPengeluaran extends Laporan {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private final List<Transaksi> daftarTransaksi;

    public LaporanPengeluaran(Periode periode, Pengguna pembuat, List<Transaksi> daftarTransaksi) {
        super(periode, pembuat);
        this.daftarTransaksi = daftarTransaksi != null ? daftarTransaksi : new ArrayList<>();
    }

    @Override
    protected List<BarisLaporan> ambilData() {
        List<BarisLaporan> hasil = new ArrayList<>();
        for (Transaksi t : daftarTransaksi) {
            if (t != null && !t.isPemasukan()) {
                String tgl = t.getTanggal() != null ? t.getTanggal().format(FMT) : "-";
                String label = t.getKategori() + " (" + tgl + ")";
                String info = "Metode: " + (t.getMetode() != null ? t.getMetode().getNamaMetode() : "-")
                        + (t.getKeterangan() != null && !t.getKeterangan().isEmpty() ? " | " + t.getKeterangan() : "");
                hasil.add(new BarisLaporan(label, 1, t.getTotal(), "catatan", info));
            }
        }
        return hasil;
    }

    @Override
    public String getJudul() {
        return "Laporan Kas Pengeluaran";
    }
}
