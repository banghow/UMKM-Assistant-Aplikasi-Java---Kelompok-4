<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<div class="page-head no-print">
    <div>
        <h1>Bukti Pembayaran &amp; Struk</h1>
        <p class="page-sub">Transaksi penjualan telah tersimpan dan stok produk beserta bahan dapur otomatis disesuaikan.</p>
    </div>
    <div class="d-flex flex-wrap gap-2">
        <button type="button" onclick="window.print()" class="btn btn-brand">Cetak Struk</button>
        <a href="${pageContext.request.contextPath}/kasir" class="btn btn-outline-secondary">+ Transaksi Baru</a>
        <a href="${pageContext.request.contextPath}/transaksi" class="btn btn-outline-secondary">Riwayat Transaksi</a>
    </div>
</div>

<div class="receipt-paper mb-4">
    <div class="text-center pb-2 mb-3" style="border-bottom: 1px dashed #c8c8c8;">
        <div class="fw-bold" style="font-size: 1rem;">PISANG IJO ROYO-ROYO</div>
        <div class="small" style="color: #555;">Struk Resmi Penjualan Outlet</div>
    </div>
    <pre class="struk-box"><c:out value="${struk.cetak()}"/></pre>
</div>

<c:if test="${struk.transaksi.insight != null and struk.transaksi.insight.peringatan}">
    <div class="assistant-note warn no-print" style="max-width: 440px; margin: 0 auto;">
        <div class="assistant-note-head">
            <span class="assistant-note-title">Peringatan Asisten Usaha</span>
            <t:flag icon="warn" tone="warn" text="${struk.transaksi.insight.jenisInsight.label}"/>
        </div>
        <p class="assistant-note-msg"><c:out value="${struk.transaksi.insight.pesanInsight}"/></p>
        <c:if test="${not empty struk.transaksi.insight.rekomendasi}">
            <p class="assistant-note-advice"><strong>Saran:</strong> <c:out value="${struk.transaksi.insight.rekomendasi}"/></p>
        </c:if>
    </div>
</c:if>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
