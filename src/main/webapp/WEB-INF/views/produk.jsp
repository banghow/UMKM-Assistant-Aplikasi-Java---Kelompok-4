<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<div class="page-head">
    <div>
        <h1>Produk &amp; Menu Jual</h1>
        <p class="page-sub">Kelola daftar menu Pisang Ijo Royo-Royo, harga jual, dan pemantauan stok harian.</p>
    </div>
    <c:if test="${penggunaAktif.role.label == 'Owner'}">
        <button type="button" class="btn btn-brand" data-bs-toggle="modal" data-bs-target="#modalTambahProduk">
            + Tambah Produk
        </button>
    </c:if>
</div>

<div class="panel mb-3">
    <form method="get" action="${pageContext.request.contextPath}/produk" class="row g-2 align-items-end">
        <div class="col-12 col-md-5">
            <label class="form-label" for="cariProduk">Cari Nama / Satuan Produk</label>
            <input id="cariProduk" name="q" class="form-control" value="<c:out value='${q}'/>" placeholder="Mis. Pisang Ijo, Keju, gelas...">
        </div>
        <div class="col-6 col-md-4">
            <label class="form-label" for="filterKondisi">Filter Kondisi Stok</label>
            <select id="filterKondisi" name="kondisi" class="form-select">
                <option value="">Semua Kondisi</option>
                <c:forEach var="k" items="${daftarKondisi}">
                    <option value="${k.label}" ${kondisiTerpilih == k.label ? 'selected' : ''}><c:out value="${k.label}"/></option>
                </c:forEach>
            </select>
        </div>
        <div class="col-6 col-md-3 d-flex gap-2">
            <button type="submit" class="btn btn-brand flex-fill">Terapkan</button>
            <a href="${pageContext.request.contextPath}/produk" class="btn btn-outline-secondary">Reset</a>
        </div>
    </form>
</div>

<div class="panel table-responsive">
    <table class="table align-middle mb-0">
        <thead>
        <tr>
            <th>Nama Produk</th>
            <th>Harga Jual</th>
            <th>Stok (Awal / Masuk / Keluar)</th>
            <th>Batas Min</th>
            <th>Kondisi</th>
            <th>Status</th>
            <th>Perubahan Terakhir</th>
            <th>Aksi</th>
        </tr>
        </thead>
        <tbody>
        <c:choose>
            <c:when test="${empty daftarProduk}">
                <tr><td colspan="8" class="empty">Tidak ada produk yang cocok dengan filter pencarian.</td></tr>
            </c:when>
            <c:otherwise>
                <c:forEach var="p" items="${daftarProduk}">
                    <tr>
                        <td>
                            <strong><c:out value="${p.namaProduk}"/></strong>
                            <div class="small text-muted">Satuan: <c:out value="${p.satuan}"/></div>
                        </td>
                        <td class="num fw-semibold"><c:out value="${u:rp(p.hargaSatuan)}"/></td>
                        <td class="num">
                            <strong><c:out value="${p.stokBulat}"/> <c:out value="${p.satuan}"/></strong>
                            <div class="small text-muted">
                                (<c:out value="${u:qty(p.stokAwal)}"/> / +<c:out value="${u:qty(p.stokMasuk)}"/> / -<c:out value="${u:qty(p.stokKeluar)}"/>)
                            </div>
                        </td>
                        <td class="num"><c:out value="${p.batasMinimumBulat}"/> <c:out value="${p.satuan}"/></td>
                        <td>
                            <c:choose>
                                <c:when test="${p.kondisiStok.label == 'Habis'}"><t:flag icon="bad" tone="bad" text="Habis"/></c:when>
                                <c:when test="${p.kondisiStok.label == 'Menipis'}"><t:flag icon="warn" tone="warn" text="Menipis"/></c:when>
                                <c:otherwise><t:flag icon="check" tone="ok" text="Aman"/></c:otherwise>
                            </c:choose>
                        </td>
                        <td>
                            <t:flag icon="${p.status.label == 'Aktif' ? 'check' : 'pause'}"
                                    tone="${p.status.label == 'Aktif' ? 'ok' : 'muted'}"
                                    text="${p.status.label}"/>
                        </td>
                        <td class="small">
                            <span class="fw-semibold"><c:out value="${p.jenisPerubahan.label}"/></span>
                            <c:if test="${not empty p.alasanPerubahan}">
                                <div class="text-muted"><c:out value="${p.alasanPerubahan}"/></div>
                            </c:if>
                        </td>
                        <td>
                            <div class="d-flex flex-wrap gap-1">
                                <button type="button" class="btn btn-sm btn-outline-secondary btn-sesuaikan-produk"
                                        data-id="${p.idProduk}"
                                        data-nama="<c:out value='${p.namaProduk}'/>"
                                        data-stok="${p.stokBulat}"
                                        data-satuan="<c:out value='${p.satuan}'/>">
                                    Sesuaikan Stok
                                </button>
                                <c:if test="${penggunaAktif.role.label == 'Owner'}">
                                    <button type="button" class="btn btn-sm btn-outline-secondary btn-ubah-produk"
                                            data-id="${p.idProduk}"
                                            data-nama="<c:out value='${p.namaProduk}'/>"
                                            data-harga="${p.hargaSatuan}"
                                            data-satuan="<c:out value='${p.satuan}'/>"
                                            data-status="${p.status.label}"
                                            data-batas="${p.batasMinimumBulat}">
                                        Ubah
                                    </button>
                                    <form method="post" action="${pageContext.request.contextPath}/produk" class="d-inline"
                                          onsubmit="return confirm('Lanjutkan aksi hapus/nonaktifkan pada produk ${p.namaProduk}?');">
                                        <input type="hidden" name="aksi" value="hapus">
                                        <input type="hidden" name="idProduk" value="${p.idProduk}">
                                        <button type="submit" class="btn btn-sm btn-outline-danger">
                                            ${p.stokKeluar == 0 ? 'Hapus' : 'Nonaktifkan'}
                                        </button>
                                    </form>
                                </c:if>
                            </div>
                        </td>
                    </tr>
                </c:forEach>
            </c:otherwise>
        </c:choose>
        </tbody>
    </table>
