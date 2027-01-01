<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<div class="page-head no-print">
    <div>
        <h1>Laporan Usaha</h1>
        <p class="page-sub">Rekapitulasi penjualan, pemasukan, pengeluaran, dan kondisi stok siap cetak atau ekspor CSV.</p>
    </div>
    <div class="d-flex flex-wrap gap-2">
        <a href="${pageContext.request.contextPath}/laporan?jenis=${jenisTerpilih}&tanggalAwal=${tanggalAwal}&tanggalAkhir=${tanggalAkhir}&format=csv"
           class="btn btn-outline-secondary">Ekspor CSV</a>
        <button type="button" onclick="window.print()" class="btn btn-brand">Cetak Laporan</button>
    </div>
</div>

<div class="panel mb-3 no-print">
    <form method="get" action="${pageContext.request.contextPath}/laporan" class="row g-2 align-items-end">
        <div class="col-12 col-md-4">
            <label class="form-label" for="jenisLaporan">Jenis Laporan</label>
            <select id="jenisLaporan" name="jenis" class="form-select">
                <c:forEach var="j" items="${jenisDiizinkan}">
                    <option value="${j.label}" ${jenisTerpilih == j.label ? 'selected' : ''}>
                        Laporan <c:out value="${j.label}"/>
                    </option>
                </c:forEach>
            </select>
        </div>
        <div class="col-6 col-md-3">
            <label class="form-label" for="lapAwal">Dari Tanggal</label>
            <input type="date" id="lapAwal" name="tanggalAwal" value="${tanggalAwal}" class="form-control">
        </div>
        <div class="col-6 col-md-3">
            <label class="form-label" for="lapAkhir">Sampai Tanggal</label>
            <input type="date" id="lapAkhir" name="tanggalAkhir" value="${tanggalAkhir}" class="form-control">
        </div>
        <div class="col-12 col-md-2">
            <button type="submit" class="btn btn-brand w-100">Tampilkan</button>
        </div>
    </form>
</div>

<div class="row g-3 mb-4">
    <div class="col-12 col-md-4">
        <div class="stat-card">
            <div class="stat-card-label">Judul &amp; Periode</div>
            <div class="stat-card-value sm"><c:out value="${laporan.judul}"/></div>
            <div class="stat-card-sub"><c:out value="${tanggalAwal}"/> s/d <c:out value="${tanggalAkhir}"/></div>
        </div>
    </div>
    <div class="col-6 col-md-4">
        <div class="stat-card">
            <div class="stat-card-label">Jumlah Baris Data</div>
            <div class="stat-card-value sm"><c:out value="${laporan.baris.size()}"/> baris</div>
        </div>
    </div>
    <div class="col-6 col-md-4">
        <div class="stat-card accent">
            <div class="stat-card-label">${jenisTerpilih == 'Stok' ? 'Total Item Tercatat' : 'Total Nilai Laporan'}</div>
            <div class="stat-card-value sm">
                <c:choose>
                    <c:when test="${jenisTerpilih == 'Stok'}">
                        <c:out value="${u:qty(laporan.totalLaporan)}"/> item
                    </c:when>
                    <c:otherwise>
                        <c:out value="${u:rp(laporan.totalLaporan)}"/>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</div>

<div class="panel table-responsive">
    <table class="table align-middle mb-0">
        <thead>
        <tr>
            <th>#</th>
            <th>Label</th>
            <th>${jenisTerpilih == 'Stok' ? 'Stok Saat Ini' : 'Jumlah'}</th>
            <th>${jenisTerpilih == 'Stok' ? 'Batas Minimum' : 'Nilai (Rp)'}</th>
            <th>Keterangan</th>
        </tr>
        </thead>
        <tbody>
        <c:choose>
            <c:when test="${empty laporan.baris}">
                <tr><td colspan="5" class="empty">Tidak ada data untuk laporan pada periode ini.</td></tr>
            </c:when>
            <c:otherwise>
                <c:forEach var="b" items="${laporan.baris}" varStatus="st">
                    <tr>
                        <td class="num"><c:out value="${st.index + 1}"/></td>
                        <td><strong><c:out value="${b.label}"/></strong></td>
                        <td class="num">
                            <c:out value="${u:qty(b.jumlah)}"/>
                            <c:if test="${not empty b.satuan}"> <c:out value="${b.satuan}"/></c:if>
                        </td>
                        <td class="num">
                            <c:choose>
                                <c:when test="${jenisTerpilih == 'Stok'}">
                                    <c:out value="${u:qty(b.nilai)}"/> <c:out value="${b.satuan}"/>
                                </c:when>
                                <c:otherwise>
                                    <strong><c:out value="${u:rp(b.nilai)}"/></strong>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td class="small text-muted"><c:out value="${b.keterangan}"/></td>
                    </tr>
                </c:forEach>
            </c:otherwise>
        </c:choose>
        </tbody>
    </table>
</div>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
