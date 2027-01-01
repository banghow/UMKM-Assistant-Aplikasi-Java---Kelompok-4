<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<div class="page-head">
    <div>
        <h1>Bahan Baku &amp; Stok Dapur</h1>
        <p class="page-sub">Pantau persediaan bahan produksi, catat pembelian masuk, dan lakukan stok opname dapur.</p>
    </div>
    <c:if test="${penggunaAktif.role.label == 'Owner'}">
        <button type="button" class="btn btn-brand" data-bs-toggle="modal" data-bs-target="#modalTambahBahan">
            + Tambah Bahan Baku
        </button>
    </c:if>
</div>

<div class="panel mb-3">
    <form method="get" action="${pageContext.request.contextPath}/bahan" class="row g-2 align-items-end">
        <div class="col-12 col-md-5">
            <label class="form-label" for="cariBahan">Cari Nama / Satuan Bahan</label>
            <input id="cariBahan" name="q" class="form-control" value="<c:out value='${q}'/>" placeholder="Mis. Pisang Raja, Santan, kg...">
        </div>
        <div class="col-6 col-md-4">
            <label class="form-label" for="filterKondisiBahan">Filter Kondisi Stok</label>
            <select id="filterKondisiBahan" name="kondisi" class="form-select">
                <option value="">Semua Kondisi</option>
                <c:forEach var="k" items="${daftarKondisi}">
                    <option value="${k.label}" ${kondisiTerpilih == k.label ? 'selected' : ''}><c:out value="${k.label}"/></option>
                </c:forEach>
            </select>
        </div>
        <div class="col-6 col-md-3 d-flex gap-2">
            <button type="submit" class="btn btn-brand flex-fill">Terapkan</button>
            <a href="${pageContext.request.contextPath}/bahan" class="btn btn-outline-secondary">Reset</a>
        </div>
    </form>
</div>

<div class="panel table-responsive">
    <table class="table align-middle mb-0">
        <thead>
        <tr>
            <th>Nama Bahan</th>
            <th>Stok (Awal / Masuk / Keluar)</th>
            <th>Batas Min</th>
            <th>Kondisi</th>
            <th>Status</th>
            <th>Mutasi Terakhir</th>
            <th>Aksi</th>
        </tr>
        </thead>
        <tbody>
        <c:choose>
            <c:when test="${empty daftarBahan}">
                <tr><td colspan="7" class="empty">Tidak ada bahan baku yang cocok dengan filter pencarian.</td></tr>
            </c:when>
            <c:otherwise>
                <c:forEach var="b" items="${daftarBahan}">
                    <tr>
                        <td>
                            <strong><c:out value="${b.namaBahan}"/></strong>
                            <div class="small text-muted">Satuan: <c:out value="${b.satuan}"/></div>
                        </td>
                        <td class="num">
                            <strong><c:out value="${u:qty(b.stok)}"/> <c:out value="${b.satuan}"/></strong>
                            <div class="small text-muted">
                                (<c:out value="${u:qty(b.stokAwal)}"/> / +<c:out value="${u:qty(b.stokMasuk)}"/> / -<c:out value="${u:qty(b.stokKeluar)}"/>)
                            </div>
                        </td>
                        <td class="num"><c:out value="${u:qty(b.batasMinimum)}"/> <c:out value="${b.satuan}"/></td>
                        <td>
                            <c:choose>
                                <c:when test="${b.kondisiStok.label == 'Habis'}"><t:flag icon="bad" tone="bad" text="Habis"/></c:when>
                                <c:when test="${b.kondisiStok.label == 'Menipis'}"><t:flag icon="warn" tone="warn" text="Menipis"/></c:when>
                                <c:otherwise><t:flag icon="check" tone="ok" text="Aman"/></c:otherwise>
                            </c:choose>
                        </td>
                        <td>
                            <t:flag icon="${b.status.label == 'Aktif' ? 'check' : 'pause'}"
                                    tone="${b.status.label == 'Aktif' ? 'ok' : 'muted'}"
                                    text="${b.status.label}"/>
                        </td>
                        <td class="small">
                            <span class="fw-semibold"><c:out value="${b.jenisPerubahan.label}"/></span>
                            <c:if test="${not empty b.alasanPerubahan}">
                                <div class="text-muted"><c:out value="${b.alasanPerubahan}"/></div>
                            </c:if>
                        </td>
                        <td>
                            <div class="d-flex flex-wrap gap-1">
                                <button type="button" class="btn btn-sm btn-brand btn-beli-bahan"
                                        data-id="${b.idBahan}"
                                        data-nama="<c:out value='${b.namaBahan}'/>"
                                        data-satuan="<c:out value='${b.satuan}'/>">
                                    Beli
                                </button>
                                <button type="button" class="btn btn-sm btn-outline-secondary btn-sesuaikan-bahan"
                                        data-id="${b.idBahan}"
                                        data-nama="<c:out value='${b.namaBahan}'/>"
                                        data-stok="${b.stok}"
                                        data-satuan="<c:out value='${b.satuan}'/>">
                                    Sesuaikan
                                </button>
                                <c:if test="${penggunaAktif.role.label == 'Owner'}">
                                    <button type="button" class="btn btn-sm btn-outline-secondary btn-ubah-bahan"
                                            data-id="${b.idBahan}"
                                            data-nama="<c:out value='${b.namaBahan}'/>"
                                            data-satuan="<c:out value='${b.satuan}'/>"
                                            data-status="${b.status.label}"
                                            data-batas="${b.batasMinimum}">
                                        Ubah
                                    </button>
                                    <form method="post" action="${pageContext.request.contextPath}/bahan" class="d-inline"
                                          onsubmit="return confirm('Lanjutkan aksi hapus/nonaktifkan pada bahan ${b.namaBahan}?');">
                                        <input type="hidden" name="aksi" value="hapus">
                                        <input type="hidden" name="idBahan" value="${b.idBahan}">
                                        <button type="submit" class="btn btn-sm btn-outline-danger">Hapus</button>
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

