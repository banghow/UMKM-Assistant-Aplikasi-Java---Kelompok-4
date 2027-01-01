package com.kelompok4.umkm.keuangan;

import com.kelompok4.umkm.akun.Periode;
import com.kelompok4.umkm.dao.KeuanganDao;
import com.kelompok4.umkm.enums.JenisTransaksi;
import com.kelompok4.umkm.transaksi.MetodePembayaran;
import com.kelompok4.umkm.transaksi.Transaksi;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Pengelola catatan keuangan manual serta ringkasan arus kas Owner.
 */
public class PengelolaKeuangan {

    private final KeuanganDao keuanganDao;
    private List<Transaksi> daftarCatatan;

    public PengelolaKeuangan() {
        this(new KeuanganDao());
    }

    public PengelolaKeuangan(KeuanganDao keuanganDao) {
        this.keuanganDao = keuanganDao;
        this.daftarCatatan = new ArrayList<>();
    }

    public String tambahCatatan(LocalDate tgl, JenisTransaksi jenis, String kategori,
                                double total, String ket, MetodePembayaran m, int idPengguna) {
        if (tgl == null) {
            return "Tanggal catatan keuangan wajib diisi.";
        }
        if (jenis == null) {
            return "Jenis transaksi (Pemasukan/Pengeluaran) wajib dipilih.";
        }
        String katBersih = kategori == null ? "" : kategori.trim();
        if (katBersih.isEmpty() || katBersih.length() > 50) {
            return "Kategori wajib diisi (1 sampai 50 karakter).";
        }
        if (total <= 0) {
            return "Nominal total harus lebih dari 0.";
        }
        if (ket != null && ket.trim().length() > 255) {
            return "Keterangan maksimal 255 karakter.";
        }
        if (m == null || !m.isAktif()) {
            return "Metode pembayaran wajib dipilih dan berstatus Aktif.";
        }

        CatatanKeuangan catatan = new CatatanKeuangan(
                0,
                tgl,
                jenis,
                katBersih,
                Math.round(total * 100.0) / 100.0,
                ket != null ? ket.trim() : null,
                m,
                idPengguna
        );
        boolean tersimpan = keuanganDao.simpanCatatanManual(catatan);
        if (!tersimpan) {
            return "Gagal menyimpan catatan keuangan ke database.";
        }
        return "OK: Catatan " + jenis.getLabel() + " (" + katBersih + ") berhasil disimpan.";
    }

    public String ubahCatatan(int idTransaksi, LocalDate tgl, String kategori,
                              double total, String ket, MetodePembayaran m) {
        Transaksi target = keuanganDao.cariById(idTransaksi);
        if (target == null) {
            return "Catatan keuangan tidak ditemukan.";
        }
        if (!target.bolehDiubahLewatKeuangan() || !(target instanceof CatatanKeuangan)) {
            return "Catatan dari transaksi penjualan dikunci dan tidak dapat diubah lewat menu Keuangan.";
        }
        if (ket != null && ket.trim().length() > 255) {
            return "Keterangan maksimal 255 karakter.";
        }

        CatatanKeuangan catatan = (CatatanKeuangan) target;
        if (!catatan.ubah(tgl, kategori, total, ket, m)) {
            return "Data pembaruan catatan keuangan tidak valid (periksa tanggal, kategori 1-50 karakter, total > 0, dan metode aktif).";
        }
        boolean berhasil = keuanganDao.perbaruiCatatanManual(catatan);
        if (!berhasil) {
            return "Gagal memperbarui catatan keuangan di database.";
        }
        return "OK: Catatan keuangan #" + idTransaksi + " berhasil diperbarui.";
    }

    public String hapusCatatan(int idTransaksi) {
        Transaksi target = keuanganDao.cariById(idTransaksi);
        if (target == null) {
            return "Catatan keuangan tidak ditemukan.";
        }
        if (!target.bolehDiubahLewatKeuangan()) {
            return "Transaksi yang berasal dari penjualan tidak dapat dihapus lewat menu Keuangan.";
        }
        boolean terhapus = keuanganDao.hapusCatatanManual(idTransaksi);
        if (!terhapus) {
            return "Gagal menghapus catatan keuangan.";
        }
        return "OK: Catatan keuangan #" + idTransaksi + " berhasil dihapus.";
    }

    public RingkasanKas hitungRingkasan(Periode periode) {
        List<Transaksi> data = keuanganDao.ambilSemua(periode, null);
        this.daftarCatatan = data;
        return RingkasanKas.hitung(data);
    }

    public List<Transaksi> riwayat(Periode periode, JenisTransaksi jenis) {
        this.daftarCatatan = keuanganDao.ambilSemua(periode, jenis);
        return this.daftarCatatan;
    }

    public Transaksi cariById(int idTransaksi) {
        return keuanganDao.cariById(idTransaksi);
    }

    public List<Transaksi> getDaftarCatatan() {
        return daftarCatatan;
    }
}
