package com.kelompok4.umkm.bahan;

import com.kelompok4.umkm.dao.BahanDao;
import com.kelompok4.umkm.dao.ResepDao;
import com.kelompok4.umkm.enums.KondisiStok;
import com.kelompok4.umkm.enums.Status;

import java.util.ArrayList;
import java.util.List;

/**
 * Pengelola bisnis Bahan Baku dan Resep Produk.
 */
public class BahanManager {

    private final BahanDao bahanDao;
    private final ResepDao resepDao;
    private List<BahanBaku> daftarBahan;

    public BahanManager() {
        this(new BahanDao(), new ResepDao());
    }

    public BahanManager(BahanDao bahanDao, ResepDao resepDao) {
        this.bahanDao = bahanDao;
        this.resepDao = resepDao;
        this.daftarBahan = new ArrayList<>();
    }

    public List<BahanBaku> ambilSemua() {
        this.daftarBahan = bahanDao.ambilSemua();
        return this.daftarBahan;
    }

    public BahanBaku cariById(int id) {
        return bahanDao.cariById(id);
    }

    public String tambahBahan(String nama, String satuan, double stokAwal, double batasMin, int idPengguna) {
        String namaBersih = nama == null ? "" : nama.trim();
        String satuanBersih = satuan == null ? "" : satuan.trim();

        if (namaBersih.isEmpty() || namaBersih.length() > 100) {
            return "Nama bahan baku wajib diisi (maksimal 100 karakter).";
        }
        if (satuanBersih.isEmpty() || satuanBersih.length() > 20) {
            return "Satuan bahan baku wajib diisi (maksimal 20 karakter).";
        }
        if (stokAwal < 0 || batasMin < 0) {
            return "Stok awal dan batas minimum bahan tidak boleh negatif.";
        }
        if (bahanDao.cariByNama(namaBersih) != null) {
            return "Nama bahan baku '" + namaBersih + "' sudah terdaftar (harus unik).";
        }

        BahanBaku bahan = new BahanBaku(0, namaBersih, satuanBersih, stokAwal, batasMin, idPengguna);
        boolean tersimpan = bahanDao.simpan(bahan);
        if (!tersimpan) {
            return "Gagal menyimpan bahan baku baru.";
        }
        ambilSemua();
        return "OK: Bahan baku '" + namaBersih + "' berhasil ditambahkan.";
    }

    public String ubahBahan(int id, String nama, String satuan, Status status, double batasMin) {
        BahanBaku bahan = bahanDao.cariById(id);
        if (bahan == null) {
            return "Bahan baku tidak ditemukan.";
        }
        String namaBersih = nama == null ? "" : nama.trim();
        String satuanBersih = satuan == null ? "" : satuan.trim();

        if (namaBersih.isEmpty() || namaBersih.length() > 100) {
            return "Nama bahan baku wajib diisi (maksimal 100 karakter).";
        }
        if (satuanBersih.isEmpty() || satuanBersih.length() > 20) {
            return "Satuan bahan baku wajib diisi (maksimal 20 karakter).";
        }
        if (batasMin < 0 || status == null) {
            return "Batas minimum tidak boleh negatif dan status wajib dipilih.";
        }

        BahanBaku duplikat = bahanDao.cariByNama(namaBersih);
        if (duplikat != null && duplikat.getIdBahan() != id) {
            return "Nama bahan baku '" + namaBersih + "' sudah digunakan bahan lain.";
        }

        bahan.setNamaBahan(namaBersih);
        bahan.setSatuan(satuanBersih);
        bahan.setStatus(status);
        bahan.setBatasMinimum(batasMin);

        boolean berhasil = bahanDao.perbaruiInfo(bahan);
        if (!berhasil) {
            return "Gagal memperbarui informasi bahan baku.";
        }
        ambilSemua();
        return "OK: Bahan baku '" + namaBersih + "' berhasil diperbarui.";
    }

