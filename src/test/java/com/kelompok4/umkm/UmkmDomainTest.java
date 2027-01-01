package com.kelompok4.umkm;

import com.kelompok4.umkm.akun.Administrator;
import com.kelompok4.umkm.akun.AuthService;
import com.kelompok4.umkm.akun.Employee;
import com.kelompok4.umkm.akun.Owner;
import com.kelompok4.umkm.akun.PasswordHasher;
import com.kelompok4.umkm.akun.Pengguna;
import com.kelompok4.umkm.akun.Periode;
import com.kelompok4.umkm.akun.SesiLogin;
import com.kelompok4.umkm.analisis.AturanInsight;
import com.kelompok4.umkm.analisis.Dashboard;
import com.kelompok4.umkm.analisis.DashboardEmployee;
import com.kelompok4.umkm.analisis.DashboardOwner;
import com.kelompok4.umkm.analisis.HasilAnalisis;
import com.kelompok4.umkm.analisis.Insight;
import com.kelompok4.umkm.analisis.ProdukTerlaris;
import com.kelompok4.umkm.analisis.UmkmAssistant;
import com.kelompok4.umkm.bahan.BahanBaku;
import com.kelompok4.umkm.bahan.Resep;
import com.kelompok4.umkm.enums.JenisInsight;
import com.kelompok4.umkm.enums.JenisLaporan;
import com.kelompok4.umkm.enums.JenisMetode;
import com.kelompok4.umkm.enums.JenisPerubahan;
import com.kelompok4.umkm.enums.JenisTransaksi;
import com.kelompok4.umkm.enums.KondisiStok;
import com.kelompok4.umkm.enums.Role;
import com.kelompok4.umkm.enums.Status;
import com.kelompok4.umkm.enums.SumberTransaksi;
import com.kelompok4.umkm.keuangan.CatatanKeuangan;
import com.kelompok4.umkm.keuangan.Laporan;
import com.kelompok4.umkm.keuangan.LaporanFactory;
import com.kelompok4.umkm.keuangan.LaporanStok;
import com.kelompok4.umkm.keuangan.RingkasanKas;
import com.kelompok4.umkm.produk.ItemInventori;
import com.kelompok4.umkm.produk.Produk;
import com.kelompok4.umkm.transaksi.MetodePembayaran;
import com.kelompok4.umkm.transaksi.Struk;
import com.kelompok4.umkm.transaksi.Transaksi;
import com.kelompok4.umkm.transaksi.TransaksiPenjualan;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pengujian unit JUnit 5 untuk memverifikasi seluruh fitur 1-6 dan penerapan konsep OOP.
 */
public class UmkmDomainTest {

    @Test
    void testFitur1PasswordHasherDanPolimorfismePengguna() {
        String salt = PasswordHasher.buatSalt();
        assertEquals(32, salt.length());
        String hash = PasswordHasher.hash(salt, "rahasia123");
        assertEquals(64, hash.length());
        assertTrue(PasswordHasher.cocok(salt, "rahasia123", hash));
        assertFalse(PasswordHasher.cocok(salt, "salah1234", hash));

        Map<String, Object> dataOwner = new HashMap<>();
        dataOwner.put("id_pengguna", 1);
        dataOwner.put("nama_pengguna", "owner");
        dataOwner.put("kata_sandi", hash);
        dataOwner.put("salt", salt);
        dataOwner.put("nama_lengkap", "Owner Warung");
        dataOwner.put("role", "Owner");
        dataOwner.put("status", "Aktif");

        Pengguna owner = AuthService.buatPengguna(dataOwner);
        assertTrue(owner instanceof Owner);
        assertTrue(owner.getMenu().contains("Keuangan"));
        assertTrue(owner.getMenu().contains("Analisis"));

        Pengguna emp = new Employee(2, "karyawan", hash, salt, "Kasir", Status.AKTIF, null);
        assertFalse(emp.getMenu().contains("Keuangan"));
        assertTrue(emp.getMenu().contains("Kasir"));

        Pengguna adm = new Administrator(3, "admin", hash, salt, "Admin", Status.AKTIF, null);
        assertEquals(List.of("Manajemen Pengguna"), adm.getMenu());

        assertTrue(owner.gantiKataSandi("rahasia123", "sandibaru88"));
        assertNotEquals(salt, owner.getSalt());
        assertTrue(owner.cocokKataSandi("sandibaru88"));

        SesiLogin s1 = SesiLogin.getInstance();
        SesiLogin s2 = SesiLogin.getInstance();
        assertSame(s1, s2);
        s1.mulai(owner);
        assertTrue(s1.isLogin());
        assertTrue(s1.punyaAkses("Keuangan"));
        assertFalse(s1.punyaAkses("Manajemen Pengguna"));
        s1.akhiri();
        assertFalse(s1.isLogin());
    }

