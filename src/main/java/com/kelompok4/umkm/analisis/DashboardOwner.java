package com.kelompok4.umkm.analisis;

import com.kelompok4.umkm.akun.Pengguna;
import com.kelompok4.umkm.akun.Periode;
import com.kelompok4.umkm.dao.BahanDao;
import com.kelompok4.umkm.dao.KeuanganDao;
import com.kelompok4.umkm.dao.ProdukDao;
import com.kelompok4.umkm.dao.TransaksiDao;
import com.kelompok4.umkm.enums.KondisiStok;
import com.kelompok4.umkm.keuangan.RingkasanKas;
import com.kelompok4.umkm.produk.Produk;
import com.kelompok4.umkm.bahan.BahanBaku;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Dashboard lengkap untuk Owner: menampilkan omzet, arus kas, stok menipis, 5 produk terlaris, dan insight UMKM Assistant.
 */
public class DashboardOwner extends Dashboard {

    private double omzetHariIni;
    private double omzetBulan;
    private int jumlahTransaksiBulan;
    private double totalPemasukanBulan;
    private double totalPengeluaranBulan;
    private double selisihKasBulan;
    private int jumlahProdukMenipis;
    private int jumlahBahanMenipis;
    private List<ProdukTerlaris> produkTerlarisBulan;
    private List<Insight> daftarInsight;

    private List<Produk> daftarProdukMenipis = new ArrayList<>();
    private List<BahanBaku> daftarBahanMenipis = new ArrayList<>();

    public DashboardOwner(Pengguna pengguna) {
        super(pengguna);
        this.produkTerlarisBulan = new ArrayList<>();
        this.daftarInsight = new ArrayList<>();
    }

    @Override
    public void susun() {
        TransaksiDao transaksiDao = new TransaksiDao();
        KeuanganDao keuanganDao = new KeuanganDao();
        ProdukDao produkDao = new ProdukDao();
        BahanDao bahanDao = new BahanDao();

        LocalDate hariIni = LocalDate.now();
        Periode periodeHariIni = new Periode(hariIni, hariIni);
        Periode periodeBulanIni = Periode.bulanan(hariIni.getMonthValue(), hariIni.getYear());

        this.tanggalBuat = java.time.LocalDateTime.now();
        this.jumlahTransaksiHariIni = hitungTransaksiHariIni();
        this.omzetHariIni = transaksiDao.hitungOmzetPenjualan(periodeHariIni);
        this.omzetBulan = transaksiDao.hitungOmzetPenjualan(periodeBulanIni);
        this.jumlahTransaksiBulan = transaksiDao.ambilRiwayatPenjualan(periodeBulanIni).size();

        RingkasanKas kasBulan = RingkasanKas.hitung(keuanganDao.ambilSemua(periodeBulanIni, null));
        this.totalPemasukanBulan = kasBulan.getTotalPemasukan();
        this.totalPengeluaranBulan = kasBulan.getTotalPengeluaran();
        this.selisihKasBulan = kasBulan.getSelisihKas();

        this.daftarProdukMenipis = new ArrayList<>();
        for (Produk p : produkDao.ambilSemua()) {
            if (p.isAktif() && p.getKondisiStok() != KondisiStok.AMAN) {
                this.daftarProdukMenipis.add(p);
            }
        }
        this.jumlahProdukMenipis = this.daftarProdukMenipis.size();

        this.daftarBahanMenipis = new ArrayList<>();
        for (BahanBaku b : bahanDao.ambilSemua()) {
            if (b.isAktif() && b.getKondisiStok() != KondisiStok.AMAN) {
                this.daftarBahanMenipis.add(b);
            }
        }
        this.jumlahBahanMenipis = this.daftarBahanMenipis.size();

        this.produkTerlarisBulan = transaksiDao.ambilProdukTerlaris(periodeBulanIni, 5);

        AnalisisData analisis = new AnalisisData(periodeBulanIni, transaksiDao, keuanganDao, produkDao, bahanDao);
        HasilAnalisis hasilAnalisis = analisis.jalankan();
        UmkmAssistant assistant = new UmkmAssistant(transaksiDao);
        this.daftarInsight = assistant.buatDaftarInsight(hasilAnalisis);
    }

    @Override
    public String getJudul() {
        return "Dashboard Lengkap & Insight UMKM Assistant";
    }

    public double getOmzetHariIni() {
        return omzetHariIni;
    }

    public double getOmzetBulan() {
        return omzetBulan;
    }

    public int getJumlahTransaksiBulan() {
        return jumlahTransaksiBulan;
    }

    public double getTotalPemasukanBulan() {
        return totalPemasukanBulan;
    }

    public double getTotalPengeluaranBulan() {
        return totalPengeluaranBulan;
    }

    public double getSelisihKasBulan() {
        return selisihKasBulan;
    }

    public int getJumlahProdukMenipis() {
        return jumlahProdukMenipis;
    }

    public int getJumlahBahanMenipis() {
        return jumlahBahanMenipis;
    }

    public List<ProdukTerlaris> getProdukTerlarisBulan() {
        return produkTerlarisBulan;
    }

    public List<Insight> getDaftarInsight() {
        return daftarInsight;
    }

    public List<Produk> getDaftarProdukMenipis() {
        return daftarProdukMenipis;
    }

    public List<BahanBaku> getDaftarBahanMenipis() {
        return daftarBahanMenipis;
    }
}
