package com.kelompok4.umkm.analisis;

import com.kelompok4.umkm.enums.JenisInsight;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Aturan peringatan apabila total pengeluaran pada periode analisis melebihi total pemasukan.
 */
public class AturanPengeluaranMelebihiPemasukan implements AturanInsight {

    @Override
    public boolean cek(HasilAnalisis h) {
        return h != null && h.pengeluaranLebihBesar();
    }

    @Override
    public String buatPesan(HasilAnalisis h) {
        if (!cek(h)) {
            return "Arus kas periode ini dalam kondisi surplus atau seimbang.";
        }
        NumberFormat nf = NumberFormat.getInstance(new Locale("id", "ID"));
        double defisit = h.getTotalPengeluaran() - h.getTotalPemasukan();
        return "Pengeluaran periode ini (Rp " + nf.format(Math.round(h.getTotalPengeluaran()))
                + ") melebihi pemasukan (Rp " + nf.format(Math.round(h.getTotalPemasukan()))
                + ") dengan defisit Rp " + nf.format(Math.round(defisit)) + ".";
    }

    @Override
    public String buatRekomendasi(HasilAnalisis h) {
        if (!cek(h)) {
            return "";
        }
        return "Periksa pengeluaran terbesar di menu Keuangan, tunda biaya non-prioritas, dan dorong penjualan menu utama.";
    }

    @Override
    public JenisInsight getJenis() {
        return JenisInsight.PENGELUARAN_MELEBIHI_PEMASUKAN;
    }

    @Override
    public boolean isPeringatan() {
        return true;
    }
}
