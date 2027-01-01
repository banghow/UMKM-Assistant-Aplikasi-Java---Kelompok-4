package com.kelompok4.umkm.dao;

import com.kelompok4.umkm.bahan.BahanBaku;
import com.kelompok4.umkm.config.KoneksiDatabase;
import com.kelompok4.umkm.enums.JenisPerubahan;
import com.kelompok4.umkm.enums.Status;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object untuk tabel bahan_baku (D2).
 */
public class BahanDao {

    public BahanBaku cariById(int idBahan) {
        String sql = "SELECT * FROM bahan_baku WHERE id_bahan = ?";
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idBahan);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal mencari bahan baku by ID: " + e.getMessage(), e);
        }
        return null;
    }

    public BahanBaku cariById(Connection conn, int idBahan) throws SQLException {
        String sql = "SELECT * FROM bahan_baku WHERE id_bahan = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idBahan);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public BahanBaku cariByNama(String namaBahan) {
        if (namaBahan == null) {
            return null;
        }
        String sql = "SELECT * FROM bahan_baku WHERE LOWER(nama_bahan) = LOWER(?)";
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, namaBahan.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal mencari bahan baku by nama: " + e.getMessage(), e);
        }
        return null;
    }

    public List<BahanBaku> ambilSemua() {
        String sql = "SELECT * FROM bahan_baku ORDER BY id_bahan ASC";
        List<BahanBaku> daftar = new ArrayList<>();
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal mengambil daftar bahan baku: " + e.getMessage(), e);
        }
        return daftar;
    }

    public boolean simpan(BahanBaku b) {
        String sql = "INSERT INTO bahan_baku (nama_bahan, satuan, stok, stok_awal, stok_masuk, stok_keluar, batas_minimum, "
                + "status, jenis_perubahan, jumlah_perubahan, alasan_perubahan, waktu_perubahan, diubah_oleh) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, b.getNamaBahan());
            ps.setString(2, b.getSatuan());
            ps.setDouble(3, b.getStok());
            ps.setDouble(4, b.getStokAwal());
            ps.setDouble(5, b.getStokMasuk());
            ps.setDouble(6, b.getStokKeluar());
            ps.setDouble(7, b.getBatasMinimum());
            ps.setString(8, b.getStatus().getLabel());
            ps.setString(9, b.getJenisPerubahan().getLabel());
            ps.setDouble(10, b.getJumlahPerubahan());
            ps.setString(11, b.getAlasanPerubahan());
            ps.setTimestamp(12, Timestamp.valueOf(b.getWaktuPerubahan()));
            ps.setInt(13, b.getDiubahOleh());
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        b.setIdBahan(keys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menyimpan bahan baku: " + e.getMessage(), e);
        }
        return false;
    }

    public boolean perbaruiInfo(BahanBaku b) {
        String sql = "UPDATE bahan_baku SET nama_bahan = ?, satuan = ?, status = ?, batas_minimum = ? WHERE id_bahan = ?";
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, b.getNamaBahan());
            ps.setString(2, b.getSatuan());
            ps.setString(3, b.getStatus().getLabel());
            ps.setDouble(4, b.getBatasMinimum());
            ps.setInt(5, b.getIdBahan());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal memperbarui info bahan baku: " + e.getMessage(), e);
        }
    }

    public boolean perbaruiStok(BahanBaku b) {
        try (Connection conn = KoneksiDatabase.getConnection()) {
            return perbaruiStok(conn, b);
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal memperbarui stok bahan baku: " + e.getMessage(), e);
        }
    }

    public boolean perbaruiStok(Connection conn, BahanBaku b) throws SQLException {
        String sql = "UPDATE bahan_baku SET stok = ?, stok_masuk = ?, stok_keluar = ?, jenis_perubahan = ?, "
                + "jumlah_perubahan = ?, alasan_perubahan = ?, waktu_perubahan = ?, diubah_oleh = ? "
                + "WHERE id_bahan = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, b.getStok());
            ps.setDouble(2, b.getStokMasuk());
            ps.setDouble(3, b.getStokKeluar());
            ps.setString(4, b.getJenisPerubahan().getLabel());
            ps.setDouble(5, b.getJumlahPerubahan());
            ps.setString(6, b.getAlasanPerubahan());
            ps.setTimestamp(7, Timestamp.valueOf(b.getWaktuPerubahan()));
            ps.setInt(8, b.getDiubahOleh());
            ps.setInt(9, b.getIdBahan());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean hapus(int idBahan) {
        String sql = "DELETE FROM bahan_baku WHERE id_bahan = ? AND stok_keluar = 0";
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idBahan);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public BahanBaku mapRow(ResultSet rs) throws SQLException {
        BahanBaku b = new BahanBaku();
        b.setIdBahan(rs.getInt("id_bahan"));
        b.setNamaBahan(rs.getString("nama_bahan"));
        b.setSatuan(rs.getString("satuan"));
        b.setStok(rs.getDouble("stok"));
        b.setStokAwal(rs.getDouble("stok_awal"));
        b.setStokMasuk(rs.getDouble("stok_masuk"));
        b.setStokKeluar(rs.getDouble("stok_keluar"));
        b.setBatasMinimum(rs.getDouble("batas_minimum"));
        b.setStatus(Status.fromLabel(rs.getString("status")));
        b.setJenisPerubahan(JenisPerubahan.fromLabel(rs.getString("jenis_perubahan")));
        b.setJumlahPerubahan(rs.getDouble("jumlah_perubahan"));
        b.setAlasanPerubahan(rs.getString("alasan_perubahan"));
        Timestamp ts = rs.getTimestamp("waktu_perubahan");
        if (ts != null) {
            b.setWaktuPerubahan(ts.toLocalDateTime());
        }
        b.setDiubahOleh(rs.getInt("diubah_oleh"));
        return b;
    }
}
