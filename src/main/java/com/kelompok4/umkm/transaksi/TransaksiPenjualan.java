package com.kelompok4.umkm.transaksi;

import com.kelompok4.umkm.enums.JenisTransaksi;
import com.kelompok4.umkm.enums.SumberTransaksi;
import com.kelompok4.umkm.produk.Produk;

import java.util.ArrayList;
import java.util.List;

/**
 * Transaksi penjualan dari kasir. Memiliki komposisi daftar DetailTransaksi
 * dan terkunci agar tidak diubah dari menu Keuangan.
 */
public class TransaksiPenjualan extends Transaksi {

    private final List<DetailTransaksi> detail;

    public TransaksiPenjualan() {
        super();
        this.jenis = JenisTransaksi.PEMASUKAN;
        this.kategori = "Penjualan";
        this.detail = new ArrayList<>();
    }

    /**
     * Menambahkan produk ke keranjang transaksi.
     * Satu produk hanya menempati satu baris sehingga pilihan ganda otomatis digabung.
     */
    public boolean tambahItem(Produk p, int jumlah) {
        if (p == null || !p.isAktif() || jumlah <= 0) {
            return false;
        }
        for (DetailTransaksi d : detail) {
            if (d.getProduk() != null && d.getProduk().getIdProduk() == p.getIdProduk()) {
                d.ubahJumlah(d.getJumlah() + jumlah);
                hitungTotal();
                return true;
            }
        }
        DetailTransaksi baru = new DetailTransaksi(0, p, jumlah, p.getHargaSatuan());
        detail.add(baru);
        hitungTotal();
        return true;
    }

    public void hapusItem(int idProduk) {
        detail.removeIf(d -> d.getProduk() != null && d.getProduk().getIdProduk() == idProduk);
        hitungTotal();
    }

    public double hitungTotal() {
        double sum = 0;
        for (DetailTransaksi d : detail) {
            sum += d.hitungSubtotal();
        }
        this.total = Math.round(sum * 100.0) / 100.0;
        return this.total;
    }

    public List<DetailTransaksi> getDetail() {
        return detail;
    }

    @Override
    public SumberTransaksi getSumber() {
        return SumberTransaksi.PENJUALAN;
    }

    @Override
    public boolean bolehDiubahLewatKeuangan() {
        return false;
    }

    @Override
    public String getRingkasan() {
        int jumlahItem = detail.size();
        String namaMetode = metode != null ? metode.getNamaMetode() : "-";
        return "Transaksi #" + idTransaksi + " (" + jumlahItem + " menu, " + namaMetode + ") = Rp " + Math.round(total);
    }
}
