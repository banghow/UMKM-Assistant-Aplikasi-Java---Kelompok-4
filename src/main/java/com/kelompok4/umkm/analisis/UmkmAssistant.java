package com.kelompok4.umkm.analisis;

import com.kelompok4.umkm.dao.TransaksiDao;
import com.kelompok4.umkm.enums.JenisInsight;
import com.kelompok4.umkm.transaksi.Transaksi;

import java.util.ArrayList;
import java.util.List;

/**
 * Mesin asisten berbasis aturan (rule-based) yang mengevaluasi HasilAnalisis
 * menggunakan kumpulan strategi AturanInsight untuk menghasilkan Insight dan rekomendasi.
 */
public class UmkmAssistant {

    private final List<AturanInsight> daftarAturan;
    private final TransaksiDao transaksiDao;

    public UmkmAssistant() {
        this(new TransaksiDao());
    }

    public UmkmAssistant(TransaksiDao transaksiDao) {
        this.transaksiDao = transaksiDao;
        this.daftarAturan = new ArrayList<>();
        tambahAturan(new AturanStokMenipis());
        tambahAturan(new AturanPengeluaranMelebihiPemasukan());
        tambahAturan(new AturanProdukTerlaris());
        tambahAturan(new AturanTrenPenjualan());
    }

    public void tambahAturan(AturanInsight a) {
        if (a != null) {
            this.daftarAturan.add(a);
        }
    }

    public HasilAnalisis terimaHasilAnalisis(HasilAnalisis h) {
        return h;
    }

    public List<AturanInsight> terapkanAturan(HasilAnalisis h) {
        HasilAnalisis tervalidasi = terimaHasilAnalisis(h);
        List<AturanInsight> terpenuhi = new ArrayList<>();
        if (tervalidasi == null) {
            return terpenuhi;
        }
        for (AturanInsight aturan : daftarAturan) {
            if (aturan.cek(tervalidasi)) {
                terpenuhi.add(aturan);
            }
        }
        return terpenuhi;
    }

    /**
     * Menyusun satu ringkasan Insight gabungan dari seluruh aturan yang terpenuhi.
     * Sesuai Data Dictionary: jenisInsight dan rekomendasi hanya diisi jika ada aturan peringatan.
     */
    public Insight susunInsight(HasilAnalisis h, List<AturanInsight> terpenuhi) {
        if (terpenuhi == null || terpenuhi.isEmpty()) {
            return new Insight(null, "Kondisi bisnis stabil. Tidak ada peringatan khusus pada periode ini.", null);
        }

        List<String> pesanList = new ArrayList<>();
        JenisInsight jenisPrioritas = null;
        String rekomendasiPrioritas = null;

        for (AturanInsight aturan : terpenuhi) {
            pesanList.add(aturan.buatPesan(h));
            if (aturan.isPeringatan() && jenisPrioritas == null) {
                jenisPrioritas = aturan.getJenis();
                rekomendasiPrioritas = aturan.buatRekomendasi(h);
            }
        }

        String pesanGabungan = String.join(" ", pesanList);
        return new Insight(jenisPrioritas, pesanGabungan, rekomendasiPrioritas);
    }

    /**
     * Menghasilkan daftar kartu Insight individual untuk setiap aturan yang aktif/relevan di dashboard.
     */
    public List<Insight> buatDaftarInsight(HasilAnalisis h) {
        List<Insight> kartu = new ArrayList<>();
        if (h == null) {
            return kartu;
        }
        List<AturanInsight> terpenuhi = terapkanAturan(h);
        for (AturanInsight aturan : terpenuhi) {
            kartu.add(new Insight(
                    aturan.getJenis(),
                    aturan.buatPesan(h),
                    aturan.buatRekomendasi(h)
            ));
        }
        return kartu;
    }

    /**
     * Menjalankan evaluasi aturan lalu menyimpan Insight berjenis peringatan ke transaksi terbaru.
     */
    public void proses(HasilAnalisis h, Transaksi terbaru) {
        List<AturanInsight> terpenuhi = terapkanAturan(h);
        Insight hasil = susunInsight(h, terpenuhi);
        if (terbaru != null && hasil.isPeringatan()) {
            terbaru.setInsight(hasil);
            if (terbaru.getIdTransaksi() > 0) {
                transaksiDao.simpanInsightPadaTransaksi(terbaru.getIdTransaksi(), hasil);
            }
        }
    }

    public List<AturanInsight> getDaftarAturan() {
        return daftarAturan;
    }
}
