<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<div class="page-head">
    <div>
        <h1><c:out value="${dashOwner.judul}"/></h1>
        <p class="page-sub">
            Ringkasan performa outlet hari ini &amp; bulan berjalan • Pembaruan <c:out value="${u:waktu(dashOwner.tanggalBuat)}"/>
        </p>
    </div>
    <div class="d-flex flex-wrap gap-2">
        <a href="${pageContext.request.contextPath}/kasir" class="btn btn-brand">+ Buka Kasir</a>
        <a href="${pageContext.request.contextPath}/keuangan" class="btn btn-outline-secondary">Catat Keuangan</a>
        <a href="${pageContext.request.contextPath}/analisis" class="btn btn-outline-secondary">Detail Analisis</a>
    </div>
</div>

<!-- KPI Utama (4 Kolom) -->
<div class="row g-3 mb-4">
    <div class="col-12 col-sm-6 col-xl-3">
        <div class="stat-card accent">
            <div class="stat-card-label">Omzet Hari Ini</div>
            <div class="stat-card-value"><c:out value="${u:rp(dashOwner.omzetHariIni)}"/></div>
            <div class="stat-card-sub"><c:out value="${dashOwner.jumlahTransaksiHariIni}"/> transaksi tercatat hari ini</div>
        </div>
    </div>
    <div class="col-12 col-sm-6 col-xl-3">
        <div class="stat-card">
            <div class="stat-card-label">Omzet Bulan Ini</div>
            <div class="stat-card-value sm"><c:out value="${u:rp(dashOwner.omzetBulan)}"/></div>
            <div class="stat-card-sub"><c:out value="${dashOwner.jumlahTransaksiBulan}"/> transaksi penjualan bulan ini</div>
        </div>
    </div>
    <div class="col-12 col-sm-6 col-xl-3">
        <div class="stat-card">
            <div class="stat-card-label">Selisih Arus Kas Bulan Ini</div>
            <div class="stat-card-value sm" style="color: ${dashOwner.selisihKasBulan >= 0 ? 'var(--ok-text)' : 'var(--bad-text)'};">
                <c:out value="${u:rp(dashOwner.selisihKasBulan)}"/>
            </div>
            <div class="stat-card-sub">
                Masuk <c:out value="${u:rp(dashOwner.totalPemasukanBulan)}"/> • Keluar <c:out value="${u:rp(dashOwner.totalPengeluaranBulan)}"/>
            </div>
        </div>
    </div>
    <div class="col-12 col-sm-6 col-xl-3">
        <div class="stat-card">
            <div class="stat-card-label">Item Perlu Restock</div>
            <div class="stat-card-value sm">
                <c:out value="${dashOwner.jumlahProdukMenipis}"/> produk, <c:out value="${dashOwner.jumlahBahanMenipis}"/> bahan
            </div>
            <div class="stat-card-sub">Stok habis atau mencapai batas minimum</div>
        </div>
    </div>
</div>