    public String hapusBahan(int id) {
        BahanBaku bahan = bahanDao.cariById(id);
        if (bahan == null) {
            return "Bahan baku tidak ditemukan.";
        }
        boolean dipakaiResep = resepDao.apakahBahanDipakaiDiResep(id);
        if (bahan.bolehDihapus() && !dipakaiResep) {
            boolean terhapus = bahanDao.hapus(id);
            if (!terhapus) {
                return "Gagal menghapus bahan baku.";
            }
            ambilSemua();
            return "OK: Bahan baku '" + bahan.getNamaBahan() + "' berhasil dihapus permanen.";
        }

        bahan.setStatus(Status.NONAKTIF);
        boolean dinonaktifkan = bahanDao.perbaruiInfo(bahan);
        if (!dinonaktifkan) {
            return "Gagal menonaktifkan bahan baku.";
        }
        ambilSemua();
        return "OK: Bahan baku '" + bahan.getNamaBahan() + "' sudah pernah dipakai atau masuk resep sehingga dinonaktifkan.";
    }

    public String catatPembelian(int id, double jumlahBeli, String ket, int idPengguna) {
        BahanBaku bahan = bahanDao.cariById(id);
        if (bahan == null) {
            return "Bahan baku tidak ditemukan.";
        }
        if (jumlahBeli <= 0) {
            return "Jumlah pembelian bahan harus lebih dari 0.";
        }
        if (ket != null && ket.trim().length() > 255) {
            return "Keterangan pembelian maksimal 255 karakter.";
        }

        bahan.catatPembelian(jumlahBeli, ket, idPengguna);
        boolean berhasil = bahanDao.perbaruiStok(bahan);
        if (!berhasil) {
            return "Gagal menyimpan pembelian bahan ke database.";
        }
        ambilSemua();
        return "OK: Pembelian " + jumlahBeli + " " + bahan.getSatuan() + " '" + bahan.getNamaBahan() + "' berhasil dicatat.";
    }

    public String sesuaikanStok(int id, double stokBaru, String alasan, int idPengguna) {
        BahanBaku bahan = bahanDao.cariById(id);
        if (bahan == null) {
            return "Bahan baku tidak ditemukan.";
        }
        if (stokBaru < 0) {
            return "Stok baru bahan tidak boleh negatif.";
        }
        if (alasan == null || alasan.trim().isEmpty() || alasan.trim().length() > 255) {
            return "Alasan penyesuaian stok wajib diisi (maksimal 255 karakter).";
        }

        bahan.sesuaikanStok(stokBaru, alasan, idPengguna);
        boolean berhasil = bahanDao.perbaruiStok(bahan);
        if (!berhasil) {
            return "Gagal menyimpan penyesuaian stok bahan.";
        }
        ambilSemua();
        return "OK: Stok bahan '" + bahan.getNamaBahan() + "' disesuaikan menjadi " + stokBaru + " " + bahan.getSatuan() + ".";
    }

    public List<BahanBaku> cariBahan(String kataKunci, KondisiStok kondisi) {
        List<BahanBaku> sumber = ambilSemua();
        String kunci = kataKunci == null ? "" : kataKunci.trim().toLowerCase();
        List<BahanBaku> hasil = new ArrayList<>();
        for (BahanBaku b : sumber) {
            boolean cocokKata = kunci.isEmpty()
                    || b.getNamaBahan().toLowerCase().contains(kunci)
                    || b.getSatuan().toLowerCase().contains(kunci);
            boolean cocokKondisi = kondisi == null || b.getKondisiStok() == kondisi;
            if (cocokKata && cocokKondisi) {
                hasil.add(b);
            }
        }
        return hasil;
    }

    public List<BahanBaku> getBahanAktif() {
        List<BahanBaku> sumber = ambilSemua();
        List<BahanBaku> aktif = new ArrayList<>();
        for (BahanBaku b : sumber) {
            if (b.isAktif()) {
                aktif.add(b);
            }
        }
        return aktif;
    }

    public String simpanResep(Resep r) {
        if (r == null || r.getProduk() == null) {
            return "Produk untuk resep wajib dipilih.";
        }
        if (!r.isValid()) {
            return "Resep tidak valid: pastikan minimal ada 1 bahan Aktif, takaran lebih dari 0, dan tidak ada bahan ganda.";
        }
        boolean berhasil = resepDao.simpanResep(r);
        if (!berhasil) {
            return "Gagal menyimpan resep produk ke database.";
        }
        return "OK: Resep untuk produk '" + r.getProduk().getNamaProduk() + "' berhasil disimpan.";
    }

    public Resep getResep(int idProduk) {
        return resepDao.cariByIdProduk(idProduk);
    }

    public List<Resep> ambilSemuaResep() {
        return resepDao.ambilSemuaResep();
    }

    public List<BahanBaku> getDaftarBahan() {
        return daftarBahan;
    }
}
