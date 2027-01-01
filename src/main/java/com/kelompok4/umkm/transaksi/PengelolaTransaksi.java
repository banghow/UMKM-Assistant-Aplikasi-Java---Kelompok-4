package com.kelompok4.umkm.transaksi;

import com.kelompok4.umkm.akun.Pengguna;
import com.kelompok4.umkm.akun.Periode;
import com.kelompok4.umkm.akun.SesiLogin;
import com.kelompok4.umkm.bahan.BahanBaku;
import com.kelompok4.umkm.bahan.BahanManager;
import com.kelompok4.umkm.bahan.Resep;
import com.kelompok4.umkm.config.KoneksiDatabase;
import com.kelompok4.umkm.dao.BahanDao;
import com.kelompok4.umkm.dao.ProdukDao;
import com.kelompok4.umkm.dao.ResepDao;
import com.kelompok4.umkm.dao.TransaksiDao;
import com.kelompok4.umkm.enums.JenisPerubahan;
import com.kelompok4.umkm.enums.JenisTransaksi;
import com.kelompok4.umkm.produk.Produk;
import com.kelompok4.umkm.produk.ProdukManager;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Pengelola proses inti transaksi penjualan kasir:
 * validasi stok produk + kebutuhan bahan baku via resep, simpan atomik, cetak struk,
 * ubah jumlah transaksi, pembatalan transaksi, serta riwayat.
 */
public class PengelolaTransaksi {

    private final ProdukManager produkManager;
    private final BahanManager bahanManager;
    private final TransaksiDao transaksiDao;
    private final ProdukDao produkDao;
    private final BahanDao bahanDao;
    private final ResepDao resepDao;

    public PengelolaTransaksi() {
        this(new ProdukManager(), new BahanManager(), new TransaksiDao(), new ProdukDao(), new BahanDao(), new ResepDao());
    }

    public PengelolaTransaksi(ProdukManager produkManager, BahanManager bahanManager) {
        this(produkManager, bahanManager, new TransaksiDao(), new ProdukDao(), new BahanDao(), new ResepDao());
    }

    public PengelolaTransaksi(ProdukManager produkManager, BahanManager bahanManager,
                              TransaksiDao transaksiDao, ProdukDao produkDao,
                              BahanDao bahanDao, ResepDao resepDao) {
        this.produkManager = produkManager;
        this.bahanManager = bahanManager;
        this.transaksiDao = transaksiDao;
        this.produkDao = produkDao;
        this.bahanDao = bahanDao;
        this.resepDao = resepDao;
    }

    public TransaksiPenjualan buatTransaksiBaru() {
        return new TransaksiPenjualan();
    }

    /**
     * Memvalidasi kecukupan stok produk dan akumulasi kebutuhan bahan baku lewat resep.
     * Mengembalikan string kosong ("") jika seluruh stok mencukupi, atau pesan kesalahan rinci bila kurang.
     */
    public String validasiStok(TransaksiPenjualan t) {
        if (t == null || t.getDetail().isEmpty()) {
            return "Pilih minimal satu produk aktif untuk transaksi penjualan.";
        }

        Map<Integer, Double> kebutuhanBahanTotal = new LinkedHashMap<>();
        Map<Integer, BahanBaku> referensiBahan = new LinkedHashMap<>();

        for (DetailTransaksi d : t.getDetail()) {
            if (d.getProduk() == null) {
                return "Terdapat item produk yang tidak valid.";
            }
            Produk segar = produkManager.cariById(d.getProduk().getIdProduk());
            if (segar == null) {
                return "Produk '" + d.getProduk().getNamaProduk() + "' tidak ditemukan.";
            }
            if (!segar.isAktif()) {
                return "Produk '" + segar.getNamaProduk() + "' berstatus Nonaktif dan tidak dapat dijual.";
            }
            if (d.getJumlah() <= 0) {
                return "Jumlah pembelian untuk '" + segar.getNamaProduk() + "' harus lebih dari 0.";
            }
            if (!segar.bisaDijual(d.getJumlah())) {
                return "Stok produk '" + segar.getNamaProduk() + "' tidak mencukupi (tersedia "
                        + segar.getStokBulat() + " " + segar.getSatuan() + ", diminta " + d.getJumlah() + ").";
            }

            Resep resep = bahanManager.getResep(segar.getIdProduk());
            if (resep != null && !resep.getDaftarBahan().isEmpty()) {
                Map<BahanBaku, Double> kebutuhanProduk = resep.hitungKebutuhan(d.getJumlah());
                for (Map.Entry<BahanBaku, Double> entry : kebutuhanProduk.entrySet()) {
                    BahanBaku b = entry.getKey();
                    if (!b.isAktif()) {
                        return "Bahan baku '" + b.getNamaBahan() + "' pada resep '"
                                + segar.getNamaProduk() + "' berstatus Nonaktif.";
                    }
                    int idB = b.getIdBahan();
                    referensiBahan.put(idB, b);
                    double totalSekarang = kebutuhanBahanTotal.getOrDefault(idB, 0.0) + entry.getValue();
                    kebutuhanBahanTotal.put(idB, Math.round(totalSekarang * 1000.0) / 1000.0);
                }
            }
        }

        for (Map.Entry<Integer, Double> entry : kebutuhanBahanTotal.entrySet()) {
            BahanBaku b = referensiBahan.get(entry.getKey());
            double butuh = entry.getValue();
            if (b.getStok() + 1e-9 < butuh) {
                return "Stok bahan baku '" + b.getNamaBahan() + "' tidak mencukupi (tersedia "
                        + formatAngka(b.getStok()) + " " + b.getSatuan()
                        + ", dibutuhkan " + formatAngka(butuh) + " " + b.getSatuan() + ").";
            }
        }
        return "";
    }

