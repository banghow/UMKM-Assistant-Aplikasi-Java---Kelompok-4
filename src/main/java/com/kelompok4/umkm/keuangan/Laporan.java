package com.kelompok4.umkm.keuangan;

import com.kelompok4.umkm.akun.Pengguna;
import com.kelompok4.umkm.akun.Periode;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Kelas abstrak laporan dengan Template Method generate().
 * Setiap subclass cukup menyediakan ambilData() dan getJudul().
 */
public abstract class Laporan {

    protected Periode periode;
    protected Pengguna pembuat;
    protected List<BarisLaporan> baris;
    protected double totalLaporan;

    protected Laporan(Periode periode, Pengguna pembuat) {
        this.periode = periode;
        this.pembuat = pembuat;
        this.baris = new ArrayList<>();
    }

    /**
     * Pola Template Method: mengambil baris data lalu menghitung total laporan.
     */
    public final void generate() {
        List<BarisLaporan> hasil = ambilData();
        this.baris = hasil != null ? hasil : new ArrayList<>();
        this.totalLaporan = hitungTotal();
    }

    protected abstract List<BarisLaporan> ambilData();

    public abstract String getJudul();

    protected double hitungTotal() {
        double sum = 0;
        for (BarisLaporan b : baris) {
            sum += b.getNilai();
        }
        return Math.round(sum * 100.0) / 100.0;
    }

    public String cetak() {
        NumberFormat nf = NumberFormat.getInstance(new Locale("id", "ID"));
        StringBuilder sb = new StringBuilder();
        sb.append(getJudul()).append("\n");
        if (periode != null && periode.isValid()) {
            sb.append("Periode: ").append(periode.getTanggalAwal()).append(" s/d ").append(periode.getTanggalAkhir()).append("\n");
        }
        if (pembuat != null) {
            sb.append("Pembuat: ").append(pembuat.getNamaLengkap()).append(" (").append(pembuat.getRole().getLabel()).append(")\n");
        }
        sb.append("--------------------------------------------------\n");
        for (BarisLaporan b : baris) {
            sb.append("- ").append(b.getLabel())
                    .append(" | Jumlah: ").append(b.getJumlah())
                    .append(" | Nilai: Rp ").append(nf.format(Math.round(b.getNilai())))
                    .append("\n");
        }
        sb.append("--------------------------------------------------\n");
        sb.append("Total Laporan: ").append(nf.format(Math.round(totalLaporan))).append("\n");
        return sb.toString();
    }

    public List<BarisLaporan> getBaris() {
        return baris;
    }

    public Periode getPeriode() {
        return periode;
    }

    public Pengguna getPembuat() {
        return pembuat;
    }

    public double getTotalLaporan() {
        return totalLaporan;
    }
}