<!-- Modal Beli Bahan (Owner & Employee) -->
<div class="modal fade" id="modalBeliBahan" tabindex="-1">
    <div class="modal-dialog modal-dialog-centered">
        <form method="post" action="${pageContext.request.contextPath}/bahan" class="modal-content">
            <input type="hidden" name="aksi" value="beli">
            <input type="hidden" name="idBahan" id="beliBahanId">
            <div class="modal-header">
                <h5 class="modal-title">Catat Pembelian: <span id="beliBahanNama"></span></h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
            </div>
            <div class="modal-body">
                <div class="mb-3">
                    <label class="form-label" for="beliJumlah">Jumlah Beli (<span id="beliBahanSatuan"></span>)</label>
                    <input type="number" min="0.001" step="0.001" id="beliJumlah" name="jumlahBeli" class="form-control" required>
                </div>
                <div class="mb-2">
                    <label class="form-label" for="beliKet">Keterangan Pembelian</label>
                    <input type="text" id="beliKet" name="keterangan" maxlength="255" class="form-control"
                           placeholder="Mis. Belanja pasar pagi">
                </div>
                <p class="small text-muted mt-2 mb-0">Catatan: jika ingin dicatat sebagai pengeluaran kas, Owner dapat menginputkannya di menu Keuangan dengan kategori Bahan Baku.</p>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Batal</button>
                <button type="submit" class="btn btn-brand">Simpan Pembelian</button>
            </div>
        </form>
    </div>
</div>

