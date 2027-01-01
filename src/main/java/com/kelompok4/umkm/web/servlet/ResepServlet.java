package com.kelompok4.umkm.web.servlet;

import com.kelompok4.umkm.bahan.BahanBaku;
import com.kelompok4.umkm.bahan.BahanManager;
import com.kelompok4.umkm.bahan.Resep;
import com.kelompok4.umkm.produk.Produk;
import com.kelompok4.umkm.produk.ProdukManager;
import com.kelompok4.umkm.web.util.WebHelper;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Controller Atur Resep Produk (khusus Owner - Fitur 3).
 */
@WebServlet("/resep")
public class ResepServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        ProdukManager produkManager = new ProdukManager();
        BahanManager bahanManager = new BahanManager();

        List<Produk> daftarProduk = produkManager.ambilSemua();
        List<BahanBaku> daftarBahanAktif = bahanManager.getBahanAktif();
        List<Resep> semuaResep = bahanManager.ambilSemuaResep();

        int idProdukTerpilih = WebHelper.parseInt(request.getParameter("idProduk"), 0);
        if (idProdukTerpilih == 0 && !daftarProduk.isEmpty()) {
            idProdukTerpilih = daftarProduk.get(0).getIdProduk();
        }
        Resep resepTerpilih = idProdukTerpilih > 0 ? bahanManager.getResep(idProdukTerpilih) : null;

        request.setAttribute("activeNav", "Resep");
        request.setAttribute("daftarProduk", daftarProduk);
        request.setAttribute("daftarBahanAktif", daftarBahanAktif);
        request.setAttribute("semuaResep", semuaResep);
        request.setAttribute("idProdukTerpilih", idProdukTerpilih);
        request.setAttribute("resepTerpilih", resepTerpilih);
        request.getRequestDispatcher("/WEB-INF/views/resep.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        int idProduk = WebHelper.parseInt(request.getParameter("idProduk"), 0);
        ProdukManager produkManager = new ProdukManager();
        BahanManager bahanManager = new BahanManager();

        Produk produk = produkManager.cariById(idProduk);
        if (produk == null) {
            WebHelper.setFlashError(request, "Produk tidak ditemukan.");
            response.sendRedirect(request.getContextPath() + "/resep");
            return;
        }

        String[] idBahanArr = request.getParameterValues("idBahan");
        String[] takaranArr = request.getParameterValues("jumlahPerPorsi");

        if (idBahanArr == null || takaranArr == null || idBahanArr.length == 0) {
            WebHelper.setFlashError(request, "Tambahkan minimal satu bahan baku ke dalam resep.");
            response.sendRedirect(request.getContextPath() + "/resep?idProduk=" + idProduk);
            return;
        }

        Resep resep = new Resep(produk);
        for (int i = 0; i < idBahanArr.length; i++) {
            int idB = WebHelper.parseInt(idBahanArr[i], 0);
            double takaran = i < takaranArr.length ? WebHelper.parseDouble(takaranArr[i], 0) : 0;
            if (idB <= 0 && takaran <= 0) {
                continue;
            }
            BahanBaku bahan = bahanManager.cariById(idB);
            if (bahan == null || !bahan.bolehDipakaiResep()) {
                WebHelper.setFlashError(request, "Bahan baku tidak valid atau berstatus Nonaktif.");
                response.sendRedirect(request.getContextPath() + "/resep?idProduk=" + idProduk);
                return;
            }
            if (takaran <= 0) {
                WebHelper.setFlashError(request, "Takaran per porsi untuk '" + bahan.getNamaBahan() + "' harus lebih dari 0.");
                response.sendRedirect(request.getContextPath() + "/resep?idProduk=" + idProduk);
                return;
            }
            if (!resep.tambahBahan(bahan, takaran)) {
                WebHelper.setFlashError(request, "Bahan baku '" + bahan.getNamaBahan() + "' tidak boleh dipilih ganda dalam satu resep.");
                response.sendRedirect(request.getContextPath() + "/resep?idProduk=" + idProduk);
                return;
            }
        }

        String hasil = bahanManager.simpanResep(resep);
        WebHelper.setFlashHasil(request, hasil);
        response.sendRedirect(request.getContextPath() + "/resep?idProduk=" + idProduk);
    }
}