</div>

<!-- Modal Sesuaikan Stok Produk (Owner & Employee) -->
<div class="modal fade" id="modalSesuaikanProduk" tabindex="-1">
    <div class="modal-dialog modal-dialog-centered">
        <form method="post" action="${pageContext.request.contextPath}/produk" class="modal-content">
            <input type="hidden" name="aksi" value="sesuaikan">
            <input type="hidden" name="idProduk" id="adjProdId">
            <div class="modal-header">
                <h5 class="modal-title">Penyesuaian Stok: <span id="adjProdNama"></span></h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
            </div>
            <div class="modal-body">
                <div class="mb-3">
                    <label class="form-label" for="adjProdStok">Stok Baru (<span id="adjProdSatuan"></span>)</label>
                    <input type="number" min="0" step="1" id="adjProdStok" name="stokBaru" class="form-control" required>
                </div>
                <div class="mb-2">
                    <label class="form-label" for="adjProdAlasan">Alasan Penyesuaian (wajib)</label>
                    <input type="text" id="adjProdAlasan" name="alasanPerubahan" maxlength="255" class="form-control"
                           placeholder="Mis. Stok opname pagi atau produksi batch baru" required>
                </div>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Batal</button>
                <button type="submit" class="btn btn-brand">Simpan Penyesuaian</button>
            </div>
        </form>
    </div>
</div>

