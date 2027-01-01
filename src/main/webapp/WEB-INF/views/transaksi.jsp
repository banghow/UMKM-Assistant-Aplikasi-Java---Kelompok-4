<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<div class="page-head">
    <div>
        <h1>Riwayat Transaksi Penjualan</h1>
        <p class="page-sub">Daftar transaksi kasir berdasarkan rentang tanggal. Pembatalan oleh Owner mengembalikan seluruh stok produk dan bahan.</p>
    </div>
    <a href="${pageContext.request.contextPath}/kasir" class="btn btn-brand">+ Transaksi Kasir Baru</a>
</div>

<div class="panel mb-3">
    <form method="get" action="${pageContext.request.contextPath}/transaksi" class="row g-2 align-items-end">
        <div class="col-6 col-md-4">
            <label class="form-label" for="tglAwalTrx">Dari Tanggal</label>
            <input type="date" id="tglAwalTrx" name="tanggalAwal" value="${tanggalAwal}" class="form-control">
        </div>
        <div class="col-6 col-md-4">
            <label class="form-label" for="tglAkhirTrx">Sampai Tanggal</label>
            <input type="date" id="tglAkhirTrx" name="tanggalAkhir" value="${tanggalAkhir}" class="form-control">
        </div>
        <div class="col-12 col-md-4 d-flex gap-2">
            <button type="submit" class="btn btn-brand flex-fill">Filter Periode</button>
            <a href="${pageContext.request.contextPath}/transaksi" class="btn btn-outline-secondary">Reset</a>
        </div>
    </form>
</div>

<div class="row g-3 mb-4">
    <div class="col-6">
        <div class="stat-card">
            <div class="stat-card-label">Jumlah Transaksi</div>
            <div class="stat-card-value sm"><c:out value="${riwayat.size()}"/> transaksi</div>
        </div>
    </div>
    <div class="col-6">
        <div class="stat-card accent">
            <div class="stat-card-label">Total Omzet Periode</div>
            <div class="stat-card-value sm"><c:out value="${u:rp(totalNilai)}"/></div>
        </div>
    </div>
</div>

<div class="d-flex flex-column gap-3">
    <c:choose>
        <c:when test="${empty riwayat}">
            <div class="panel empty">Belum ada transaksi penjualan pada rentang periode tersebut.</div>
        </c:when>
        <c:otherwise>
            <c:forEach var="t" items="${riwayat}">
                <div class="panel">
                    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 pb-2 mb-3"
                         style="border-bottom: 1px solid var(--border);">
                        <div class="d-flex flex-wrap align-items-center gap-3">
                            <t:flag icon="receipt" tone="ok" mono="true" text="TRX-${t.idTransaksi}"/>
                            <span class="small text-muted"><c:out value="${u:waktu(t.tanggal)}"/></span>
                            <t:flag icon="wallet" tone="off" text="${t.metode.namaMetode}"/>
                            <span class="small text-secondary-ink">Kasir: <strong><c:out value="${t.namaPengguna}"/></strong></span>
                        </div>
                        <div class="d-flex flex-wrap align-items-center gap-2">
                            <strong class="num" style="font-size: 1rem; color: var(--accent-strong);"><c:out value="${u:rp(t.total)}"/></strong>
                            <a href="${pageContext.request.contextPath}/transaksi?struk=${t.idTransaksi}"
                               class="btn btn-sm btn-outline-secondary">Lihat Struk</a>
                            <c:if test="${penggunaAktif.role.label == 'Owner'}">
                                <form method="post" action="${pageContext.request.contextPath}/transaksi" class="d-inline"
                                      onsubmit="return confirm('Batalkan transaksi TRX-${t.idTransaksi}? Seluruh stok produk dan bahan akan dikembalikan.');">
                                    <input type="hidden" name="aksi" value="hapus">
                                    <input type="hidden" name="idTransaksi" value="${t.idTransaksi}">
                                    <button type="submit" class="btn btn-sm btn-outline-danger">Batalkan</button>
                                </form>
                            </c:if>
                        </div>
                    </div>

                    <div class="table-responsive">
                        <table class="table table-sm mb-0">
                            <thead>
                            <tr>
                                <th>Produk</th>
                                <th>Harga Satuan</th>
                                <th>Jumlah</th>
                                <th class="text-end">Subtotal</th>
                                <c:if test="${penggunaAktif.role.label == 'Owner'}">
                                    <th style="width: 195px;">Koreksi Jumlah (Owner)</th>
                                </c:if>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="d" items="${t.detail}">
                                <tr>
                                    <td><strong><c:out value="${d.produk.namaProduk}"/></strong></td>
                                    <td class="num"><c:out value="${u:rp(d.hargaSatuan)}"/></td>
                                    <td class="num"><c:out value="${d.jumlah}"/> <c:out value="${d.produk.satuan}"/></td>
                                    <td class="text-end num"><strong><c:out value="${u:rp(d.subtotal)}"/></strong></td>
                                    <c:if test="${penggunaAktif.role.label == 'Owner'}">
                                        <td>
                                            <form method="post" action="${pageContext.request.contextPath}/transaksi" class="d-flex gap-1">
                                                <input type="hidden" name="aksi" value="ubah">
                                                <input type="hidden" name="idTransaksi" value="${t.idTransaksi}">
                                                <input type="hidden" name="idProduk" value="${d.produk.idProduk}">
                                                <input type="number" name="jumlahBaru" value="${d.jumlah}" min="1"
                                                       class="form-control form-control-sm" style="width:72px;">
                                                <button type="submit" class="btn btn-sm btn-outline-secondary">Ubah</button>
                                            </form>
                                        </td>
                                    </c:if>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>

                    <c:if test="${not empty t.keterangan or (t.insight != null and t.insight.peringatan)}">
                        <div class="mt-3 pt-2 d-flex flex-wrap justify-content-between align-items-center gap-2 small" style="border-top:1px solid var(--border);">
                            <c:if test="${not empty t.keterangan}">
                                <span class="text-muted">Catatan: <c:out value="${t.keterangan}"/></span>
                            </c:if>
                            <c:if test="${t.insight != null and t.insight.peringatan}">
                                <t:flag icon="warn" tone="warn" text="[${t.insight.jenisInsight.label}] ${t.insight.pesanInsight}"/>
                            </c:if>
                        </div>
                    </c:if>
                </div>
            </c:forEach>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
