<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<div class="page-head">
    <div>
        <h1>Kasir Penjualan (POS)</h1>
        <p class="page-sub">Pilih menu untuk memasukkan pesanan ke nota. Stok produk dan takaran bahan baku dicek otomatis saat pembayaran.</p>
    </div>
    <a href="${pageContext.request.contextPath}/transaksi" class="btn btn-outline-secondary">Riwayat Transaksi</a>
</div>

<div class="row g-3 align-items-start">
    <!-- Etalase Menu Produk (Kiri) -->
    <div class="col-12 col-lg-7 col-xl-8">
        <div class="panel">
            <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
                <div style="flex: 1; min-width: 220px;">
                    <input id="kasirSearch" type="search" class="form-control"
                           placeholder="Cari menu Pisang Ijo, topping, atau minuman...">
                </div>
                <div class="filter-pills">
                    <button type="button" class="filter-pill-btn active" data-stok-filter="semua">Semua (<c:out value="${produkAktif.size()}"/>)</button>
                    <button type="button" class="filter-pill-btn" data-stok-filter="tersedia">Siap Jual</button>
                    <button type="button" class="filter-pill-btn" data-stok-filter="menipis">Stok Menipis</button>
                </div>
            </div>

            <c:choose>
                <c:when test="${empty produkAktif}">
                    <div class="empty">Belum ada produk aktif yang tersedia untuk dijual.</div>
                </c:when>
                <c:otherwise>
                    <div class="pos-grid">
                        <c:forEach var="p" items="${produkAktif}">
                            <div class="pos-item-card ${p.stokBulat <= 0 ? 'sold-out' : ''}"
                                 data-name="<c:out value='${p.namaProduk}'/>"
                                 data-kondisi="<c:out value='${p.kondisiStok.label}'/>">
                                <div>
                                    <div class="pos-item-top mb-2">
                                        <span class="pos-item-badge"><c:out value="${fn:toUpperCase(fn:substring(p.namaProduk, 0, 2))}"/></span>
                                        <t:flag icon="${p.kondisiStok.label == 'Habis' ? 'bad' : (p.kondisiStok.label == 'Menipis' ? 'warn' : 'box')}"
                                                tone="${p.kondisiStok.label == 'Habis' ? 'bad' : (p.kondisiStok.label == 'Menipis' ? 'warn' : 'ok')}"
                                                text="${p.stokBulat} ${p.satuan}"/>
                                    </div>
                                    <div class="pos-item-name"><c:out value="${p.namaProduk}"/></div>
                                    <div class="pos-item-price">
                                        <c:out value="${u:rp(p.hargaSatuan)}"/>
                                        <span class="pos-item-unit">/ <c:out value="${p.satuan}"/></span>
                                    </div>
                                </div>

                                <form method="post" action="${pageContext.request.contextPath}/kasir" class="d-flex align-items-center gap-2 pt-2" style="border-top: 1px solid var(--border);">
                                    <input type="hidden" name="aksi" value="tambahItem">
                                    <input type="hidden" name="idProduk" value="${p.idProduk}">
                                    <div class="qty-stepper">
                                        <button type="button" data-step="-1" ${p.stokBulat <= 0 ? 'disabled' : ''}>&minus;</button>
                                        <input type="number" name="jumlah" value="1" min="1" ${p.stokBulat <= 0 ? 'disabled' : ''}>
                                        <button type="button" data-step="1" ${p.stokBulat <= 0 ? 'disabled' : ''}>+</button>
                                    </div>
                                    <button type="submit" class="btn btn-sm btn-brand flex-fill" ${p.stokBulat <= 0 ? 'disabled' : ''}>
                                        ${p.stokBulat <= 0 ? 'Habis' : '+ Tambah'}
                                    </button>
                                </form>
                            </div>
                        </c:forEach>
                    </div>
                    <div id="kasirFilterEmpty" class="empty" style="display: none;">
                        Tidak ada menu yang cocok dengan kata kunci atau filter stok.
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>

    <!-- Nota Pesanan / Order Ticket (Kanan) -->
    <div class="col-12 col-lg-5 col-xl-4">
        <div class="panel ticket-panel">
            <div class="d-flex justify-content-between align-items-center pb-2 mb-3" style="border-bottom: 1px solid var(--border);">
                <div>
                    <h2 class="mb-0">Nota Pesanan</h2>
                    <span class="small text-muted">
                        <c:out value="${not empty keranjang.detail ? keranjang.detail.size() : 0}"/> item dipilih
                    </span>
                </div>
                <c:if test="${not empty keranjang.detail}">
                    <form method="post" action="${pageContext.request.contextPath}/kasir" class="d-inline">
                        <input type="hidden" name="aksi" value="kosongkan">
                        <button type="submit" class="btn btn-sm btn-outline-danger">Kosongkan</button>
                    </form>
                </c:if>
            </div>

            <c:choose>
                <c:when test="${empty keranjang.detail}">
                    <div class="empty py-4">
                        Nota masih kosong.<br>
                        <span class="small">Klik <strong>+ Tambah</strong> pada menu di sebelah kiri untuk memulai pesanan.</span>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="d-flex flex-column gap-2 mb-3" style="max-height: 310px; overflow-y: auto;">
                        <c:forEach var="d" items="${keranjang.detail}">
                            <div class="p-2 rounded-2" style="background: var(--surface-2); border: 1px solid var(--border);">
                                <div class="d-flex justify-content-between align-items-start gap-2 mb-2">
                                    <div>
                                        <div class="fw-bold small" style="font-size: .88rem;"><c:out value="${d.produk.namaProduk}"/></div>
                                        <div class="small text-muted num"><c:out value="${u:rp(d.hargaSatuan)}"/> / <c:out value="${d.produk.satuan}"/></div>
                                    </div>
                                    <form method="post" action="${pageContext.request.contextPath}/kasir" class="d-inline">
                                        <input type="hidden" name="aksi" value="hapusItem">
                                        <input type="hidden" name="idProduk" value="${d.produk.idProduk}">
                                        <button type="submit" class="btn btn-sm btn-outline-danger" title="Hapus item">&times;</button>
                                    </form>
                                </div>
                                <div class="d-flex justify-content-between align-items-center gap-2">
                                    <form method="post" action="${pageContext.request.contextPath}/kasir" class="d-flex align-items-center gap-1">
                                        <input type="hidden" name="aksi" value="ubahJumlah">
                                        <input type="hidden" name="idProduk" value="${d.produk.idProduk}">
                                        <div class="qty-stepper">
                                            <button type="button" data-step="-1">&minus;</button>
                                            <input type="number" name="jumlah" value="${d.jumlah}" min="1">
                                            <button type="button" data-step="1">+</button>
                                        </div>
                                        <button type="submit" class="btn btn-sm btn-outline-secondary">Update</button>
                                    </form>
                                    <strong class="num"><c:out value="${u:rp(d.subtotal)}"/></strong>
                                </div>
                            </div>
                        </c:forEach>
                    </div>

                    <div class="ticket-total-box mb-3">
                        <span class="fw-semibold text-secondary-ink">Total Tagihan</span>
                        <span id="totalTagihanVal" class="h4 mb-0 fw-bold num" style="color: var(--accent-strong);" data-total="${keranjang.total}">
                            <c:out value="${u:rp(keranjang.total)}"/>
                        </span>
                    </div>

                    <!-- Kalkulator Kembalian Cepat -->
                    <div class="mb-3 p-2 rounded-2" style="background: var(--surface-2); border: 1px solid var(--border);">
                        <div class="d-flex justify-content-between align-items-center mb-1">
                            <label class="form-label mb-0" for="uangDiterima">Hitung Kembalian (Opsional)</label>
                            <span id="kembalianTeks" class="fw-bold num text-secondary-ink">-</span>
                        </div>
                        <input type="number" id="uangDiterima" min="0" step="1000" class="form-control form-control-sm"
                               placeholder="Nominal uang diterima (mis. 50000)">
                        <div class="cash-chips">
                            <button type="button" class="cash-chip" data-nominal="pas">Uang Pas</button>
                            <button type="button" class="cash-chip" data-nominal="20000">Rp 20.000</button>
                            <button type="button" class="cash-chip" data-nominal="50000">Rp 50.000</button>
                            <button type="button" class="cash-chip" data-nominal="100000">Rp 100.000</button>
                        </div>
                    </div>

                    <form method="post" action="${pageContext.request.contextPath}/kasir">
                        <input type="hidden" name="aksi" value="simpan">
                        <div class="mb-3">
                            <label class="form-label" for="idMetodePembayaran">Metode Pembayaran</label>
                            <select id="idMetodePembayaran" name="idMetodePembayaran" class="form-select" required>
                                <c:forEach var="m" items="${metodeAktif}">
                                    <option value="${m.idMetode}"><c:out value="${m.namaMetode}"/> (<c:out value="${m.jenis.label}"/>)</option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="mb-3">
                            <label class="form-label" for="ketKasir">Catatan Pesanan (opsional)</label>
                            <input id="ketKasir" name="keterangan" maxlength="255" class="form-control"
                                   placeholder="Mis. Bungkus pisah kuah santan">
                        </div>
                        <button type="submit" class="btn btn-brand w-100 py-2">
                            Simpan Transaksi &amp; Cetak Struk
                        </button>
                    </form>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