<c:if test="${penggunaAktif.role.label == 'Owner'}">
    <!-- Modal Tambah Produk -->
    <div class="modal fade" id="modalTambahProduk" tabindex="-1">
        <div class="modal-dialog modal-dialog-centered">
            <form method="post" action="${pageContext.request.contextPath}/produk" class="modal-content">
                <input type="hidden" name="aksi" value="tambah">
                <div class="modal-header">
                    <h5 class="modal-title">Tambah Produk Baru</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                </div>
                <div class="modal-body">
                    <div class="mb-3">
                        <label class="form-label" for="addProdNama">Nama Produk</label>
                        <input id="addProdNama" name="namaProduk" maxlength="100" class="form-control" required>
                    </div>
                    <div class="row g-2 mb-3">
                        <div class="col-6">
                            <label class="form-label" for="addProdHarga">Harga Satuan (Rp)</label>
                            <input type="number" min="1" step="100" id="addProdHarga" name="hargaSatuan" class="form-control" required>
                        </div>
                        <div class="col-6">
                            <label class="form-label" for="addProdSatuan">Satuan (porsi, gelas, pcs)</label>
                            <input id="addProdSatuan" name="satuan" maxlength="20" class="form-control" value="porsi" required>
                        </div>
                    </div>
                    <div class="row g-2">
                        <div class="col-6">
                            <label class="form-label" for="addProdStokAwal">Stok Awal</label>
                            <input type="number" min="0" step="1" id="addProdStokAwal" name="stokAwal" class="form-control" value="0" required>
                        </div>
                        <div class="col-6">
                            <label class="form-label" for="addProdBatas">Batas Minimum</label>
                            <input type="number" min="0" step="1" id="addProdBatas" name="batasMinimum" class="form-control" value="5" required>
                        </div>
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Batal</button>
                    <button type="submit" class="btn btn-brand">Simpan Produk</button>
                </div>
            </form>
        </div>
    </div>

    <!-- Modal Ubah Produk -->
    <div class="modal fade" id="modalUbahProduk" tabindex="-1">
        <div class="modal-dialog modal-dialog-centered">
            <form method="post" action="${pageContext.request.contextPath}/produk" class="modal-content">
                <input type="hidden" name="aksi" value="ubah">
                <input type="hidden" name="idProduk" id="editProdId">
                <div class="modal-header">
                    <h5 class="modal-title">Ubah Informasi Produk</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                </div>
                <div class="modal-body">
                    <div class="mb-3">
                        <label class="form-label" for="editProdNama">Nama Produk</label>
                        <input id="editProdNama" name="namaProduk" maxlength="100" class="form-control" required>
                    </div>
                    <div class="row g-2 mb-3">
                        <div class="col-6">
                            <label class="form-label" for="editProdHarga">Harga Satuan (Rp)</label>
                            <input type="number" min="1" step="100" id="editProdHarga" name="hargaSatuan" class="form-control" required>
                        </div>
                        <div class="col-6">
                            <label class="form-label" for="editProdSatuan">Satuan</label>
                            <input id="editProdSatuan" name="satuan" maxlength="20" class="form-control" required>
                        </div>
                    </div>
                    <div class="row g-2">
                        <div class="col-6">
                            <label class="form-label" for="editProdBatas">Batas Minimum</label>
                            <input type="number" min="0" step="1" id="editProdBatas" name="batasMinimum" class="form-control" required>
                        </div>
                        <div class="col-6">
                            <label class="form-label" for="editProdStatus">Status</label>
                            <select id="editProdStatus" name="status" class="form-select" required>
                                <c:forEach var="s" items="${daftarStatus}">
                                    <option value="${s.label}"><c:out value="${s.label}"/></option>
                                </c:forEach>
                            </select>
                        </div>
                    </div>
                    <p class="small text-muted mt-2 mb-0">Catatan: perubahan jumlah stok dilakukan lewat tombol Sesuaikan Stok.</p>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Batal</button>
                    <button type="submit" class="btn btn-brand">Simpan Perubahan</button>
                </div>
            </form>
        </div>
    </div>
</c:if>

<script>
    document.addEventListener('DOMContentLoaded', function () {
        var modalAdj = new bootstrap.Modal(document.getElementById('modalSesuaikanProduk'));
        document.querySelectorAll('.btn-sesuaikan-produk').forEach(function (btn) {
            btn.addEventListener('click', function () {
                document.getElementById('adjProdId').value = btn.dataset.id;
                document.getElementById('adjProdNama').textContent = btn.dataset.nama;
                document.getElementById('adjProdSatuan').textContent = btn.dataset.satuan;
                document.getElementById('adjProdStok').value = btn.dataset.stok;
                document.getElementById('adjProdAlasan').value = '';
                modalAdj.show();
            });
        });

        var modalEditEl = document.getElementById('modalUbahProduk');
        if (modalEditEl) {
            var modalEdit = new bootstrap.Modal(modalEditEl);
            document.querySelectorAll('.btn-ubah-produk').forEach(function (btn) {
                btn.addEventListener('click', function () {
                    document.getElementById('editProdId').value = btn.dataset.id;
                    document.getElementById('editProdNama').value = btn.dataset.nama;
                    document.getElementById('editProdHarga').value = Math.round(parseFloat(btn.dataset.harga));
                    document.getElementById('editProdSatuan').value = btn.dataset.satuan;
                    document.getElementById('editProdStatus').value = btn.dataset.status;
                    document.getElementById('editProdBatas').value = btn.dataset.batas;
                    modalEdit.show();
                });
            });
        }
    });
</script>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
