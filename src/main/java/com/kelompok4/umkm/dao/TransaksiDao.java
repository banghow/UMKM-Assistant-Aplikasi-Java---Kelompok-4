package com.kelompok4.umkm.dao;

import com.kelompok4.umkm.akun.Periode;
import com.kelompok4.umkm.analisis.Insight;
import com.kelompok4.umkm.analisis.ProdukTerlaris;
import com.kelompok4.umkm.config.KoneksiDatabase;
import com.kelompok4.umkm.enums.JenisInsight;
import com.kelompok4.umkm.enums.JenisMetode;
import com.kelompok4.umkm.enums.JenisTransaksi;
import com.kelompok4.umkm.enums.Status;
import com.kelompok4.umkm.produk.Produk;
import com.kelompok4.umkm.transaksi.DetailTransaksi;
import com.kelompok4.umkm.transaksi.MetodePembayaran;
import com.kelompok4.umkm.transaksi.Transaksi;
import com.kelompok4.umkm.transaksi.TransaksiPenjualan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Data Access Object untuk transaksi penjualan dan detail transaksi (D3).
 */
public class TransaksiDao {

    public int simpanPenjualan(Connection conn, TransaksiPenjualan t) throws SQLException {
        String sqlTrx = "INSERT INTO transaksi (tanggal, jenis, kategori, sumber, total, keterangan, id_metode_pembayaran, id_pengguna) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sqlTrx, Statement.RETURN_GENERATED_KEYS)) {
            ps.setTimestamp(1, Timestamp.valueOf(t.getTanggal()));
            ps.setString(2, t.getJenis().getLabel());
            ps.setString(3, t.getKategori());
            ps.setString(4, t.getSumber().getLabel());
            ps.setDouble(5, t.getTotal());
            ps.setString(6, t.getKeterangan());
            ps.setInt(7, t.getMetode().getIdMetode());
            ps.setInt(8, t.getIdPengguna());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    t.setIdTransaksi(keys.getInt(1));
                }
            }
        }

        String sqlDetail = "INSERT INTO detail_transaksi (id_transaksi, id_produk, jumlah, harga_satuan, subtotal) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement psDet = conn.prepareStatement(sqlDetail, Statement.RETURN_GENERATED_KEYS)) {
            for (DetailTransaksi d : t.getDetail()) {
                psDet.setInt(1, t.getIdTransaksi());
                psDet.setInt(2, d.getProduk().getIdProduk());
                psDet.setInt(3, d.getJumlah());
                psDet.setDouble(4, d.getHargaSatuan());
                psDet.setDouble(5, d.getSubtotal());
                psDet.executeUpdate();
                try (ResultSet keys = psDet.getGeneratedKeys()) {
                    if (keys.next()) {
                        d.setIdDetail(keys.getInt(1));
                    }
                }
            }
        }
        return t.getIdTransaksi();
    }

    public TransaksiPenjualan cariPenjualanById(int idTransaksi) {
        try (Connection conn = KoneksiDatabase.getConnection()) {
            return cariPenjualanById(conn, idTransaksi);
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal mencari transaksi penjualan: " + e.getMessage(), e);
        }
    }

    public TransaksiPenjualan cariPenjualanById(Connection conn, int idTransaksi) throws SQLException {
        String sql = "SELECT t.*, m.nama_metode, m.jenis AS jenis_metode, m.keterangan AS ket_metode, m.status AS status_metode, "
                + "u.nama_lengkap "
                + "FROM transaksi t "
                + "JOIN metode_pembayaran m ON m.id_metode_pembayaran = t.id_metode_pembayaran "
                + "JOIN pengguna u ON u.id_pengguna = t.id_pengguna "
                + "WHERE t.id_transaksi = ? AND t.sumber = 'Penjualan'";
        TransaksiPenjualan trx = null;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTransaksi);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    trx = mapPenjualanHeader(rs);
                }
            }
        }
        if (trx != null) {
            muatDetailUntukDaftar(conn, List.of(trx));
        }
        return trx;
    }

    public List<TransaksiPenjualan> ambilRiwayatPenjualan(Periode periode) {
        StringBuilder sql = new StringBuilder(
                "SELECT t.*, m.nama_metode, m.jenis AS jenis_metode, m.keterangan AS ket_metode, m.status AS status_metode, "
                        + "u.nama_lengkap "
                        + "FROM transaksi t "
                        + "JOIN metode_pembayaran m ON m.id_metode_pembayaran = t.id_metode_pembayaran "
                        + "JOIN pengguna u ON u.id_pengguna = t.id_pengguna "
                        + "WHERE t.sumber = 'Penjualan' "
        );
        boolean pakaiPeriode = periode != null && periode.isValid();
        if (pakaiPeriode) {
            sql.append("AND t.tanggal >= ? AND t.tanggal <= ? ");
        }
        sql.append("ORDER BY t.tanggal DESC, t.id_transaksi DESC");

        List<TransaksiPenjualan> hasil = new ArrayList<>();
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (pakaiPeriode) {
                ps.setTimestamp(1, Timestamp.valueOf(periode.getTanggalAwal().atStartOfDay()));
                ps.setTimestamp(2, Timestamp.valueOf(periode.getTanggalAkhir().atTime(LocalTime.MAX)));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(mapPenjualanHeader(rs));
                }
            }
            if (!hasil.isEmpty()) {
                muatDetailUntukDaftar(conn, hasil);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal memuat riwayat transaksi penjualan: " + e.getMessage(), e);
        }
        return hasil;
    }

    public List<DetailTransaksi> ambilDetailPenjualan(Periode periode) {
        List<TransaksiPenjualan> daftarTrx = ambilRiwayatPenjualan(periode);
        List<DetailTransaksi> semuaDetail = new ArrayList<>();
        for (TransaksiPenjualan t : daftarTrx) {
            semuaDetail.addAll(t.getDetail());
        }
        return semuaDetail;
    }

    public boolean perbaruiDetailDanTotal(Connection conn, TransaksiPenjualan trx, DetailTransaksi detail) throws SQLException {
        String sqlDet = "UPDATE detail_transaksi SET jumlah = ?, subtotal = ? WHERE id_detail = ?";
        try (PreparedStatement ps = conn.prepareStatement(sqlDet)) {
            ps.setInt(1, detail.getJumlah());
            ps.setDouble(2, detail.getSubtotal());
            ps.setInt(3, detail.getIdDetail());
            ps.executeUpdate();
        }

        String sqlTrx = "UPDATE transaksi SET total = ? WHERE id_transaksi = ?";
        try (PreparedStatement ps = conn.prepareStatement(sqlTrx)) {
            ps.setDouble(1, trx.getTotal());
            ps.setInt(2, trx.getIdTransaksi());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean hapusPenjualan(Connection conn, int idTransaksi) throws SQLException {
        String sql = "DELETE FROM transaksi WHERE id_transaksi = ? AND sumber = 'Penjualan'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTransaksi);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean simpanInsightPadaTransaksi(int idTransaksi, Insight insight) {
        String sql = "UPDATE transaksi SET jenis_insight = ?, pesan_insight = ?, rekomendasi = ? WHERE id_transaksi = ?";
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (insight != null && insight.getJenisInsight() != null && insight.isPeringatan()) {
                ps.setString(1, insight.getJenisInsight().getLabel());
            } else {
                ps.setNull(1, java.sql.Types.VARCHAR);
            }
            if (insight != null && insight.getPesanInsight() != null) {
                ps.setString(2, insight.getPesanInsight());
            } else {
                ps.setNull(2, java.sql.Types.VARCHAR);
            }
            if (insight != null && insight.getRekomendasi() != null && insight.isPeringatan()) {
                String rek = insight.getRekomendasi();
                if (rek.length() > 255) {
                    rek = rek.substring(0, 252) + "...";
                }
                ps.setString(3, rek);
            } else {
                ps.setNull(3, java.sql.Types.VARCHAR);
            }
            ps.setInt(4, idTransaksi);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menyimpan insight ke transaksi: " + e.getMessage(), e);
        }
    }

    public Transaksi cariTransaksiTerbaru() {
        List<TransaksiPenjualan> list = ambilRiwayatPenjualan(null);
        if (!list.isEmpty()) {
            return list.get(0);
        }
        return null;
    }

    public int hitungTransaksiHariIni(LocalDate hariIni) {
        String sql = "SELECT COUNT(*) FROM transaksi WHERE sumber = 'Penjualan' AND DATE(tanggal) = ?";
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(hariIni));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menghitung transaksi hari ini: " + e.getMessage(), e);
        }
        return 0;
    }

    public double hitungOmzetPenjualan(Periode periode) {
        StringBuilder sql = new StringBuilder(
                "SELECT COALESCE(SUM(total), 0) FROM transaksi WHERE sumber = 'Penjualan'"
        );
        boolean pakaiPeriode = periode != null && periode.isValid();
        if (pakaiPeriode) {
            sql.append(" AND tanggal >= ? AND tanggal <= ?");
        }
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (pakaiPeriode) {
                ps.setTimestamp(1, Timestamp.valueOf(periode.getTanggalAwal().atStartOfDay()));
                ps.setTimestamp(2, Timestamp.valueOf(periode.getTanggalAkhir().atTime(LocalTime.MAX)));
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menghitung omzet penjualan: " + e.getMessage(), e);
        }
        return 0;
    }

    public List<ProdukTerlaris> ambilProdukTerlaris(Periode periode, int batas) {
        StringBuilder sql = new StringBuilder(
                "SELECT p.nama_produk, COALESCE(SUM(d.jumlah), 0) AS total_terjual "
                        + "FROM detail_transaksi d "
                        + "JOIN transaksi t ON t.id_transaksi = d.id_transaksi "
                        + "JOIN produk p ON p.id_produk = d.id_produk "
                        + "WHERE t.sumber = 'Penjualan' "
        );
        boolean pakaiPeriode = periode != null && periode.isValid();
        if (pakaiPeriode) {
            sql.append("AND t.tanggal >= ? AND t.tanggal <= ? ");
        }
        sql.append("GROUP BY p.id_produk, p.nama_produk ORDER BY total_terjual DESC, p.nama_produk ASC LIMIT ?");

        List<ProdukTerlaris> daftar = new ArrayList<>();
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (pakaiPeriode) {
                ps.setTimestamp(idx++, Timestamp.valueOf(periode.getTanggalAwal().atStartOfDay()));
                ps.setTimestamp(idx++, Timestamp.valueOf(periode.getTanggalAkhir().atTime(LocalTime.MAX)));
            }
            ps.setInt(idx, Math.max(1, batas));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(new ProdukTerlaris(
                            rs.getString("nama_produk"),
                            rs.getInt("total_terjual")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal mengambil produk terlaris: " + e.getMessage(), e);
        }
        return daftar;
    }

    public List<Insight> ambilInsightTersimpan(Periode periode) {
        StringBuilder sql = new StringBuilder(
                "SELECT jenis_insight, pesan_insight, rekomendasi FROM transaksi "
                        + "WHERE pesan_insight IS NOT NULL AND pesan_insight <> '' "
        );
        boolean pakaiPeriode = periode != null && periode.isValid();
        if (pakaiPeriode) {
            sql.append("AND tanggal >= ? AND tanggal <= ? ");
        }
        sql.append("ORDER BY tanggal DESC, id_transaksi DESC LIMIT 10");

        List<Insight> daftar = new ArrayList<>();
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (pakaiPeriode) {
                ps.setTimestamp(1, Timestamp.valueOf(periode.getTanggalAwal().atStartOfDay()));
                ps.setTimestamp(2, Timestamp.valueOf(periode.getTanggalAkhir().atTime(LocalTime.MAX)));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    JenisInsight jenis = JenisInsight.fromLabel(rs.getString("jenis_insight"));
                    daftar.add(new Insight(
                            jenis,
                            rs.getString("pesan_insight"),
                            rs.getString("rekomendasi")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal mengambil insight tersimpan: " + e.getMessage(), e);
        }
        return daftar;
    }

    private void muatDetailUntukDaftar(Connection conn, List<TransaksiPenjualan> daftar) throws SQLException {
        Map<Integer, TransaksiPenjualan> map = new LinkedHashMap<>();
        StringBuilder placeholders = new StringBuilder();
        for (int i = 0; i < daftar.size(); i++) {
            TransaksiPenjualan t = daftar.get(i);
            map.put(t.getIdTransaksi(), t);
            if (i > 0) {
                placeholders.append(",");
            }
            placeholders.append("?");
        }

        String sql = "SELECT d.id_detail, d.id_transaksi, d.id_produk, d.jumlah, d.harga_satuan, d.subtotal, "
                + "p.nama_produk, p.satuan, p.stok, p.status AS status_produk "
                + "FROM detail_transaksi d "
                + "JOIN produk p ON p.id_produk = d.id_produk "
                + "WHERE d.id_transaksi IN (" + placeholders + ") "
                + "ORDER BY d.id_detail ASC";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < daftar.size(); i++) {
                ps.setInt(i + 1, daftar.get(i).getIdTransaksi());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int idTrx = rs.getInt("id_transaksi");
                    TransaksiPenjualan trx = map.get(idTrx);
                    if (trx != null) {
                        Produk p = new Produk();
                        p.setIdProduk(rs.getInt("id_produk"));
                        p.setNamaProduk(rs.getString("nama_produk"));
                        p.setSatuan(rs.getString("satuan"));
                        p.setStok(rs.getInt("stok"));
                        p.setStatus(Status.fromLabel(rs.getString("status_produk")));
                        p.setHargaSatuan(rs.getDouble("harga_satuan"));

                        DetailTransaksi det = new DetailTransaksi();
                        det.setIdDetail(rs.getInt("id_detail"));
                        det.setProduk(p);
                        det.setJumlah(rs.getInt("jumlah"));
                        det.setHargaSatuan(rs.getDouble("harga_satuan"));
                        det.setSubtotal(rs.getDouble("subtotal"));
                        trx.getDetail().add(det);
                    }
                }
            }
        }
    }

    private TransaksiPenjualan mapPenjualanHeader(ResultSet rs) throws SQLException {
        TransaksiPenjualan t = new TransaksiPenjualan();
        t.setIdTransaksi(rs.getInt("id_transaksi"));
        Timestamp ts = rs.getTimestamp("tanggal");
        t.setTanggal(ts != null ? ts.toLocalDateTime() : LocalDateTime.now());
        t.setJenis(JenisTransaksi.fromLabel(rs.getString("jenis")));
        t.setKategori(rs.getString("kategori"));
        t.setTotal(rs.getDouble("total"));
        t.setKeterangan(rs.getString("keterangan"));
        t.setIdPengguna(rs.getInt("id_pengguna"));
        t.setNamaPengguna(rs.getString("nama_lengkap"));

        MetodePembayaran m = new MetodePembayaran(
                rs.getInt("id_metode_pembayaran"),
                rs.getString("nama_metode"),
                JenisMetode.fromLabel(rs.getString("jenis_metode")),
                rs.getString("ket_metode"),
                Status.fromLabel(rs.getString("status_metode"))
        );
        t.setMetode(m);

        String pesanInsight = rs.getString("pesan_insight");
        if (pesanInsight != null && !pesanInsight.trim().isEmpty()) {
            JenisInsight jInsight = JenisInsight.fromLabel(rs.getString("jenis_insight"));
            t.setInsight(new Insight(jInsight, pesanInsight, rs.getString("rekomendasi")));
        }
        return t;
    }
}
