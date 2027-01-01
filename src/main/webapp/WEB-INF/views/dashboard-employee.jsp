<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<div class="page-head">
    <div>
        <h1><c:out value="${dashEmployee.judul}"/></h1>
        <p class="page-sub">
            Halo <c:out value="${penggunaAktif.namaLengkap}"/> • Pantau kesiapan menu &amp; bahan dapur sebelum melayani pelanggan.
        </p>
    </div>
    <div class="d-flex flex-wrap gap-2">
        <a href="${pageContext.request.contextPath}/kasir" class="btn btn-brand">+ Mulai Transaksi Kasir</a>
        <a href="${pageContext.request.contextPath}/bahan" class="btn btn-outline-secondary">Catat Pembelian Bahan</a>
    </div>
</div>

<div class="row g-3 mb-4">
    <div class="col-12 col-md-4">
        <div class="stat-card accent">
            <div class="stat-card-label">Transaksi Penjualan Hari Ini</div>
            <div class="stat-card-value"><c:out value="${dashEmployee.jumlahTransaksiHariIni}"/> transaksi</div>
            <div class="stat-card-sub">Siap melayani pelanggan di meja kasir</div>
        </div>
    </div>
    <div class="col-6 col-md-4">
        <div class="stat-card">
            <div class="stat-card-label">Produk Perlu Restock</div>
            <div class="stat-card-value sm"><c:out value="${dashEmployee.produkStokMenipis.size()}"/> produk</div>
            <div class="stat-card-sub">Stok habis atau mendekati batas minimum</div>
        </div>
    </div>
    <div class="col-6 col-md-4">
        <div class="stat-card">
            <div class="stat-card-label">Bahan Dapur Perlu Restock</div>
            <div class="stat-card-value sm"><c:out value="${dashEmployee.bahanStokMenipis.size()}"/> bahan</div>
            <div class="stat-card-sub">Segera catat pembelian saat bahan tiba</div>
        </div>
    </div>
</div>

<div class="row g-3">
    <div class="col-12 col-lg-6">
        <div class="panel table-responsive h-100">
            <div class="d-flex justify-content-between align-items-center p-3" style="border-bottom: 1px solid var(--border);">
                <h2 class="mb-0">Produk Stok Menipis / Habis</h2>
                <a href="${pageContext.request.contextPath}/produk" class="small fw-semibold text-decoration-none" style="color: var(--accent-strong);">Kelola Produk &rarr;</a>
            </div>
            <c:choose>
                <c:when test="${empty dashEmployee.produkStokMenipis}">
                    <div class="empty">Semua stok menu produk aktif dalam kondisi aman.</div>
                </c:when>
                <c:otherwise>
                    <table class="table mb-0">
                        <thead>
                        <tr>
                            <th>Produk</th>
                            <th>Stok / Batas Min</th>
                            <th>Kondisi</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="p" items="${dashEmployee.produkStokMenipis}">
                            <tr>
                                <td><strong><c:out value="${p.namaProduk}"/></strong></td>
                                <td class="num"><c:out value="${p.stokBulat}"/> / <c:out value="${p.batasMinimumBulat}"/> <c:out value="${p.satuan}"/></td>
                                <td>
                                    <t:flag icon="${p.kondisiStok.label == 'Habis' ? 'bad' : 'warn'}"
                                            tone="${p.kondisiStok.label == 'Habis' ? 'bad' : 'warn'}"
                                            text="${p.kondisiStok.label}"/>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </c:otherwise>
            </c:choose>
        </div>
    </div>

    <div class="col-12 col-lg-6">
        <div class="panel table-responsive h-100">
            <div class="d-flex justify-content-between align-items-center p-3" style="border-bottom: 1px solid var(--border);">
                <h2 class="mb-0">Bahan Baku Menipis / Habis</h2>
                <a href="${pageContext.request.contextPath}/bahan" class="small fw-semibold text-decoration-none" style="color: var(--accent-strong);">Belanja Bahan &rarr;</a>
            </div>
            <c:choose>
                <c:when test="${empty dashEmployee.bahanStokMenipis}">
                    <div class="empty">Semua stok bahan baku aktif dalam kondisi aman.</div>
                </c:when>
                <c:otherwise>
                    <table class="table mb-0">
                        <thead>
                        <tr>
                            <th>Bahan Baku</th>
                            <th>Stok / Batas Min</th>
                            <th>Kondisi</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="b" items="${dashEmployee.bahanStokMenipis}">
                            <tr>
                                <td><strong><c:out value="${b.namaBahan}"/></strong></td>
                                <td class="num"><c:out value="${u:qty(b.stok)}"/> / <c:out value="${u:qty(b.batasMinimum)}"/> <c:out value="${b.satuan}"/></td>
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
    </div>
</div>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