<!-- Baris Utama Asimetris: Top Produk + Asisten Usaha -->
<div class="row g-3 mb-4">
    <div class="col-12 col-lg-7">
        <div class="panel h-100">
            <div class="d-flex justify-content-between align-items-center mb-3">
                <div>
                    <h2 class="mb-0">5 Menu Terlaris Bulan Ini</h2>
                    <span class="small text-muted">Porsi terjual berdasarkan transaksi kasir bulan berjalan</span>
                </div>
                <a href="${pageContext.request.contextPath}/laporan?jenis=Transaksi" class="small fw-semibold text-decoration-none" style="color: var(--accent-strong);">
                    Lihat Laporan &rarr;
                </a>
            </div>
            <c:choose>
                <c:when test="${empty dashOwner.produkTerlarisBulan}">
                    <div class="empty">Belum ada transaksi penjualan pada bulan ini. Mulai transaksi di menu Kasir untuk melihat peringkat menu.</div>
                </c:when>
                <c:otherwise>
                    <c:set var="maxTerjual" value="${dashOwner.produkTerlarisBulan[0].jumlahTerjual}"/>
                    <div class="d-flex flex-column gap-3">
                        <c:forEach var="pt" items="${dashOwner.produkTerlarisBulan}" varStatus="st">
                            <div>
                                <div class="d-flex justify-content-between align-items-center gap-2">
                                    <div class="d-flex align-items-center gap-2">
                                        <span class="rank-num ${st.index == 0 ? 'top' : ''}">
                                            <c:if test="${st.index == 0}">
                                                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><circle cx="12" cy="8" r="6"/><path d="M15.477 12.89L17 22l-5-3-5 3 1.523-9.11"/></svg>
                                            </c:if>
                                            0<c:out value="${st.index + 1}"/>
                                        </span>
                                        <strong class="small" style="font-size: .9rem;"><c:out value="${pt.namaProduk}"/></strong>
                                    </div>
                                    <span class="fw-bold num small"><c:out value="${pt.jumlahTerjual}"/> porsi</span>
                                </div>
                                <div class="rank-bar-track">
                                    <div class="rank-bar-fill" style="width: ${maxTerjual > 0 ? (pt.jumlahTerjual * 100) / maxTerjual : 0}%;"></div>
                                </div>
                            </div>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>

    <div class="col-12 col-lg-5">
        <div class="panel h-100">
            <div class="d-flex justify-content-between align-items-center mb-3">
                <div>
                    <h2 class="mb-0">Asisten &amp; Rekomendasi Toko</h2>
                    <span class="small text-muted">Ringkasan kondisi stok dan tren operasional</span>
                </div>
                <a href="${pageContext.request.contextPath}/analisis" class="small fw-semibold text-decoration-none" style="color: var(--accent-strong);">
                    Analisis &rarr;
                </a>
            </div>
            <c:choose>
                <c:when test="${empty dashOwner.daftarInsight}">
                    <div class="empty py-4">Belum ada rekomendasi aktif pada bulan ini.</div>
                </c:when>
                <c:otherwise>
                    <div class="d-flex flex-column gap-2">
                        <c:forEach var="ins" items="${dashOwner.daftarInsight}">
                            <div class="assistant-note ${ins.peringatan ? 'warn' : 'ok'}">
                                <div class="assistant-note-head">
                                    <span class="assistant-note-title">
                                        <c:out value="${ins.jenisInsight != null ? ins.jenisInsight.label : 'Catatan Operasional'}"/>
                                    </span>
                                    <t:flag icon="${ins.peringatan ? 'warn' : 'trend'}"
                                            tone="${ins.peringatan ? 'warn' : 'ok'}"
                                            text="${ins.peringatan ? 'Perlu Tindakan' : 'Catatan Bisnis'}"/>
                                </div>
                                <p class="assistant-note-msg"><c:out value="${ins.pesanInsight}"/></p>
                                <c:if test="${not empty ins.rekomendasi}">
                                    <p class="assistant-note-advice">
                                        <strong>Tindak lanjut:</strong> <c:out value="${ins.rekomendasi}"/>
                                    </p>
                                </c:if>
                            </div>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</div>

<!-- Daftar Stok Perlu Perhatian -->
<div class="panel table-responsive">
    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 p-3" style="border-bottom: 1px solid var(--border);">
        <div>
            <h2 class="mb-0">Daftar Stok Menipis &amp; Habis</h2>
            <span class="small text-muted">Produk jadi maupun bahan baku dapur yang perlu segera ditambah</span>
        </div>
        <div class="d-flex gap-2">
            <a href="${pageContext.request.contextPath}/produk" class="btn btn-sm btn-outline-secondary">Kelola Produk</a>
            <a href="${pageContext.request.contextPath}/bahan" class="btn btn-sm btn-brand">Belanja Bahan Baku</a>
        </div>
    </div>
    <c:choose>
        <c:when test="${empty dashOwner.daftarProdukMenipis and empty dashOwner.daftarBahanMenipis}">
            <div class="empty">Seluruh produk dan bahan baku aktif saat ini berada pada level aman.</div>
        </c:when>
        <c:otherwise>
            <table class="table mb-0">
                <thead>
                <tr>
                    <th>Nama Item</th>
                    <th>Kategori</th>
                    <th>Sisa Stok</th>
                    <th>Batas Minimum</th>
                    <th>Kondisi</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="p" items="${dashOwner.daftarProdukMenipis}">
                    <tr>
                        <td><strong><c:out value="${p.namaProduk}"/></strong></td>
                        <td><t:flag icon="tag" tone="off" text="Produk Jual"/></td>
                        <td class="num fw-semibold"><c:out value="${p.stokBulat}"/> <c:out value="${p.satuan}"/></td>
                        <td class="num text-muted"><c:out value="${p.batasMinimumBulat}"/> <c:out value="${p.satuan}"/></td>
                        <td>
                            <t:flag icon="${p.kondisiStok.label == 'Habis' ? 'bad' : 'warn'}"
                                    tone="${p.kondisiStok.label == 'Habis' ? 'bad' : 'warn'}"
                                    text="${p.kondisiStok.label}"/>
                        </td>
                    </tr>
                </c:forEach>
                <c:forEach var="b" items="${dashOwner.daftarBahanMenipis}">
                    <tr>
                        <td><strong><c:out value="${b.namaBahan}"/></strong></td>
                        <td><t:flag icon="box" tone="off" text="Bahan Baku"/></td>
                        <td class="num fw-semibold"><c:out value="${u:qty(b.stok)}"/> <c:out value="${b.satuan}"/></td>
                        <td class="num text-muted"><c:out value="${u:qty(b.batasMinimum)}"/> <c:out value="${b.satuan}"/></td>
                        <td>
                            <t:flag icon="${b.kondisiStok.label == 'Habis' ? 'bad' : 'warn'}"
                                    tone="${b.kondisiStok.label == 'Habis' ? 'bad' : 'warn'}"
                                    text="${b.kondisiStok.label}"/>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
