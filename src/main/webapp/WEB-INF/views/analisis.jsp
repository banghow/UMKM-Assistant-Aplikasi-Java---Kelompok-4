<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<div class="page-head">
    <div>
        <h1>Analisis Data &amp; Asisten Usaha</h1>
        <p class="page-sub">Evaluasi performa penjualan, arus kas, dan status ketersediaan stok pada periode pilihan.</p>
    </div>
    <form method="post" action="${pageContext.request.contextPath}/analisis" class="d-inline">
        <input type="hidden" name="tanggalAwal" value="${tanggalAwal}">
        <input type="hidden" name="tanggalAkhir" value="${tanggalAkhir}">
        <button type="submit" class="btn btn-brand">Simpan Peringatan ke Transaksi Terbaru</button>
    </form>
</div>

<div class="panel mb-3">
    <form method="get" action="${pageContext.request.contextPath}/analisis" class="row g-2 align-items-end">
        <div class="col-6 col-md-4">
            <label class="form-label" for="anAwal">Dari Tanggal</label>
            <input type="date" id="anAwal" name="tanggalAwal" value="${tanggalAwal}" class="form-control">
        </div>
        <div class="col-6 col-md-4">
            <label class="form-label" for="anAkhir">Sampai Tanggal</label>
            <input type="date" id="anAkhir" name="tanggalAkhir" value="${tanggalAkhir}" class="form-control">
        </div>
        <div class="col-12 col-md-4 d-flex gap-2">
            <button type="submit" class="btn btn-brand flex-fill">Jalankan Analisis</button>
        </div>
        <div class="col-12 small text-muted mt-2">
            Periode pembanding otomatis: <strong class="text-secondary-ink"><c:out value="${periodeLalu.tanggalAwal}"/> s/d <c:out value="${periodeLalu.tanggalAkhir}"/></strong>
        </div>
    </form>
</div>

<div class="row g-3 mb-4">
    <div class="col-6 col-lg-3">
        <div class="stat-card accent">
            <div class="stat-card-label">Omzet Periode Ini</div>
            <div class="stat-card-value sm"><c:out value="${u:rp(hasil.penjualanPeriodeIni)}"/></div>
            <div class="stat-card-sub">Periode lalu: <c:out value="${u:rp(hasil.penjualanPeriodeLalu)}"/></div>
        </div>
    </div>
    <div class="col-6 col-lg-3">
        <div class="stat-card">
            <div class="stat-card-label">Tren Penjualan</div>
            <div class="stat-card-value sm">
                <c:choose>
                    <c:when test="${hasil.perubahanPenjualan != null}">
                        <c:out value="${u:qty(hasil.perubahanPenjualan)}"/>%
                    </c:when>
                    <c:otherwise>Data Awal</c:otherwise>
                </c:choose>
            </div>
            <div class="stat-card-sub">Perbandingan terhadap periode lalu</div>
        </div>
    </div>
    <div class="col-6 col-lg-3">
        <div class="stat-card">
            <div class="stat-card-label">Menu Terlaris</div>
            <div class="stat-card-value sm">
                <c:choose>
                    <c:when test="${hasil.produkTerlaris != null}">
                        <c:out value="${hasil.produkTerlaris.namaProduk}"/>
                    </c:when>
                    <c:otherwise>-</c:otherwise>
                </c:choose>
            </div>
            <c:if test="${hasil.produkTerlaris != null}">
                <div class="stat-card-sub"><c:out value="${hasil.produkTerlaris.jumlahTerjual}"/> porsi terjual</div>
            </c:if>
        </div>
    </div>
    <div class="col-6 col-lg-3">
        <div class="stat-card">
            <div class="stat-card-label">Arus Kas Periode</div>
            <div class="stat-card-value sm" style="color: ${hasil.selisihKas >= 0 ? 'var(--ok-text)' : 'var(--bad-text)'};">
                <c:out value="${u:rp(hasil.selisihKas)}"/>
            </div>
            <div class="stat-card-sub">Masuk <c:out value="${u:rp(hasil.totalPemasukan)}"/> • Keluar <c:out value="${u:rp(hasil.totalPengeluaran)}"/></div>
        </div>
    </div>
</div>

<div class="panel mb-4">
    <h2 class="mb-3">Ringkasan Rekomendasi Asisten Usaha</h2>
    <div class="assistant-note ${ringkasanInsight.peringatan ? 'warn' : 'ok'} mb-3">
        <div class="assistant-note-head">
            <span class="assistant-note-title">Prioritas Utama: <c:out value="${ringkasanInsight.jenisInsight != null ? ringkasanInsight.jenisInsight.label : 'Kondisi Usaha Stabil'}"/></span>
            <t:flag icon="${ringkasanInsight.peringatan ? 'warn' : 'check'}"
                    tone="${ringkasanInsight.peringatan ? 'warn' : 'ok'}"
                    text="${ringkasanInsight.peringatan ? 'Peringatan Tersimpan' : 'Catatan Normal'}"/>
        </div>
        <p class="assistant-note-msg"><c:out value="${ringkasanInsight.pesanInsight}"/></p>
        <c:if test="${not empty ringkasanInsight.rekomendasi}">
            <p class="assistant-note-advice"><strong>Rekomendasi:</strong> <c:out value="${ringkasanInsight.rekomendasi}"/></p>
        </c:if>
    </div>

    <div class="row g-3">
        <c:forEach var="ins" items="${kartuInsight}">
            <div class="col-12 col-md-6">
                <div class="assistant-note ${ins.peringatan ? 'warn' : 'ok'}">
                    <div class="assistant-note-head">
                        <span class="assistant-note-title"><c:out value="${ins.jenisInsight.label}"/></span>
                        <t:flag icon="${ins.peringatan ? 'warn' : 'trend'}"
                                tone="${ins.peringatan ? 'warn' : 'ok'}"
                                text="${ins.peringatan ? 'Perlu Tindakan' : 'Info Bisnis'}"/>
                    </div>
                    <p class="assistant-note-msg"><c:out value="${ins.pesanInsight}"/></p>
                    <p class="assistant-note-advice"><strong>Saran:</strong> <c:out value="${ins.rekomendasi}"/></p>
                </div>
            </div>
        </c:forEach>
    </div>
</div>

<div class="panel table-responsive">
    <h2 class="p-3 pb-2 mb-0">Hasil Evaluasi Aturan Bisnis</h2>
    <table class="table align-middle mb-0">
        <thead>
        <tr>
            <th>Aspek Evaluasi</th>
            <th>Kategori</th>
            <th>Status Pemeriksaan</th>
            <th>Ringkasan Hasil</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="aturan" items="${semuaAturan}">
            <c:set var="terpenuhi" value="${aturan.cek(hasil)}"/>
            <tr>
                <td><strong><c:out value="${aturan.jenis.label}"/></strong></td>
                <td>
                    <t:flag icon="${aturan.peringatan ? 'warn' : 'info'}"
                            tone="${aturan.peringatan ? 'warn' : 'ok'}"
                            text="${aturan.peringatan ? 'Peringatan' : 'Informasional'}"/>
                </td>
                <td>
                    <t:flag icon="${terpenuhi ? 'check' : 'pause'}"
                            tone="${terpenuhi ? 'ok' : 'muted'}"
                            text="${terpenuhi ? 'Terpenuhi' : 'Normal / Aman'}"/>
                </td>
                <td class="small"><c:out value="${aturan.buatPesan(hasil)}"/></td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
