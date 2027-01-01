package com.kelompok4.umkm.transaksi;

import com.kelompok4.umkm.enums.JenisMetode;
import com.kelompok4.umkm.enums.Status;

/**
 * Master metode pembayaran (Tunai, QRIS, Transfer Bank).
 */
public class MetodePembayaran {

    private int idMetode;
    private String namaMetode;
    private JenisMetode jenis;
    private String keterangan;
    private Status status;

    public MetodePembayaran() {
        this.status = Status.AKTIF;
    }

    public MetodePembayaran(int idMetode, String namaMetode, JenisMetode jenis, String keterangan, Status status) {
        this.idMetode = idMetode;
        this.namaMetode = namaMetode;
        this.jenis = jenis;
        this.keterangan = keterangan;
        this.status = status != null ? status : Status.AKTIF;
    }

    public boolean isAktif() {
        return this.status == Status.AKTIF;
    }

    public String getNamaMetode() {
        return namaMetode;
    }

    public int getIdMetode() {
        return idMetode;
    }

    public void setIdMetode(int idMetode) {
        this.idMetode = idMetode;
    }

    public void setNamaMetode(String namaMetode) {
        this.namaMetode = namaMetode;
    }

    public JenisMetode getJenis() {
        return jenis;
    }

    public void setJenis(JenisMetode jenis) {
        this.jenis = jenis;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }
}