    @Test
    void testFitur1PeriodeDanPeriodeSebelumnya() {
        Periode desember = Periode.bulanan(12, 2026);
        assertTrue(desember.isValid());
        assertEquals(LocalDate.of(2026, 12, 1), desember.getTanggalAwal());
        assertEquals(LocalDate.of(2026, 12, 31), desember.getTanggalAkhir());

        Periode sebelumnya = desember.periodeSebelumnya();
        assertEquals(LocalDate.of(2026, 11, 30), sebelumnya.getTanggalAkhir());
        assertEquals(LocalDate.of(2026, 10, 31), sebelumnya.getTanggalAwal());
    }

    @Test
    void testFitur2Dan3ItemInventoriStokDanResep() {
        Produk pisangIjo = new Produk(1, "Pisang Ijo Original", 12000, "porsi", 10, 3, 1);
        assertEquals(KondisiStok.AMAN, pisangIjo.getKondisiStok());
        assertTrue(pisangIjo.bolehDihapus());
        assertTrue(pisangIjo.kurangiStok(7, JenisPerubahan.PENJUALAN, 2));
        assertEquals(3, pisangIjo.getStokBulat());
        assertEquals(KondisiStok.MENIPIS, pisangIjo.getKondisiStok());
        assertFalse(pisangIjo.kurangiStok(4, JenisPerubahan.PENJUALAN, 2));
        assertFalse(pisangIjo.bolehDihapus());

        // Pembatalan mengembalikan stokKeluar sehingga bisa dihapus kembali bila seluruh transaksi batal
        pisangIjo.tambahStok(7, JenisPerubahan.PEMBATALAN, 1);
        assertEquals(10, pisangIjo.getStokBulat());
        assertEquals(0, Math.round(pisangIjo.getStokKeluar()));
        assertTrue(pisangIjo.bolehDihapus());

        BahanBaku tepung = new BahanBaku(1, "Tepung Beras", "kg", 2.0, 0.5, 1);
        BahanBaku gula = new BahanBaku(2, "Gula Pasir", "kg", 1.0, 0.2, 1);
        assertTrue(tepung.catatPembelian(1.0, "Belanja pagi", 2));
        assertEquals(3.0, tepung.getStok(), 0.001);

        Resep resep = new Resep(pisangIjo);
        assertTrue(resep.tambahBahan(tepung, 0.030));
        assertTrue(resep.tambahBahan(gula, 0.015));
        assertFalse(resep.tambahBahan(tepung, 0.050)); // Bahan ganda ditolak
        assertTrue(resep.isValid());

        Map<BahanBaku, Double> kebutuhan = resep.hitungKebutuhan(5);
        assertEquals(0.150, kebutuhan.get(tepung), 0.0001);
        assertEquals(0.075, kebutuhan.get(gula), 0.0001);
    }

    @Test
    void testFitur4TransaksiPenjualanDanStruk() {
        Produk p1 = new Produk(1, "Pisang Ijo Original", 12000, "porsi", 20, 5, 1);
        Produk p2 = new Produk(2, "Pisang Ijo Keju", 15000, "porsi", 10, 3, 1);
        MetodePembayaran qris = new MetodePembayaran(2, "QRIS", com.kelompok4.umkm.enums.JenisMetode.NON_TUNAI, "", Status.AKTIF);

        TransaksiPenjualan trx = new TransaksiPenjualan();
        trx.setIdTransaksi(10);
        trx.setMetode(qris);
        assertTrue(trx.tambahItem(p1, 2));
        assertTrue(trx.tambahItem(p1, 1)); // Duplikat item digabung jadi 3
        assertTrue(trx.tambahItem(p2, 2));

        assertEquals(2, trx.getDetail().size());
        assertEquals(3, trx.getDetail().get(0).getJumlah());
        assertEquals(66000, trx.getTotal(), 0.01);
        assertEquals(SumberTransaksi.PENJUALAN, trx.getSumber());
        assertFalse(trx.bolehDiubahLewatKeuangan());

        Struk struk = new Struk(trx, "Rafael Ibrani");
        String hasilCetak = struk.cetak();
        assertTrue(hasilCetak.contains("TRX-000010"));
        assertTrue(hasilCetak.contains("Pisang Ijo Original"));
        assertEquals(66000, struk.getTotal(), 0.01);
    }

