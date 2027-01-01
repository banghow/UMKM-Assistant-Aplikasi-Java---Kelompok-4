<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<div class="page-head">
    <div>
        <h1>Atur Resep &amp; Takaran Menu</h1>
        <p class="page-sub">Tetapkan komposisi bahan baku per porsi agar penjualan di kasir memotong stok dapur secara presisi.</p>
    </div>
</div>

<div class="row g-3 align-items-start">
    <div class="col-12 col-lg-6">
        <div class="panel">
            <h2>Editor Resep Menu</h2>
            <form method="get" action="${pageContext.request.contextPath}/resep" class="mb-3">
                <label class="form-label" for="pilihProdukResep">Pilih Produk</label>
                <select id="pilihProdukResep" name="idProduk" class="form-select" onchange="this.form.submit()">
                    <c:forEach var="p" items="${daftarProduk}">
                        <option value="${p.idProduk}" ${p.idProduk == idProdukTerpilih ? 'selected' : ''}>
                            <c:out value="${p.namaProduk}"/> (<c:out value="${p.status.label}"/>)
                        </option>
                    </c:forEach>
                </select>
            </form>

            <form method="post" action="${pageContext.request.contextPath}/resep">
                <input type="hidden" name="idProduk" value="${idProdukTerpilih}">
                <div class="d-flex justify-content-between align-items-center mb-2">
                    <span class="form-label mb-0">Daftar Bahan &amp; Takaran Per Porsi</span>
                </div>
                <div id="daftarBarisResep" class="d-flex flex-column gap-2 mb-3">
                    <c:choose>
                        <c:when test="${resepTerpilih != null and not empty resepTerpilih.daftarBahan}">
                            <c:forEach var="ir" items="${resepTerpilih.daftarBahan}">
                                <div class="row g-2 align-items-center baris-resep">
                                    <div class="col-6 col-sm-7">
                                        <select name="idBahan" class="form-select" required>
                                            <c:forEach var="b" items="${daftarBahanAktif}">
                                                <option value="${b.idBahan}" ${b.idBahan == ir.bahan.idBahan ? 'selected' : ''}>
                                                    <c:out value="${b.namaBahan}"/> (<c:out value="${b.satuan}"/>)
                                                </option>
                                            </c:forEach>
                                        </select>
                                    </div>
                                    <div class="col-3">
                                        <input type="number" step="0.001" min="0.001" name="jumlahPerPorsi"
                                               class="form-control num" value="${ir.jumlahPerPorsi}" required>
                                    </div>
                                    <div class="col-3 col-sm-2 text-end">
                                        <button type="button" class="btn btn-sm btn-outline-danger w-100 btn-hapus-baris">Hapus</button>
                                    </div>
                                </div>
                            </c:forEach>
                        </c:when>
                        <c:otherwise>
                            <div class="row g-2 align-items-center baris-resep">
                                <div class="col-6 col-sm-7">
                                    <select name="idBahan" class="form-select" required>
                                        <c:forEach var="b" items="${daftarBahanAktif}">
                                            <option value="${b.idBahan}">
                                                <c:out value="${b.namaBahan}"/> (<c:out value="${b.satuan}"/>)
                                            </option>
                                        </c:forEach>
                                    </select>
                                </div>
                                <div class="col-3">
                                    <input type="number" step="0.001" min="0.001" name="jumlahPerPorsi"
                                           class="form-control num" placeholder="Takaran" required>
                                </div>
                                <div class="col-3 col-sm-2 text-end">
                                    <button type="button" class="btn btn-sm btn-outline-danger w-100 btn-hapus-baris">Hapus</button>
                                </div>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>

                <div class="d-flex flex-wrap gap-2 pt-2" style="border-top: 1px solid var(--border);">
                    <button type="button" id="btnTambahBarisResep" class="btn btn-outline-secondary">+ Tambah Bahan</button>
                    <button type="submit" class="btn btn-brand ms-auto">Simpan Resep</button>
                </div>
            </form>
        </div>
    </div>

    <div class="col-12 col-lg-6">
        <div class="panel">
            <h2>Resep Terdaftar (<c:out value="${not empty semuaResep ? semuaResep.size() : 0}"/>)</h2>
            <c:choose>
                <c:when test="${empty semuaResep}">
                    <div class="empty">Belum ada resep produk yang diatur.</div>
                </c:when>
                <c:otherwise>
                    <div class="d-flex flex-column gap-3">
                        <c:forEach var="r" items="${semuaResep}">
                            <div class="recipe-card">
                                <div class="recipe-card-head">
                                    <div class="d-flex align-items-center gap-3">
                                        <strong><c:out value="${r.produk.namaProduk}"/></strong>
                                        <t:flag icon="layers" tone="ok" text="${r.daftarBahan.size()} bahan"/>
                                    </div>
                                    <a href="${pageContext.request.contextPath}/resep?idProduk=${r.produk.idProduk}" class="btn btn-sm btn-outline-secondary">Edit Resep</a>
                                </div>
                                <ul class="small mb-0 ps-3 text-secondary-ink">
                                    <c:forEach var="ir" items="${r.daftarBahan}">
                                        <li class="mb-1">
                                            <c:out value="${ir.bahan.namaBahan}"/>:
                                            <strong class="num text-1"><c:out value="${u:qty(ir.jumlahPerPorsi)}"/> <c:out value="${ir.bahan.satuan}"/></strong> / <c:out value="${r.produk.satuan}"/>
                                        </li>
                                    </c:forEach>
                                </ul>
                            </div>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</div>

<template id="tplBarisResep">
    <div class="row g-2 align-items-center baris-resep">
        <div class="col-6 col-sm-7">
            <select name="idBahan" class="form-select" required>
                <c:forEach var="b" items="${daftarBahanAktif}">
                    <option value="${b.idBahan}">
                        <c:out value="${b.namaBahan}"/> (<c:out value="${b.satuan}"/>)
                    </option>
                </c:forEach>
            </select>
        </div>
        <div class="col-3">
            <input type="number" step="0.001" min="0.001" name="jumlahPerPorsi" class="form-control num" placeholder="Takaran" required>
        </div>
        <div class="col-3 col-sm-2 text-end">
            <button type="button" class="btn btn-sm btn-outline-danger w-100 btn-hapus-baris">Hapus</button>
        </div>
    </div>
</template>

<script>
    document.addEventListener('DOMContentLoaded', function () {
        var container = document.getElementById('daftarBarisResep');
        var tpl = document.getElementById('tplBarisResep');

        function pasangHapus(row) {
            var btn = row.querySelector('.btn-hapus-baris');
            if (btn) {
                btn.addEventListener('click', function () {
                    if (container.querySelectorAll('.baris-resep').length > 1) {
                        row.remove();
                    }
                });
            }
        }

        container.querySelectorAll('.baris-resep').forEach(pasangHapus);

        document.getElementById('btnTambahBarisResep').addEventListener('click', function () {
            var node = tpl.content.cloneNode(true);
            var row = node.querySelector('.baris-resep');
            pasangHapus(row);
            container.appendChild(node);
        });
    });
</script>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
