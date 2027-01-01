package com.kelompok4.umkm.dao;

import com.kelompok4.umkm.config.KoneksiDatabase;
import com.kelompok4.umkm.enums.JenisPerubahan;
import com.kelompok4.umkm.enums.Status;
import com.kelompok4.umkm.produk.Produk;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object untuk tabel produk (D2).
 */
public class ProdukDao {

    public Produk cariById(int idProduk) {
        String sql = "SELECT * FROM produk WHERE id_produk = ?";
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idProduk);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal mencari produk by ID: " + e.getMessage(), e);
        }
        return null;
    }

    public Produk cariById(Connection conn, int idProduk) throws SQLException {
        String sql = "SELECT * FROM produk WHERE id_produk = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idProduk);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public Produk cariByNama(String namaProduk) {
        if (namaProduk == null) {
            return null;
        }
        String sql = "SELECT * FROM produk WHERE LOWER(nama_produk) = LOWER(?)";
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, namaProduk.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal mencari produk by nama: " + e.getMessage(), e);
        }
        return null;
    }

    public List<Produk> ambilSemua() {
        String sql = "SELECT * FROM produk ORDER BY id_produk ASC";
        List<Produk> daftar = new ArrayList<>();
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal mengambil daftar produk: " + e.getMessage(), e);
        }
        return daftar;
    }

    public boolean simpan(Produk p) {
        String sql = "INSERT INTO produk (nama_produk, harga_satuan, satuan, stok, batas_minimum, status, "
                + "stok_awal, stok_masuk, stok_keluar, jenis_perubahan, jumlah_perubahan, alasan_perubahan, waktu_perubahan, diubah_oleh) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNamaProduk());
            ps.setDouble(2, p.getHargaSatuan());
            ps.setString(3, p.getSatuan());
            ps.setInt(4, (int) Math.round(p.getStok()));
            ps.setInt(5, (int) Math.round(p.getBatasMinimum()));
            ps.setString(6, p.getStatus().getLabel());
            ps.setInt(7, (int) Math.round(p.getStokAwal()));
            ps.setInt(8, (int) Math.round(p.getStokMasuk()));
            ps.setInt(9, (int) Math.round(p.getStokKeluar()));
            ps.setString(10, p.getJenisPerubahan().getLabel());
            ps.setInt(11, (int) Math.round(p.getJumlahPerubahan()));
            ps.setString(12, p.getAlasanPerubahan());
            ps.setTimestamp(13, Timestamp.valueOf(p.getWaktuPerubahan()));
            ps.setInt(14, p.getDiubahOleh());
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        p.setIdProduk(keys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menyimpan produk: " + e.getMessage(), e);
        }
        return false;
    }

    public boolean perbaruiInfo(Produk p) {
        String sql = "UPDATE produk SET nama_produk = ?, harga_satuan = ?, satuan = ?, status = ?, batas_minimum = ? "
                + "WHERE id_produk = ?";
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNamaProduk());
            ps.setDouble(2, p.getHargaSatuan());
            ps.setString(3, p.getSatuan());
            ps.setString(4, p.getStatus().getLabel());
            ps.setInt(5, (int) Math.round(p.getBatasMinimum()));
            ps.setInt(6, p.getIdProduk());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal memperbarui info produk: " + e.getMessage(), e);
        }
    }

    public boolean perbaruiStok(Produk p) {
        try (Connection conn = KoneksiDatabase.getConnection()) {
            return perbaruiStok(conn, p);
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal memperbarui stok produk: " + e.getMessage(), e);
        }
    }

    public boolean perbaruiStok(Connection conn, Produk p) throws SQLException {
        String sql = "UPDATE produk SET stok = ?, stok_masuk = ?, stok_keluar = ?, jenis_perubahan = ?, "
                + "jumlah_perubahan = ?, alasan_perubahan = ?, waktu_perubahan = ?, diubah_oleh = ? "
                + "WHERE id_produk = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, (int) Math.round(p.getStok()));
            ps.setInt(2, (int) Math.round(p.getStokMasuk()));
            ps.setInt(3, (int) Math.round(p.getStokKeluar()));
            ps.setString(4, p.getJenisPerubahan().getLabel());
            ps.setInt(5, (int) Math.round(p.getJumlahPerubahan()));
            ps.setString(6, p.getAlasanPerubahan());
            ps.setTimestamp(7, Timestamp.valueOf(p.getWaktuPerubahan()));
            ps.setInt(8, p.getDiubahOleh());
            ps.setInt(9, p.getIdProduk());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean pernahDipakaiTransaksi(int idProduk) {
        String sql = "SELECT COUNT(*) FROM detail_transaksi WHERE id_produk = ?";
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idProduk);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            return true;
        }
        return false;
    }

    public boolean hapus(int idProduk) {
        String sql = "DELETE FROM produk WHERE id_produk = ? AND stok_keluar = 0";
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idProduk);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public Produk mapRow(ResultSet rs) throws SQLException {
        Produk p = new Produk();
        p.setIdProduk(rs.getInt("id_produk"));
        p.setNamaProduk(rs.getString("nama_produk"));
        p.setHargaSatuan(rs.getDouble("harga_satuan"));
        p.setSatuan(rs.getString("satuan"));
        p.setStok(rs.getInt("stok"));
        p.setBatasMinimum(rs.getInt("batas_minimum"));
        p.setStatus(Status.fromLabel(rs.getString("status")));
        p.setStokAwal(rs.getInt("stok_awal"));
        p.setStokMasuk(rs.getInt("stok_masuk"));
        p.setStokKeluar(rs.getInt("stok_keluar"));
        p.setJenisPerubahan(JenisPerubahan.fromLabel(rs.getString("jenis_perubahan")));
        p.setJumlahPerubahan(rs.getInt("jumlah_perubahan"));
        p.setAlasanPerubahan(rs.getString("alasan_perubahan"));
        Timestamp ts = rs.getTimestamp("waktu_perubahan");
        if (ts != null) {
            p.setWaktuPerubahan(ts.toLocalDateTime());
        }
        p.setDiubahOleh(rs.getInt("diubah_oleh"));
        return p;
    }
}
