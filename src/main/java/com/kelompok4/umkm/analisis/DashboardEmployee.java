package com.kelompok4.umkm.analisis;

import com.kelompok4.umkm.akun.Pengguna;
import com.kelompok4.umkm.bahan.BahanBaku;
import com.kelompok4.umkm.dao.BahanDao;
import com.kelompok4.umkm.dao.ProdukDao;
import com.kelompok4.umkm.enums.KondisiStok;
import com.kelompok4.umkm.produk.Produk;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Dashboard ringkas untuk Employee: menampilkan jumlah transaksi hari ini serta daftar stok menipis tanpa data keuangan.
 */
public class DashboardEmployee extends Dashboard {

    private List<Produk> produkStokMenipis;
    private List<BahanBaku> bahanStokMenipis;

    public DashboardEmployee(Pengguna pengguna) {
        super(pengguna);
        this.produkStokMenipis = new ArrayList<>();
        this.bahanStokMenipis = new ArrayList<>();
    }

    @Override
    public void susun() {
        ProdukDao produkDao = new ProdukDao();
        BahanDao bahanDao = new BahanDao();

        this.tanggalBuat = LocalDateTime.now();
        this.jumlahTransaksiHariIni = hitungTransaksiHariIni();

        this.produkStokMenipis = new ArrayList<>();
        for (Produk p : produkDao.ambilSemua()) {
            if (p.isAktif() && p.getKondisiStok() != KondisiStok.AMAN) {
                this.produkStokMenipis.add(p);
            }
        }

        this.bahanStokMenipis = new ArrayList<>();
        for (BahanBaku b : bahanDao.ambilSemua()) {
            if (b.isAktif() && b.getKondisiStok() != KondisiStok.AMAN) {
                this.bahanStokMenipis.add(b);
            }
        }
    }

    @Override
    public String getJudul() {
        return "Dashboard Operasional Kasir & Stok";
    }

    public List<Produk> getProdukStokMenipis() {
        return produkStokMenipis;
    }

    public List<BahanBaku> getBahanStokMenipis() {
        return bahanStokMenipis;
    }
}
