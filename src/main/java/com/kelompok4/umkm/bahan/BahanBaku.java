package com.kelompok4.umkm.bahan;

import com.kelompok4.umkm.enums.JenisPerubahan;
import com.kelompok4.umkm.enums.Status;
import com.kelompok4.umkm.produk.ItemInventori;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entitas bahan baku produksi (mewarisi ItemInventori untuk manajemen stok desimal).
 */
public class BahanBaku extends ItemInventori {

    private int idBahan;
    private String namaBahan;
    private String satuan;

    public BahanBaku() {
        super();
    }

    public BahanBaku(int idBahan, String namaBahan, String satuan,
                     double stokAwal, double batasMinimum, int idPengguna) {
        super();
        this.idBahan = idBahan;
        this.namaBahan = namaBahan;
        this.satuan = satuan;
        this.stokAwal = round3(stokAwal);
        this.stok = round3(stokAwal);
        this.stokMasuk = 0;
        this.stokKeluar = 0;
        this.batasMinimum = round3(batasMinimum);
        this.status = Status.AKTIF;
        this.jenisPerubahan = JenisPerubahan.STOK_AWAL;
        this.jumlahPerubahan = round3(stokAwal);
        this.alasanPerubahan = "Input stok awal bahan baku";
        this.waktuPerubahan = LocalDateTime.now();
        this.diubahOleh = idPengguna;
    }

    @Override
    public String getNama() {
        return namaBahan;
    }

    @Override
    public String getSatuan() {
        return satuan;
    }

    public boolean catatPembelian(double jumlah, String ket, int idPengguna) {
        if (jumlah <= 0) {
            return false;
        }
        tambahStok(jumlah, JenisPerubahan.PEMBELIAN, idPengguna);
        this.alasanPerubahan = (ket != null && !ket.trim().isEmpty())
                ? ket.trim()
                : "Pembelian bahan baku";
        return true;
    }

    public boolean bolehDipakaiResep() {
        return isAktif();
    }

    public int getIdBahan() {
        return idBahan;
    }

    public void setIdBahan(int idBahan) {
        this.idBahan = idBahan;
    }

    public String getNamaBahan() {
        return namaBahan;
    }

    public void setNamaBahan(String namaBahan) {
        this.namaBahan = namaBahan;
    }

    public void setSatuan(String satuan) {
        this.satuan = satuan;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof BahanBaku)) {
            return false;
        }
        BahanBaku other = (BahanBaku) obj;
        return this.idBahan == other.idBahan;
    }

    @Override
    public int hashCode() {
        return Objects.hash(idBahan);
    }
}
