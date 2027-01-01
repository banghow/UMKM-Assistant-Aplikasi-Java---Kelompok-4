package com.kelompok4.umkm.akun;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;

/**
 * Representasi rentang tanggal inklusif untuk filter riwayat, laporan, dan analisis periode.
 */
public class Periode {

    private LocalDate tanggalAwal;
    private LocalDate tanggalAkhir;

    public Periode(LocalDate awal, LocalDate akhir) {
        this.tanggalAwal = awal;
        this.tanggalAkhir = akhir;
    }

    public boolean isValid() {
        return tanggalAwal != null && tanggalAkhir != null && !tanggalAwal.isAfter(tanggalAkhir);
    }

    public boolean berisi(LocalDateTime t) {
        if (!isValid() || t == null) {
            return false;
        }
        LocalDateTime mulai = tanggalAwal.atStartOfDay();
        LocalDateTime selesai = tanggalAkhir.atTime(LocalTime.MAX);
        return !t.isBefore(mulai) && !t.isAfter(selesai);
    }

    /**
     * Mengembalikan periode sebelumnya dengan durasi hari yang sama persis sebelum tanggalAwal.
     */
    public Periode periodeSebelumnya() {
        if (!isValid()) {
            return new Periode(null, null);
        }
        long durasiHari = ChronoUnit.DAYS.between(tanggalAwal, tanggalAkhir) + 1;
        LocalDate akhirLalu = tanggalAwal.minusDays(1);
        LocalDate awalLalu = akhirLalu.minusDays(durasiHari - 1);
        return new Periode(awalLalu, akhirLalu);
    }

    public static Periode bulanan(int bulan, int tahun) {
        if (bulan < 1 || bulan > 12 || tahun < 1900 || tahun > 9999) {
            return new Periode(null, null);
        }
        YearMonth ym = YearMonth.of(tahun, bulan);
        return new Periode(ym.atDay(1), ym.atEndOfMonth());
    }

    public static Periode tahunan(int tahun) {
        if (tahun < 1900 || tahun > 9999) {
            return new Periode(null, null);
        }
        return new Periode(LocalDate.of(tahun, 1, 1), LocalDate.of(tahun, 12, 31));
    }

    public LocalDate getTanggalAwal() {
        return tanggalAwal;
    }

    public LocalDate getTanggalAkhir() {
        return tanggalAkhir;
    }
}
