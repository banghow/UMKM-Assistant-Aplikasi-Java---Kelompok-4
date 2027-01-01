package com.kelompok4.umkm.analisis;

import com.kelompok4.umkm.akun.Periode;
import com.kelompok4.umkm.bahan.BahanBaku;
import com.kelompok4.umkm.dao.BahanDao;
import com.kelompok4.umkm.dao.KeuanganDao;
import com.kelompok4.umkm.dao.ProdukDao;
import com.kelompok4.umkm.dao.TransaksiDao;
import com.kelompok4.umkm.enums.KondisiStok;
import com.kelompok4.umkm.keuangan.RingkasanKas;
import com.kelompok4.umkm.produk.Produk;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Kelas pengolah agregasi data bisnis UMKM per periode (omzet, tren, produk terlaris, stok menipis, arus kas).
 */
public class AnalisisData {

    private final Periode periode;
    private final TransaksiDao transaksiDao;
    private final KeuanganDao keuanganDao;
    private final ProdukDao produkDao;
    private final BahanDao bahanDao;

    private List<Produk> produkStokMenipis = new ArrayList<>();
    private List<BahanBaku> bahanStokMenipis = new ArrayList<>();

    public AnalisisData(Periode periode) {
        this(periode, new TransaksiDao(), new KeuanganDao(), new ProdukDao(), new BahanDao());
    }

    public AnalisisData(Periode periode, TransaksiDao transaksiDao, KeuanganDao keuanganDao,
                        ProdukDao produkDao, BahanDao bahanDao) {
        LocalDate hariIni = LocalDate.now();
        this.periode = (periode != null && periode.isValid())
                ? periode
                : Periode.bulanan(hariIni.getMonthValue(), hariIni.getYear());
        this.transaksiDao = transaksiDao;
        this.keuanganDao = keuanganDao;
        this.produkDao = produkDao;
        this.bahanDao = bahanDao;
    }

    public HasilAnalisis jalankan() {
        double penjualanIni = hitungPenjualan(this.periode);
        Periode lalu = this.periode.periodeSebelumnya();
        double penjualanLalu = hitungPenjualan(lalu);

        Double perubahanPersen = null;
        if (penjualanLalu > 0) {
            perubahanPersen = Math.round(((penjualanIni - penjualanLalu) / penjualanLalu) * 10000.0) / 100.0;
        }

        ProdukTerlaris terlaris = cariProdukTerlaris();
        cariStokMenipis();

        RingkasanKas kas = RingkasanKas.hitung(keuanganDao.ambilSemua(this.periode, null));

        HasilAnalisis hasil = new HasilAnalisis(
                this.periode,
                terlaris,
                perubahanPersen,
                this.produkStokMenipis,
                this.bahanStokMenipis,
                kas.getTotalPemasukan(),
                kas.getTotalPengeluaran()
        );
        hasil.setPenjualanPeriodeIni(penjualanIni);
        hasil.setPenjualanPeriodeLalu(penjualanLalu);
        return hasil;
    }

    private double hitungPenjualan(Periode p) {
        if (p == null || !p.isValid()) {
            return 0;
        }
        return transaksiDao.hitungOmzetPenjualan(p);
    }

    private ProdukTerlaris cariProdukTerlaris() {
        List<ProdukTerlaris> daftar = transaksiDao.ambilProdukTerlaris(this.periode, 1);
        if (daftar.isEmpty()) {
            return null;
        }
        return daftar.get(0);
    }

    private void cariStokMenipis() {
        this.produkStokMenipis = new ArrayList<>();
        this.bahanStokMenipis = new ArrayList<>();

        for (Produk p : produkDao.ambilSemua()) {
            if (p.isAktif() && p.getKondisiStok() != KondisiStok.AMAN) {
                this.produkStokMenipis.add(p);
            }
        }
        for (BahanBaku b : bahanDao.ambilSemua()) {
            if (b.isAktif() && b.getKondisiStok() != KondisiStok.AMAN) {
                this.bahanStokMenipis.add(b);
            }
        }
    }

    public Periode getPeriode() {
        return periode;
    }
}
