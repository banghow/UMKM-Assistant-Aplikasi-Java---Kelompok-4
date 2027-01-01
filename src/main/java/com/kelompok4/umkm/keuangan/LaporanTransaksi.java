package com.kelompok4.umkm.keuangan;

import com.kelompok4.umkm.akun.Pengguna;
import com.kelompok4.umkm.akun.Periode;
import com.kelompok4.umkm.transaksi.DetailTransaksi;
import com.kelompok4.umkm.transaksi.TransaksiPenjualan;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Laporan daftar transaksi penjualan beserta jumlah item dan total nominal per transaksi.
 */
public class LaporanTransaksi extends Laporan {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
    private final List<TransaksiPenjualan> daftarTransaksi;

    public LaporanTransaksi(Periode periode, Pengguna pembuat, List<TransaksiPenjualan> daftarTransaksi) {
        super(periode, pembuat);
        this.daftarTransaksi = daftarTransaksi != null ? daftarTransaksi : new ArrayList<>();
    }

    @Override
    protected List<BarisLaporan> ambilData() {
        List<BarisLaporan> hasil = new ArrayList<>();
        for (TransaksiPenjualan t : daftarTransaksi) {
            int totalItem = 0;
            for (DetailTransaksi d : t.getDetail()) {
                totalItem += d.getJumlah();
            }
            String tgl = t.getTanggal() != null ? t.getTanggal().format(FMT) : "-";
            String metode = t.getMetode() != null ? t.getMetode().getNamaMetode() : "-";
            String kasir = t.getNamaPengguna() != null ? t.getNamaPengguna() : "Kasir";
            String label = "TRX-" + String.format("%06d", t.getIdTransaksi()) + " (" + tgl + ")";
            String info = "Metode: " + metode + " | Kasir: " + kasir;
            hasil.add(new BarisLaporan(label, totalItem, t.getTotal(), "item", info));
        }
        return hasil;
    }

    @Override
    public String getJudul() {
        return "Laporan Transaksi Penjualan";
    }
}
