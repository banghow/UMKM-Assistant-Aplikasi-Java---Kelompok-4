package com.kelompok4.umkm.keuangan;

import com.kelompok4.umkm.enums.JenisTransaksi;
import com.kelompok4.umkm.enums.SumberTransaksi;
import com.kelompok4.umkm.transaksi.MetodePembayaran;
import com.kelompok4.umkm.transaksi.Transaksi;

import java.time.LocalDate;

/**
 * Pencatatan pemasukan atau pengeluaran manual di luar transaksi penjualan kasir
 * (misalnya modal, listrik, gaji, pembelian bahan).
 */
public class CatatanKeuangan extends Transaksi {

    public CatatanKeuangan() {
        super();
    }

    public CatatanKeuangan(int idTransaksi, LocalDate tanggal, JenisTransaksi jenis, String kategori,
                           double total, String keterangan, MetodePembayaran metode, int idPengguna) {
        super();
        this.idTransaksi = idTransaksi;
        this.tanggal = tanggal != null ? tanggal.atStartOfDay() : null;
        this.jenis = jenis;
        this.kategori = kategori;
        this.total = total;
        this.keterangan = keterangan;
        this.metode = metode;
        this.idPengguna = idPengguna;
    }

    public boolean ubah(LocalDate tanggal, String kategori, double total, String ket, MetodePembayaran m) {
        if (tanggal == null || kategori == null || kategori.trim().isEmpty() || kategori.trim().length() > 50) {
            return false;
        }
        if (total <= 0 || m == null || !m.isAktif()) {
            return false;
        }
        this.tanggal = tanggal.atStartOfDay();
        this.kategori = kategori.trim();
        this.total = Math.round(total * 100.0) / 100.0;
        this.keterangan = ket != null ? ket.trim() : null;
        this.metode = m;
        return true;
    }

    @Override
    public SumberTransaksi getSumber() {
        return SumberTransaksi.MANUAL;
    }

    @Override
    public boolean bolehDiubahLewatKeuangan() {
        return true;
    }

    @Override
    public String getRingkasan() {
        String labelJenis = jenis != null ? jenis.getLabel() : "-";
        return labelJenis + " [" + kategori + "] = Rp " + Math.round(total);
    }
}
