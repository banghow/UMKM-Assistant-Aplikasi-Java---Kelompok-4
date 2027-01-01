package com.kelompok4.umkm.transaksi;

import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Representasi bukti/struk transaksi penjualan kasir.
 */
public class Struk {

    private static final DateTimeFormatter FMT_WAKTU = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    private final TransaksiPenjualan transaksi;
    private final String namaKasir;

    public Struk(TransaksiPenjualan transaksi, String namaKasir) {
        this.transaksi = transaksi;
        this.namaKasir = namaKasir != null ? namaKasir : "-";
    }

    public String cetak() {
        if (transaksi == null) {
            return "Data struk tidak tersedia.";
        }
        NumberFormat nf = NumberFormat.getInstance(new Locale("id", "ID"));
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("         PISANG IJO ROYO-ROYO           \n");
        sb.append("             UMKM Assistant             \n");
        sb.append("========================================\n");
        sb.append("No. Transaksi : TRX-").append(String.format("%06d", transaksi.getIdTransaksi())).append("\n");
        sb.append("Tanggal       : ").append(transaksi.getTanggal() != null ? transaksi.getTanggal().format(FMT_WAKTU) : "-").append("\n");
        sb.append("Kasir         : ").append(namaKasir).append("\n");
        sb.append("Metode Bayar  : ").append(transaksi.getMetode() != null ? transaksi.getMetode().getNamaMetode() : "-").append("\n");
        sb.append("----------------------------------------\n");
        for (DetailTransaksi d : transaksi.getDetail()) {
            String nama = d.getProduk() != null ? d.getProduk().getNamaProduk() : "Produk";
            sb.append(nama).append("\n");
            sb.append("  ").append(d.getJumlah()).append(" x Rp ")
                    .append(nf.format(Math.round(d.getHargaSatuan())))
                    .append(" = Rp ").append(nf.format(Math.round(d.getSubtotal()))).append("\n");
        }
        sb.append("----------------------------------------\n");
        sb.append("TOTAL         : Rp ").append(nf.format(Math.round(getTotal()))).append("\n");
        if (transaksi.getKeterangan() != null && !transaksi.getKeterangan().trim().isEmpty()) {
            sb.append("Catatan       : ").append(transaksi.getKeterangan()).append("\n");
        }
        sb.append("========================================\n");
        sb.append("     Terima kasih atas kunjungan Anda   \n");
        return sb.toString();
    }

    public double getTotal() {
        return transaksi != null ? transaksi.getTotal() : 0;
    }

    public TransaksiPenjualan getTransaksi() {
        return transaksi;
    }

    public String getNamaKasir() {
        return namaKasir;
    }
}