    @Test
    void testFitur5KeuanganPolimorfismeDanLaporanFactory() {
        MetodePembayaran tunai = new MetodePembayaran(1, "Tunai", JenisMetode.TUNAI, "", Status.AKTIF);
        Transaksi penjualan = new TransaksiPenjualan();
        penjualan.setTotal(100000);

        CatatanKeuangan biayaListrik = new CatatanKeuangan(
                5, LocalDate.of(2026, 12, 10), JenisTransaksi.PENGELUARAN,
                "Listrik", 40000, "Bayar token", tunai, 1
        );
        assertTrue(biayaListrik.bolehDiubahLewatKeuangan());
        assertFalse(penjualan.bolehDiubahLewatKeuangan());
        assertEquals(SumberTransaksi.MANUAL, biayaListrik.getSumber());

        RingkasanKas kas = RingkasanKas.hitung(List.of(penjualan, biayaListrik));
        assertEquals(100000, kas.getTotalPemasukan(), 0.01);
        assertEquals(40000, kas.getTotalPengeluaran(), 0.01);
        assertEquals(60000, kas.getSelisihKas(), 0.01);

        assertTrue(LaporanFactory.boleh(JenisLaporan.TRANSAKSI, Role.EMPLOYEE));
        assertTrue(LaporanFactory.boleh(JenisLaporan.STOK, Role.EMPLOYEE));
        assertFalse(LaporanFactory.boleh(JenisLaporan.PEMASUKAN, Role.EMPLOYEE));
        assertTrue(LaporanFactory.boleh(JenisLaporan.PENGELUARAN, Role.OWNER));
        assertFalse(LaporanFactory.boleh(JenisLaporan.TRANSAKSI, Role.ADMINISTRATOR));

        Produk p = new Produk(1, "Pisang Ijo", 12000, "porsi", 5, 2, 1);
        BahanBaku b = new BahanBaku(1, "Santan", "liter", 1, 1, 1);
        List<ItemInventori> inventori = List.of(p, b);
        Owner owner = new Owner(1, "owner", "h", "s", "Owner", Status.AKTIF, null);

        Laporan laporanStok = new LaporanStok(Periode.bulanan(12, 2026), owner, inventori);
        laporanStok.generate();
        assertEquals(2, laporanStok.getBaris().size());
        assertEquals(2.0, laporanStok.getTotalLaporan(), 0.01);
    }

    @Test
    void testFitur6DashboardDanUmkmAssistantStrategy() {
        Owner owner = new Owner(1, "owner", "h", "s", "Owner", Status.AKTIF, null);
        Employee emp = new Employee(2, "karyawan", "h", "s", "Employee", Status.AKTIF, null);

        assertTrue(Dashboard.untuk(owner) instanceof DashboardOwner);
        assertTrue(Dashboard.untuk(emp) instanceof DashboardEmployee);

        BahanBaku skm = new BahanBaku(6, "Susu Kental Manis", "sachet", 2, 5, 1);
        HasilAnalisis analisis = new HasilAnalisis(
                Periode.bulanan(12, 2026),
                new ProdukTerlaris("Pisang Ijo Keju", 12),
                25.0,
                List.of(),
                List.of(skm),
                500000,
                650000
        );

        UmkmAssistant assistant = new UmkmAssistant();
        List<AturanInsight> terpenuhi = assistant.terapkanAturan(analisis);
        assertEquals(4, terpenuhi.size());

        Insight insight = assistant.susunInsight(analisis, terpenuhi);
        assertTrue(insight.isPeringatan());
        assertEquals(JenisInsight.STOK_MENIPIS, insight.getJenisInsight());
        assertNotNull(insight.getRekomendasi());

        // Kasus hanya aturan informasional terpenuhi -> jenisInsight dan rekomendasi harus null
        HasilAnalisis aman = new HasilAnalisis(
                Periode.bulanan(12, 2026),
                new ProdukTerlaris("Pisang Ijo Original", 5),
                10.0,
                List.of(),
                List.of(),
                500000,
                100000
        );
        Insight infoSaja = assistant.susunInsight(aman, assistant.terapkanAturan(aman));
        assertFalse(infoSaja.isPeringatan());
        assertNull(infoSaja.getJenisInsight());
        assertNull(infoSaja.getRekomendasi());
    }
}
