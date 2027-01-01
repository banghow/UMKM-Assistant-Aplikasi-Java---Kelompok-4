package com.kelompok4.umkm.keuangan;

import com.kelompok4.umkm.akun.Pengguna;
import com.kelompok4.umkm.akun.Periode;
import com.kelompok4.umkm.transaksi.DetailTransaksi;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Laporan rekap penjualan (jumlah terjual dan subtotal nilai) dikelompokkan per produk.
 */
public class LaporanPenjualan extends Laporan {

    private final List<DetailTransaksi> daftarDetail;

    public LaporanPenjualan(Periode periode, Pengguna pembuat, List<DetailTransaksi> daftarDetail) {
        super(periode, pembuat);
        this.daftarDetail = daftarDetail != null ? daftarDetail : new ArrayList<>();
    }

    @Override
    protected List<BarisLaporan> ambilData() {
        Map<String, double[]> agregat = new LinkedHashMap<>();
        Map<String, String> satuanMap = new LinkedHashMap<>();

        for (DetailTransaksi d : daftarDetail) {
            String nama = d.getProduk() != null ? d.getProduk().getNamaProduk() : "Produk";
            String satuan = d.getProduk() != null ? d.getProduk().getSatuan() : "pcs";
            double[] nilai = agregat.getOrDefault(nama, new double[]{0, 0});
            nilai[0] += d.getJumlah();
            nilai[1] += d.getSubtotal();
            agregat.put(nama, nilai);
            satuanMap.put(nama, satuan);
        }

        List<BarisLaporan> hasil = new ArrayList<>();
        for (Map.Entry<String, double[]> entry : agregat.entrySet()) {
            String nama = entry.getKey();
            double qty = entry.getValue()[0];
            double subtotal = Math.round(entry.getValue()[1] * 100.0) / 100.0;
            hasil.add(new BarisLaporan(nama, qty, subtotal, satuanMap.get(nama), "Rekap penjualan produk"));
        }
        return hasil;
    }

    @Override
    public String getJudul() {
        return "Laporan Penjualan per Produk";
    }
}
