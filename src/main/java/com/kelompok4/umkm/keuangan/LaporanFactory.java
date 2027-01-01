package com.kelompok4.umkm.keuangan;

import com.kelompok4.umkm.akun.Pengguna;
import com.kelompok4.umkm.akun.Periode;
import com.kelompok4.umkm.dao.BahanDao;
import com.kelompok4.umkm.dao.KeuanganDao;
import com.kelompok4.umkm.dao.ProdukDao;
import com.kelompok4.umkm.dao.TransaksiDao;
import com.kelompok4.umkm.enums.JenisLaporan;
import com.kelompok4.umkm.enums.JenisTransaksi;
import com.kelompok4.umkm.enums.Role;
import com.kelompok4.umkm.produk.ItemInventori;

import java.util.ArrayList;
import java.util.List;

/**
 * Factory untuk membuat objek Laporan sesuai jenis serta membatasi hak akses peran pengguna.
 */
public class LaporanFactory {

    private LaporanFactory() {
    }

    public static boolean boleh(JenisLaporan jenis, Role role) {
        if (jenis == null || role == null || role == Role.ADMINISTRATOR) {
            return false;
        }
        if (role == Role.OWNER) {
            return true;
        }
        // Employee hanya boleh mengakses Laporan Transaksi dan Laporan Stok
        return jenis == JenisLaporan.TRANSAKSI || jenis == JenisLaporan.STOK;
    }

    public static Laporan buat(JenisLaporan jenis, Periode periode, Pengguna p) {
        if (p == null || !boleh(jenis, p.getRole())) {
            throw new IllegalArgumentException("Peran pengguna tidak memiliki hak akses untuk jenis laporan tersebut.");
        }

        TransaksiDao transaksiDao = new TransaksiDao();
        KeuanganDao keuanganDao = new KeuanganDao();
        ProdukDao produkDao = new ProdukDao();
        BahanDao bahanDao = new BahanDao();

        Laporan laporan;
        if (jenis == JenisLaporan.TRANSAKSI) {
            laporan = new LaporanTransaksi(periode, p, transaksiDao.ambilRiwayatPenjualan(periode));
        } else if (jenis == JenisLaporan.PENJUALAN) {
            laporan = new LaporanPenjualan(periode, p, transaksiDao.ambilDetailPenjualan(periode));
        } else if (jenis == JenisLaporan.PEMASUKAN) {
            laporan = new LaporanPemasukan(periode, p, keuanganDao.ambilSemua(periode, JenisTransaksi.PEMASUKAN));
        } else if (jenis == JenisLaporan.PENGELUARAN) {
            laporan = new LaporanPengeluaran(periode, p, keuanganDao.ambilSemua(periode, JenisTransaksi.PENGELUARAN));
        } else {
            List<ItemInventori> semuaItem = new ArrayList<>();
            semuaItem.addAll(produkDao.ambilSemua());
            semuaItem.addAll(bahanDao.ambilSemua());
            laporan = new LaporanStok(periode, p, semuaItem);
        }

        laporan.generate();
        return laporan;
    }
}
