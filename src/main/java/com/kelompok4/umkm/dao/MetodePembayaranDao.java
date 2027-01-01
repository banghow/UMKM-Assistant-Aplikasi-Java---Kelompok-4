package com.kelompok4.umkm.dao;

import com.kelompok4.umkm.config.KoneksiDatabase;
import com.kelompok4.umkm.enums.JenisMetode;
import com.kelompok4.umkm.enums.Status;
import com.kelompok4.umkm.transaksi.MetodePembayaran;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object untuk tabel metode_pembayaran (D3).
 */
public class MetodePembayaranDao {

    public MetodePembayaran cariById(int idMetode) {
        String sql = "SELECT * FROM metode_pembayaran WHERE id_metode_pembayaran = ?";
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idMetode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal mencari metode pembayaran: " + e.getMessage(), e);
        }
        return null;
    }

    public List<MetodePembayaran> ambilSemuaAktif() {
        String sql = "SELECT * FROM metode_pembayaran WHERE status = 'Aktif' ORDER BY id_metode_pembayaran ASC";
        List<MetodePembayaran> daftar = new ArrayList<>();
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal mengambil metode pembayaran aktif: " + e.getMessage(), e);
        }
        return daftar;
    }

    public List<MetodePembayaran> ambilSemua() {
        String sql = "SELECT * FROM metode_pembayaran ORDER BY id_metode_pembayaran ASC";
        List<MetodePembayaran> daftar = new ArrayList<>();
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal mengambil semua metode pembayaran: " + e.getMessage(), e);
        }
        return daftar;
    }

    private MetodePembayaran mapRow(ResultSet rs) throws SQLException {
        return new MetodePembayaran(
                rs.getInt("id_metode_pembayaran"),
                rs.getString("nama_metode"),
                JenisMetode.fromLabel(rs.getString("jenis")),
                rs.getString("keterangan"),
                Status.fromLabel(rs.getString("status"))
        );
    }
}
