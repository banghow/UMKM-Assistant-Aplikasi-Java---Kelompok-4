package com.kelompok4.umkm.dao;

import com.kelompok4.umkm.akun.AuthService;
import com.kelompok4.umkm.akun.Pengguna;
import com.kelompok4.umkm.config.KoneksiDatabase;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Data Access Object untuk tabel pengguna (D1).
 */
public class PenggunaDao {

    public Pengguna cariById(int idPengguna) {
        String sql = "SELECT id_pengguna, nama_pengguna, kata_sandi, salt, nama_lengkap, role, status, terakhir_login "
                + "FROM pengguna WHERE id_pengguna = ?";
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPengguna);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal mencari pengguna by ID: " + e.getMessage(), e);
        }
        return null;
    }

    public Pengguna cariByNamaPengguna(String namaPengguna) {
        if (namaPengguna == null) {
            return null;
        }
        String sql = "SELECT id_pengguna, nama_pengguna, kata_sandi, salt, nama_lengkap, role, status, terakhir_login "
                + "FROM pengguna WHERE LOWER(nama_pengguna) = LOWER(?)";
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, namaPengguna.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal mencari pengguna by username: " + e.getMessage(), e);
        }
        return null;
    }

    public List<Pengguna> ambilSemua() {
        String sql = "SELECT id_pengguna, nama_pengguna, kata_sandi, salt, nama_lengkap, role, status, terakhir_login "
                + "FROM pengguna ORDER BY id_pengguna ASC";
        List<Pengguna> daftar = new ArrayList<>();
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal mengambil daftar pengguna: " + e.getMessage(), e);
        }
        return daftar;
    }

    public boolean simpan(Pengguna p) {
        String sql = "INSERT INTO pengguna (nama_pengguna, kata_sandi, salt, nama_lengkap, role, status, terakhir_login, dibuat_pada, diubah_pada) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNamaPengguna());
            ps.setString(2, p.getKataSandi());
            ps.setString(3, p.getSalt());
            ps.setString(4, p.getNamaLengkap());
            ps.setString(5, p.getRole().getLabel());
            ps.setString(6, p.getStatus().getLabel());
            if (p.getTerakhirLogin() != null) {
                ps.setTimestamp(7, Timestamp.valueOf(p.getTerakhirLogin()));
            } else {
                ps.setNull(7, java.sql.Types.TIMESTAMP);
            }
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        p.setIdPengguna(keys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menyimpan pengguna: " + e.getMessage(), e);
        }
        return false;
    }

    public boolean perbarui(Pengguna p) {
        String sql = "UPDATE pengguna SET nama_lengkap = ?, role = ?, status = ?, kata_sandi = ?, salt = ?, diubah_pada = NOW() "
                + "WHERE id_pengguna = ?";
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNamaLengkap());
            ps.setString(2, p.getRole().getLabel());
            ps.setString(3, p.getStatus().getLabel());
            ps.setString(4, p.getKataSandi());
            ps.setString(5, p.getSalt());
            ps.setInt(6, p.getIdPengguna());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal memperbarui pengguna: " + e.getMessage(), e);
        }
    }

    public void perbaruiTerakhirLogin(int idPengguna, LocalDateTime waktu) {
        String sql = "UPDATE pengguna SET terakhir_login = ?, diubah_pada = NOW() WHERE id_pengguna = ?";
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(waktu));
            ps.setInt(2, idPengguna);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal memperbarui waktu login: " + e.getMessage(), e);
        }
    }

    public boolean hapus(int idPengguna) {
        String sql = "DELETE FROM pengguna WHERE id_pengguna = ? AND terakhir_login IS NULL";
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPengguna);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    private Pengguna mapRow(ResultSet rs) throws SQLException {
        Map<String, Object> data = new HashMap<>();
        data.put("id_pengguna", rs.getInt("id_pengguna"));
        data.put("nama_pengguna", rs.getString("nama_pengguna"));
        data.put("kata_sandi", rs.getString("kata_sandi"));
        data.put("salt", rs.getString("salt"));
        data.put("nama_lengkap", rs.getString("nama_lengkap"));
        data.put("role", rs.getString("role"));
        data.put("status", rs.getString("status"));
        Timestamp ts = rs.getTimestamp("terakhir_login");
        data.put("terakhir_login", ts != null ? ts.toLocalDateTime() : null);
        return AuthService.buatPengguna(data);
    }
}