    /**
     * Menyimpan transaksi penjualan dan mengurangi stok produk serta bahan baku dalam satu transaksi SQL atomik.
     */
    public Struk simpanTransaksi(TransaksiPenjualan t, MetodePembayaran m, Pengguna p) {
        if (m == null || !m.isAktif()) {
            throw new IllegalArgumentException("Metode pembayaran tidak valid atau berstatus Nonaktif.");
        }
        if (p == null) {
            throw new IllegalArgumentException("Pengguna kasir wajib login terlebih dahulu.");
        }
        String pesanValidasi = validasiStok(t);
        if (!pesanValidasi.isEmpty()) {
            throw new IllegalArgumentException(pesanValidasi);
        }

        t.setTanggal(LocalDateTime.now());
        t.setJenis(JenisTransaksi.PEMASUKAN);
        t.setKategori("Penjualan");
        t.setMetode(m);
        t.setIdPengguna(p.getIdPengguna());
        t.setNamaPengguna(p.getNamaLengkap());
        for (DetailTransaksi d : t.getDetail()) {
            Produk segar = produkManager.cariById(d.getProduk().getIdProduk());
            d.setProduk(segar);
            d.setHargaSatuan(segar.getHargaSatuan());
            d.hitungSubtotal();
        }
        t.hitungTotal();

        try (Connection conn = KoneksiDatabase.getConnection()) {
            conn.setAutoCommit(false);
            try {
                transaksiDao.simpanPenjualan(conn, t);
                kurangiStokDanBahan(conn, t, p.getIdPengguna());
                conn.commit();
            } catch (Exception ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal memproses transaksi penjualan: " + e.getMessage(), e);
        }

        return new Struk(t, p.getNamaLengkap());
    }

    public String ubahTransaksi(int idTransaksi, int idProduk, int jumlahBaru) {
        if (jumlahBaru <= 0) {
            return "Jumlah baru produk harus lebih dari 0.";
        }
        int idPenggunaAksi = ambilIdPenggunaAktif();

        try (Connection conn = KoneksiDatabase.getConnection()) {
            conn.setAutoCommit(false);
            try {
                TransaksiPenjualan trx = transaksiDao.cariPenjualanById(conn, idTransaksi);
                if (trx == null) {
                    conn.rollback();
                    return "Transaksi penjualan tidak ditemukan (catatan manual tidak dapat diubah di sini).";
                }
                DetailTransaksi targetDetail = null;
                for (DetailTransaksi d : trx.getDetail()) {
                    if (d.getProduk() != null && d.getProduk().getIdProduk() == idProduk) {
                        targetDetail = d;
                    }
                }
                if (targetDetail == null) {
                    conn.rollback();
                    return "Produk tersebut tidak ada pada transaksi #" + idTransaksi + ".";
                }

                int jumlahLama = targetDetail.getJumlah();
                int selisih = jumlahBaru - jumlahLama;
                if (selisih == 0) {
                    conn.rollback();
                    return "OK: Tidak ada perubahan jumlah item.";
                }

                Produk produk = produkDao.cariById(conn, idProduk);
                if (produk == null) {
                    conn.rollback();
                    return "Data produk tidak ditemukan.";
                }

                Resep resep = resepDao.cariByIdProduk(conn, idProduk);

                if (selisih > 0) {
                    if (!produk.kurangiStok(selisih, JenisPerubahan.PERUBAHAN_TRANSAKSI, idPenggunaAksi)) {
                        conn.rollback();
                        return "Stok produk '" + produk.getNamaProduk() + "' tidak cukup untuk menambah " + selisih + " " + produk.getSatuan() + ".";
                    }
                    produk.setAlasanPerubahan("Perubahan transaksi #" + idTransaksi);
                    produkDao.perbaruiStok(conn, produk);

                    if (resep != null && !resep.getDaftarBahan().isEmpty()) {
                        Map<BahanBaku, Double> tambahanBahan = resep.hitungKebutuhan(selisih);
                        for (Map.Entry<BahanBaku, Double> entry : tambahanBahan.entrySet()) {
                            BahanBaku b = bahanDao.cariById(conn, entry.getKey().getIdBahan());
                            double butuh = entry.getValue();
                            if (b == null || !b.kurangiStok(butuh, JenisPerubahan.PERUBAHAN_TRANSAKSI, idPenggunaAksi)) {
                                conn.rollback();
                                String nm = b != null ? b.getNamaBahan() : "Bahan";
                                return "Stok bahan baku '" + nm + "' tidak cukup untuk penambahan porsi transaksi.";
                            }
                            b.setAlasanPerubahan("Perubahan transaksi #" + idTransaksi);
                            bahanDao.perbaruiStok(conn, b);
                        }
                    }
                } else {
                    int kembali = Math.abs(selisih);
                    produk.tambahStok(kembali, JenisPerubahan.PERUBAHAN_TRANSAKSI, idPenggunaAksi);
                    produk.setAlasanPerubahan("Pengurangan jumlah transaksi #" + idTransaksi);
                    produkDao.perbaruiStok(conn, produk);

                    if (resep != null && !resep.getDaftarBahan().isEmpty()) {
                        Map<BahanBaku, Double> bahanKembali = resep.hitungKebutuhan(kembali);
                        for (Map.Entry<BahanBaku, Double> entry : bahanKembali.entrySet()) {
                            BahanBaku b = bahanDao.cariById(conn, entry.getKey().getIdBahan());
                            if (b != null) {
                                b.tambahStok(entry.getValue(), JenisPerubahan.PERUBAHAN_TRANSAKSI, idPenggunaAksi);
                                b.setAlasanPerubahan("Pengurangan jumlah transaksi #" + idTransaksi);
                                bahanDao.perbaruiStok(conn, b);
                            }
                        }
                    }
                }

                targetDetail.ubahJumlah(jumlahBaru);
                trx.hitungTotal();
                transaksiDao.perbaruiDetailDanTotal(conn, trx, targetDetail);
                conn.commit();
                return "OK: Jumlah '" + produk.getNamaProduk() + "' pada transaksi #" + idTransaksi + " diperbarui menjadi " + jumlahBaru + ".";
            } catch (Exception ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException e) {
            return "Gagal memperbarui transaksi: " + e.getMessage();
        }
    }

    public String hapusTransaksi(int idTransaksi) {
        try (Connection conn = KoneksiDatabase.getConnection()) {
            conn.setAutoCommit(false);
            try {
                TransaksiPenjualan trx = transaksiDao.cariPenjualanById(conn, idTransaksi);
                if (trx == null) {
                    conn.rollback();
                    return "Transaksi penjualan tidak ditemukan (catatan keuangan manual tidak dapat dihapus dari sini).";
                }
                kembalikanStokDanBahan(conn, trx, ambilIdPenggunaAktif());
                boolean terhapus = transaksiDao.hapusPenjualan(conn, idTransaksi);
                if (!terhapus) {
                    conn.rollback();
                    return "Gagal menghapus transaksi penjualan.";
                }
                conn.commit();
                return "OK: Transaksi #" + idTransaksi + " dibatalkan dan seluruh stok produk serta bahan dikembalikan.";
            } catch (Exception ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException e) {
            return "Gagal membatalkan transaksi: " + e.getMessage();
        }
    }

    public List<TransaksiPenjualan> riwayat(Periode periode, Pengguna p) {
        // Baik Owner maupun Employee hanya menerima transaksi sumber Penjualan pada riwayat kasir
        return transaksiDao.ambilRiwayatPenjualan(periode);
    }

    public TransaksiPenjualan cariById(int idTransaksi) {
        return transaksiDao.cariPenjualanById(idTransaksi);
    }

    private void kurangiStokDanBahan(TransaksiPenjualan t) {
        try (Connection conn = KoneksiDatabase.getConnection()) {
            conn.setAutoCommit(false);
            kurangiStokDanBahan(conn, t, t.getIdPengguna());
            conn.commit();
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal mengurangi stok transaksi: " + e.getMessage(), e);
        }
    }

    private void kurangiStokDanBahan(Connection conn, TransaksiPenjualan t, int idPengguna) throws SQLException {
        for (DetailTransaksi d : t.getDetail()) {
            Produk p = produkDao.cariById(conn, d.getProduk().getIdProduk());
            if (p == null || !p.kurangiStok(d.getJumlah(), JenisPerubahan.PENJUALAN, idPengguna)) {
                throw new IllegalStateException("Stok produk '" + d.getProduk().getNamaProduk() + "' gagal dikurangi.");
            }
            p.setAlasanPerubahan("Penjualan transaksi #" + t.getIdTransaksi());
            produkDao.perbaruiStok(conn, p);

            Resep resep = resepDao.cariByIdProduk(conn, p.getIdProduk());
            if (resep != null && !resep.getDaftarBahan().isEmpty()) {
                Map<BahanBaku, Double> kebutuhan = resep.hitungKebutuhan(d.getJumlah());
                for (Map.Entry<BahanBaku, Double> entry : kebutuhan.entrySet()) {
                    BahanBaku b = bahanDao.cariById(conn, entry.getKey().getIdBahan());
                    if (b == null || !b.kurangiStok(entry.getValue(), JenisPerubahan.PEMAKAIAN, idPengguna)) {
                        throw new IllegalStateException("Stok bahan '" + entry.getKey().getNamaBahan() + "' gagal dikurangi.");
                    }
                    b.setAlasanPerubahan("Pemakaian resep transaksi #" + t.getIdTransaksi());
                    bahanDao.perbaruiStok(conn, b);
                }
            }
        }
    }

    private void kembalikanStokDanBahan(TransaksiPenjualan t) {
        try (Connection conn = KoneksiDatabase.getConnection()) {
            conn.setAutoCommit(false);
            kembalikanStokDanBahan(conn, t, ambilIdPenggunaAktif());
            conn.commit();
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal mengembalikan stok transaksi: " + e.getMessage(), e);
        }
    }

    private void kembalikanStokDanBahan(Connection conn, TransaksiPenjualan t, int idPengguna) throws SQLException {
        for (DetailTransaksi d : t.getDetail()) {
            Produk p = produkDao.cariById(conn, d.getProduk().getIdProduk());
            if (p != null) {
                p.tambahStok(d.getJumlah(), JenisPerubahan.PEMBATALAN, idPengguna);
                p.setAlasanPerubahan("Pembatalan transaksi #" + t.getIdTransaksi());
                produkDao.perbaruiStok(conn, p);

                Resep resep = resepDao.cariByIdProduk(conn, p.getIdProduk());
                if (resep != null && !resep.getDaftarBahan().isEmpty()) {
                    Map<BahanBaku, Double> kebutuhan = resep.hitungKebutuhan(d.getJumlah());
                    for (Map.Entry<BahanBaku, Double> entry : kebutuhan.entrySet()) {
                        BahanBaku b = bahanDao.cariById(conn, entry.getKey().getIdBahan());
                        if (b != null) {
                            b.tambahStok(entry.getValue(), JenisPerubahan.PEMBATALAN, idPengguna);
                            b.setAlasanPerubahan("Pembatalan transaksi #" + t.getIdTransaksi());
                            bahanDao.perbaruiStok(conn, b);
                        }
                    }
                }
            }
        }
    }

    private int ambilIdPenggunaAktif() {
        Pengguna aktif = SesiLogin.getInstance().getPenggunaAktif();
        return aktif != null && aktif.getIdPengguna() > 0 ? aktif.getIdPengguna() : 1;
    }

    private String formatAngka(double angka) {
        if (Math.abs(angka - Math.round(angka)) < 1e-6) {
            return String.valueOf((long) Math.round(angka));
        }
        return String.format("%.3f", angka).replaceAll("0+$", "").replaceAll("\\.$", "");
    }
}
