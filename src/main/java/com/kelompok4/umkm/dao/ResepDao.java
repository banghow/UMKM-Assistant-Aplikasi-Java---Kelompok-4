package com.kelompok4.umkm.dao;

import com.kelompok4.umkm.bahan.BahanBaku;
import com.kelompok4.umkm.bahan.ItemResep;
import com.kelompok4.umkm.bahan.Resep;
import com.kelompok4.umkm.config.KoneksiDatabase;
import com.kelompok4.umkm.produk.Produk;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Data Access Object untuk tabel resep (D2).
 */
public class ResepDao {

    private final ProdukDao produkDao;
    private final BahanDao bahanDao;

    public ResepDao() {
        this(new ProdukDao(), new BahanDao());
    }

    public ResepDao(ProdukDao produkDao, BahanDao bahanDao) {
        this.produkDao = produkDao;
        this.bahanDao = bahanDao;
    }

    public Resep cariByIdProduk(int idProduk) {
        try (Connection conn = KoneksiDatabase.getConnection()) {
            return cariByIdProduk(conn, idProduk);
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal memuat resep produk: " + e.getMessage(), e);
        }
    }

    public Resep cariByIdProduk(Connection conn, int idProduk) throws SQLException {
        Produk produk = produkDao.cariById(conn, idProduk);
        if (produk == null) {
            return null;
        }
        Resep resep = new Resep(produk);
        String sql = "SELECT r.jumlah_per_porsi, b.* FROM resep r "
                + "JOIN bahan_baku b ON b.id_bahan = r.id_bahan "
                + "WHERE r.id_produk = ? ORDER BY r.id_resep ASC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idProduk);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BahanBaku bahan = bahanDao.mapRow(rs);
                    double takaran = rs.getDouble("jumlah_per_porsi");
                    resep.getDaftarBahan().add(new ItemResep(bahan, takaran));
                }
            }
        }
        return resep;
    }

    public List<Resep> ambilSemuaResep() {
        Map<Integer, Resep> map = new LinkedHashMap<>();
        String sql = "SELECT p.id_produk, p.nama_produk, p.harga_satuan, p.satuan AS produk_satuan, "
                + "p.stok AS produk_stok, p.status AS produk_status, "
                + "r.jumlah_per_porsi, b.* "
                + "FROM resep r "
                + "JOIN produk p ON p.id_produk = r.id_produk "
                + "JOIN bahan_baku b ON b.id_bahan = r.id_bahan "
                + "ORDER BY p.id_produk ASC, r.id_resep ASC";
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int idProduk = rs.getInt("id_produk");
                Resep r = map.get(idProduk);
                if (r == null) {
                    Produk p = produkDao.cariById(conn, idProduk);
                    r = new Resep(p);
                    map.put(idProduk, r);
                }
                BahanBaku bahan = bahanDao.mapRow(rs);
                r.getDaftarBahan().add(new ItemResep(bahan, rs.getDouble("jumlah_per_porsi")));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal mengambil daftar resep: " + e.getMessage(), e);
        }
        return new ArrayList<>(map.values());
    }

    public boolean simpanResep(Resep resep) {
        if (resep == null || resep.getProduk() == null || !resep.isValid()) {
            return false;
        }
        String hapusSql = "DELETE FROM resep WHERE id_produk = ?";
        String tambahSql = "INSERT INTO resep (id_produk, id_bahan, jumlah_per_porsi) VALUES (?, ?, ?)";
        try (Connection conn = KoneksiDatabase.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psDel = conn.prepareStatement(hapusSql)) {
                psDel.setInt(1, resep.getProduk().getIdProduk());
                psDel.executeUpdate();
            }
            try (PreparedStatement psIns = conn.prepareStatement(tambahSql)) {
                for (ItemResep item : resep.getDaftarBahan()) {
                    psIns.setInt(1, resep.getProduk().getIdProduk());
                    psIns.setInt(2, item.getBahan().getIdBahan());
                    psIns.setDouble(3, item.getJumlahPerPorsi());
                    psIns.addBatch();
                }
                psIns.executeBatch();
            }
            conn.commit();
            return true;
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menyimpan resep produk: " + e.getMessage(), e);
        }
    }

    public boolean hapusResepProduk(int idProduk) {
        String sql = "DELETE FROM resep WHERE id_produk = ?";
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idProduk);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean apakahBahanDipakaiDiResep(int idBahan) {
        String sql = "SELECT COUNT(*) FROM resep WHERE id_bahan = ?";
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idBahan);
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
}
