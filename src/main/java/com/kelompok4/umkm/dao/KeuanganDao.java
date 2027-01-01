package com.kelompok4.umkm.dao;

import com.kelompok4.umkm.akun.Periode;
import com.kelompok4.umkm.analisis.Insight;
import com.kelompok4.umkm.config.KoneksiDatabase;
import com.kelompok4.umkm.enums.JenisInsight;
import com.kelompok4.umkm.enums.JenisMetode;
import com.kelompok4.umkm.enums.JenisTransaksi;
import com.kelompok4.umkm.enums.Status;
import com.kelompok4.umkm.enums.SumberTransaksi;
import com.kelompok4.umkm.keuangan.CatatanKeuangan;
import com.kelompok4.umkm.transaksi.MetodePembayaran;
import com.kelompok4.umkm.transaksi.Transaksi;
import com.kelompok4.umkm.transaksi.TransaksiPenjualan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object untuk catatan keuangan dan pembacaan polimorfik tabel transaksi (D3).
 */
public class KeuanganDao {

    public Transaksi cariById(int idTransaksi) {
        String sql = "SELECT t.*, m.nama_metode, m.jenis AS jenis_metode, m.keterangan AS ket_metode, m.status AS status_metode, "
                + "u.nama_lengkap "
                + "FROM transaksi t "
                + "JOIN metode_pembayaran m ON m.id_metode_pembayaran = t.id_metode_pembayaran "
                + "JOIN pengguna u ON u.id_pengguna = t.id_pengguna "
                + "WHERE t.id_transaksi = ?";
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTransaksi);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapTransaksi(rs);
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal mencari transaksi keuangan by ID: " + e.getMessage(), e);
        }
        return null;
    }

    public List<Transaksi> ambilSemua(Periode periode, JenisTransaksi filterJenis) {
        StringBuilder sql = new StringBuilder(
                "SELECT t.*, m.nama_metode, m.jenis AS jenis_metode, m.keterangan AS ket_metode, m.status AS status_metode, "
                        + "u.nama_lengkap "
                        + "FROM transaksi t "
                        + "JOIN metode_pembayaran m ON m.id_metode_pembayaran = t.id_metode_pembayaran "
                        + "JOIN pengguna u ON u.id_pengguna = t.id_pengguna "
                        + "WHERE 1=1 "
        );
        boolean pakaiPeriode = periode != null && periode.isValid();
        if (pakaiPeriode) {
            sql.append("AND t.tanggal >= ? AND t.tanggal <= ? ");
        }
        if (filterJenis != null) {
            sql.append("AND t.jenis = ? ");
        }
        sql.append("ORDER BY t.tanggal DESC, t.id_transaksi DESC");

        List<Transaksi> hasil = new ArrayList<>();
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (pakaiPeriode) {
                ps.setTimestamp(idx++, Timestamp.valueOf(periode.getTanggalAwal().atStartOfDay()));
                ps.setTimestamp(idx++, Timestamp.valueOf(periode.getTanggalAkhir().atTime(LocalTime.MAX)));
            }
            if (filterJenis != null) {
                ps.setString(idx, filterJenis.getLabel());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(mapTransaksi(rs));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal mengambil riwayat keuangan: " + e.getMessage(), e);
        }
        return hasil;
    }

    public boolean simpanCatatanManual(CatatanKeuangan catatan) {
        String sql = "INSERT INTO transaksi (tanggal, jenis, kategori, sumber, total, keterangan, id_metode_pembayaran, id_pengguna) "
                + "VALUES (?, ?, ?, 'Manual', ?, ?, ?, ?)";
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setTimestamp(1, Timestamp.valueOf(catatan.getTanggal()));
            ps.setString(2, catatan.getJenis().getLabel());
            ps.setString(3, catatan.getKategori());
            ps.setDouble(4, catatan.getTotal());
            ps.setString(5, catatan.getKeterangan());
            ps.setInt(6, catatan.getMetode().getIdMetode());
            ps.setInt(7, catatan.getIdPengguna());
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        catatan.setIdTransaksi(keys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menyimpan catatan keuangan manual: " + e.getMessage(), e);
        }
        return false;
    }

    public boolean perbaruiCatatanManual(CatatanKeuangan catatan) {
        String sql = "UPDATE transaksi SET tanggal = ?, kategori = ?, total = ?, keterangan = ?, id_metode_pembayaran = ? "
                + "WHERE id_transaksi = ? AND sumber = 'Manual'";
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(catatan.getTanggal()));
            ps.setString(2, catatan.getKategori());
            ps.setDouble(3, catatan.getTotal());
            ps.setString(4, catatan.getKeterangan());
            ps.setInt(5, catatan.getMetode().getIdMetode());
            ps.setInt(6, catatan.getIdTransaksi());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal memperbarui catatan keuangan manual: " + e.getMessage(), e);
        }
    }

    public boolean hapusCatatanManual(int idTransaksi) {
        String sql = "DELETE FROM transaksi WHERE id_transaksi = ? AND sumber = 'Manual'";
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTransaksi);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menghapus catatan keuangan manual: " + e.getMessage(), e);
        }
    }

    private Transaksi mapTransaksi(ResultSet rs) throws SQLException {
        SumberTransaksi sumber = SumberTransaksi.fromLabel(rs.getString("sumber"));
        Transaksi t = (sumber == SumberTransaksi.PENJUALAN)
                ? new TransaksiPenjualan()
                : new CatatanKeuangan();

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