<!-- Modal Sesuaikan Stok Bahan (Owner & Employee) -->
<div class="modal fade" id="modalSesuaikanBahan" tabindex="-1">
    <div class="modal-dialog modal-dialog-centered">
        <form method="post" action="${pageContext.request.contextPath}/bahan" class="modal-content">
            <input type="hidden" name="aksi" value="sesuaikan">
            <input type="hidden" name="idBahan" id="adjBahanId">
            <div class="modal-header">
                <h5 class="modal-title">Penyesuaian Stok Bahan: <span id="adjBahanNama"></span></h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
            </div>
            <div class="modal-body">
                <div class="mb-3">
                    <label class="form-label" for="adjBahanStok">Stok Baru (<span id="adjBahanSatuan"></span>)</label>
                    <input type="number" min="0" step="0.001" id="adjBahanStok" name="stokBaru" class="form-control" required>
                </div>
                <div class="mb-2">
                    <label class="form-label" for="adjBahanAlasan">Alasan Penyesuaian (wajib)</label>
                    <input type="text" id="adjBahanAlasan" name="alasanPerubahan" maxlength="255" class="form-control"
                           placeholder="Mis. Hasil stok opname sore atau bahan rusak" required>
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
    <!-- Modal Tambah Bahan -->
    <div class="modal fade" id="modalTambahBahan" tabindex="-1">
        <div class="modal-dialog modal-dialog-centered">
            <form method="post" action="${pageContext.request.contextPath}/bahan" class="modal-content">
                <input type="hidden" name="aksi" value="tambah">
                <div class="modal-header">
                    <h5 class="modal-title">Tambah Bahan Baku Baru</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                </div>
                <div class="modal-body">
                    <div class="mb-3">
                        <label class="form-label" for="addBahanNama">Nama Bahan Baku (unik)</label>
                        <input id="addBahanNama" name="namaBahan" maxlength="100" class="form-control" required>
                    </div>
                    <div class="mb-3">
                        <label class="form-label" for="addBahanSatuan">Satuan (kg, liter, ml, buah, sachet)</label>
                        <input id="addBahanSatuan" name="satuan" maxlength="20" class="form-control" required>
                    </div>
                    <div class="row g-2">
                        <div class="col-6">
                            <label class="form-label" for="addBahanStokAwal">Stok Awal</label>
                            <input type="number" min="0" step="0.001" id="addBahanStokAwal" name="stokAwal" class="form-control" value="0" required>
                        </div>
                        <div class="col-6">
                            <label class="form-label" for="addBahanBatas">Batas Minimum</label>
                            <input type="number" min="0" step="0.001" id="addBahanBatas" name="batasMinimum" class="form-control" value="1" required>
                        </div>
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Batal</button>
                    <button type="submit" class="btn btn-brand">Simpan Bahan</button>
                </div>
            </form>
        </div>
    </div>

    <!-- Modal Ubah Bahan -->
    <div class="modal fade" id="modalUbahBahan" tabindex="-1">
        <div class="modal-dialog modal-dialog-centered">
            <form method="post" action="${pageContext.request.contextPath}/bahan" class="modal-content">
                <input type="hidden" name="aksi" value="ubah">
                <input type="hidden" name="idBahan" id="editBahanId">
                <div class="modal-header">
                    <h5 class="modal-title">Ubah Data Bahan Baku</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                </div>
                <div class="modal-body">
                    <div class="mb-3">
                        <label class="form-label" for="editBahanNama">Nama Bahan Baku</label>
                        <input id="editBahanNama" name="namaBahan" maxlength="100" class="form-control" required>
                    </div>
                    <div class="mb-3">
                        <label class="form-label" for="editBahanSatuan">Satuan</label>
                        <input id="editBahanSatuan" name="satuan" maxlength="20" class="form-control" required>
                    </div>
                    <div class="row g-2">
                        <div class="col-6">
                            <label class="form-label" for="editBahanBatas">Batas Minimum</label>
                            <input type="number" min="0" step="0.001" id="editBahanBatas" name="batasMinimum" class="form-control" required>
                        </div>
                        <div class="col-6">
                            <label class="form-label" for="editBahanStatus">Status</label>
                            <select id="editBahanStatus" name="status" class="form-select" required>
                                <c:forEach var="s" items="${daftarStatus}">
                                    <option value="${s.label}"><c:out value="${s.label}"/></option>
                                </c:forEach>
                            </select>
                        </div>
                    </div>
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
        var modalBeli = new bootstrap.Modal(document.getElementById('modalBeliBahan'));
        document.querySelectorAll('.btn-beli-bahan').forEach(function (btn) {
            btn.addEventListener('click', function () {
                document.getElementById('beliBahanId').value = btn.dataset.id;
                document.getElementById('beliBahanNama').textContent = btn.dataset.nama;
                document.getElementById('beliBahanSatuan').textContent = btn.dataset.satuan;
                document.getElementById('beliJumlah').value = '';
                document.getElementById('beliKet').value = '';
                modalBeli.show();
            });
        });

        var modalAdj = new bootstrap.Modal(document.getElementById('modalSesuaikanBahan'));
        document.querySelectorAll('.btn-sesuaikan-bahan').forEach(function (btn) {
            btn.addEventListener('click', function () {
                document.getElementById('adjBahanId').value = btn.dataset.id;
                document.getElementById('adjBahanNama').textContent = btn.dataset.nama;
                document.getElementById('adjBahanSatuan').textContent = btn.dataset.satuan;
                document.getElementById('adjBahanStok').value = btn.dataset.stok;
                document.getElementById('adjBahanAlasan').value = '';
                modalAdj.show();
            });
        });

        var modalEditEl = document.getElementById('modalUbahBahan');
        if (modalEditEl) {
            var modalEdit = new bootstrap.Modal(modalEditEl);
            document.querySelectorAll('.btn-ubah-bahan').forEach(function (btn) {
                btn.addEventListener('click', function () {
                    document.getElementById('editBahanId').value = btn.dataset.id;
                    document.getElementById('editBahanNama').value = btn.dataset.nama;
                    document.getElementById('editBahanSatuan').value = btn.dataset.satuan;
                    document.getElementById('editBahanStatus').value = btn.dataset.status;
                    document.getElementById('editBahanBatas').value = btn.dataset.batas;
                    modalEdit.show();
                });
            });
        }
    });
</script>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
