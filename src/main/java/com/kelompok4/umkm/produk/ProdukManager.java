package com.kelompok4.umkm.produk;

import com.kelompok4.umkm.dao.ProdukDao;
import com.kelompok4.umkm.enums.KondisiStok;
import com.kelompok4.umkm.enums.Status;

import java.util.ArrayList;
import java.util.List;

/**
 * Pengelola bisnis data Produk & Stok (validasi, pencarian, penyesuaian stok, dan sinkronisasi DAO).
 */
public class ProdukManager {

    private final ProdukDao produkDao;
    private List<Produk> daftarProduk;

    public ProdukManager() {
        this(new ProdukDao());
    }

    public ProdukManager(ProdukDao produkDao) {
        this.produkDao = produkDao;
        this.daftarProduk = new ArrayList<>();
    }

    public List<Produk> ambilSemua() {
        this.daftarProduk = produkDao.ambilSemua();
        return this.daftarProduk;
    }

    public Produk cariById(int id) {
        return produkDao.cariById(id);
    }

    public String tambahProduk(String nama, double harga, String satuan, int stokAwal, int batasMin, int idPengguna) {
        String namaBersih = nama == null ? "" : nama.trim();
        String satuanBersih = satuan == null ? "" : satuan.trim();

        if (namaBersih.isEmpty() || namaBersih.length() > 100) {
            return "Nama produk wajib diisi (maksimal 100 karakter).";
        }
        if (harga <= 0) {
            return "Harga satuan produk harus lebih dari 0.";
        }
        if (satuanBersih.isEmpty() || satuanBersih.length() > 20) {
            return "Satuan produk wajib diisi (maksimal 20 karakter).";
        }
        if (stokAwal < 0 || batasMin < 0) {
            return "Stok awal dan batas minimum produk tidak boleh negatif.";
        }
        if (produkDao.cariByNama(namaBersih) != null) {
            return "Nama produk '" + namaBersih + "' sudah terdaftar.";
        }

        Produk produk = new Produk(0, namaBersih, harga, satuanBersih, stokAwal, batasMin, idPengguna);
        boolean tersimpan = produkDao.simpan(produk);
        if (!tersimpan) {
            return "Gagal menyimpan produk baru ke database.";
        }
        ambilSemua();
        return "OK: Produk '" + namaBersih + "' berhasil ditambahkan.";
    }

    public String ubahProduk(int id, String nama, double harga, String satuan, Status status, int batasMin) {
        Produk produk = produkDao.cariById(id);
        if (produk == null) {
            return "Produk tidak ditemukan.";
        }
        String namaBersih = nama == null ? "" : nama.trim();
        String satuanBersih = satuan == null ? "" : satuan.trim();

        if (namaBersih.isEmpty() || namaBersih.length() > 100) {
            return "Nama produk wajib diisi (maksimal 100 karakter).";
        }
        if (!produk.ubahHarga(harga)) {
            return "Harga satuan produk harus lebih dari 0.";
        }
        if (satuanBersih.isEmpty() || satuanBersih.length() > 20) {
            return "Satuan produk wajib diisi (maksimal 20 karakter).";
        }
        if (batasMin < 0 || status == null) {
            return "Batas minimum tidak boleh negatif dan status wajib dipilih.";
        }

        Produk duplikat = produkDao.cariByNama(namaBersih);
        if (duplikat != null && duplikat.getIdProduk() != id) {
            return "Nama produk '" + namaBersih + "' sudah digunakan produk lain.";
        }

        produk.setNamaProduk(namaBersih);
        produk.setSatuan(satuanBersih);
        produk.setStatus(status);
        produk.setBatasMinimum(batasMin);

        boolean berhasil = produkDao.perbaruiInfo(produk);
        if (!berhasil) {
            return "Gagal memperbarui informasi produk.";
        }
        ambilSemua();
        return "OK: Produk '" + namaBersih + "' berhasil diperbarui.";
    }

    public String hapusProduk(int id) {
        Produk produk = produkDao.cariById(id);
        if (produk == null) {
            return "Produk tidak ditemukan.";
        }
        if (produk.bolehDihapus() && !produkDao.pernahDipakaiTransaksi(id)) {
            boolean terhapus = produkDao.hapus(id);
            if (!terhapus) {
                return "Gagal menghapus produk.";
            }
            ambilSemua();
            return "OK: Produk '" + produk.getNamaProduk() + "' beserta resepnya berhasil dihapus.";
        }

        produk.setStatus(Status.NONAKTIF);
        boolean dinonaktifkan = produkDao.perbaruiInfo(produk);
        if (!dinonaktifkan) {
            return "Gagal menonaktifkan produk.";
        }
        ambilSemua();
        return "OK: Produk '" + produk.getNamaProduk() + "' sudah pernah terjual sehingga dinonaktifkan.";
    }

    public String sesuaikanStok(int id, int stokBaru, String alasan, int idPengguna) {
        Produk produk = produkDao.cariById(id);
        if (produk == null) {
            return "Produk tidak ditemukan.";
        }
        if (stokBaru < 0) {
            return "Stok baru produk tidak boleh negatif.";
        }
        if (alasan == null || alasan.trim().isEmpty() || alasan.trim().length() > 255) {
            return "Alasan penyesuaian stok wajib diisi (maksimal 255 karakter).";
        }

        boolean ok = produk.sesuaikanStok(stokBaru, alasan, idPengguna);
        if (!ok) {
            return "Penyesuaian stok gagal diterapkan.";
        }
        boolean tersimpan = produkDao.perbaruiStok(produk);
        if (!tersimpan) {
            return "Gagal menyimpan penyesuaian stok ke database.";
        }
        ambilSemua();
        return "OK: Stok '" + produk.getNamaProduk() + "' disesuaikan menjadi " + stokBaru + " " + produk.getSatuan() + ".";
    }

    public List<Produk> cariProduk(String kataKunci, KondisiStok kondisi) {
        List<Produk> sumber = ambilSemua();
        String kunci = kataKunci == null ? "" : kataKunci.trim().toLowerCase();
        List<Produk> hasil = new ArrayList<>();
        for (Produk p : sumber) {
            boolean cocokKata = kunci.isEmpty()
                    || p.getNamaProduk().toLowerCase().contains(kunci)
                    || p.getSatuan().toLowerCase().contains(kunci);
            boolean cocokKondisi = kondisi == null || p.getKondisiStok() == kondisi;
            if (cocokKata && cocokKondisi) {
                hasil.add(p);
            }
        }
        return hasil;
    }

    public List<Produk> getProdukAktif() {
        List<Produk> sumber = ambilSemua();
        List<Produk> aktif = new ArrayList<>();
        for (Produk p : sumber) {
            if (p.isAktif()) {
                aktif.add(p);
            }
        }
        return aktif;
    }

    public List<Produk> getDaftarProduk() {
        return daftarProduk;
    }
}
