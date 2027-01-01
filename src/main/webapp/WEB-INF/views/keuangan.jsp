<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<div class="page-head">
    <div>
        <h1>Keuangan &amp; Arus Kas Usaha</h1>
        <p class="page-sub">Catat pemasukan serta pengeluaran operasional (listrik, gaji, modal, belanja). Pemasukan dari kasir otomatis tercatat rapi.</p>
    </div>
    <button type="button" class="btn btn-brand" data-bs-toggle="modal" data-bs-target="#modalTambahKeuangan">
        + Catatan Keuangan Manual
    </button>
</div>

<div class="panel mb-3">
    <form method="get" action="${pageContext.request.contextPath}/keuangan" class="row g-2 align-items-end">
        <div class="col-6 col-md-3">
            <label class="form-label" for="modeKeu">Mode Periode</label>
            <select id="modeKeu" name="mode" class="form-select" onchange="this.form.submit()">
                <option value="bulanan" ${mode == 'bulanan' ? 'selected' : ''}>Per Bulan</option>
                <option value="tahunan" ${mode == 'tahunan' ? 'selected' : ''}>Per Tahun (1 Tahun)</option>
            </select>
        </div>
        <c:if test="${mode == 'bulanan'}">
            <div class="col-6 col-md-2">
                <label class="form-label" for="bulanKeu">Bulan</label>
                <input type="number" id="bulanKeu" name="bulan" min="1" max="12" value="${bulan}" class="form-control num">
            </div>
        </c:if>
        <div class="col-6 col-md-2">
            <label class="form-label" for="tahunKeu">Tahun</label>
            <input type="number" id="tahunKeu" name="tahun" min="2000" max="2100" value="${tahun}" class="form-control num">
        </div>
        <div class="col-6 col-md-3">
            <label class="form-label" for="jenisKeu">Jenis Arus Kas</label>
            <select id="jenisKeu" name="jenis" class="form-select">
                <option value="">Semua Jenis</option>
                <c:forEach var="j" items="${daftarJenis}">
                    <option value="${j.label}" ${jenisTerpilih == j.label ? 'selected' : ''}><c:out value="${j.label}"/></option>
                </c:forEach>
            </select>
        </div>
        <div class="col-12 col-md-2">
            <button type="submit" class="btn btn-brand w-100">Terapkan</button>
        </div>
    </form>
</div>

<div class="row g-3 mb-4">
    <div class="col-12 col-md-4">
        <div class="stat-card accent">
            <div class="stat-card-label">Total Pemasukan</div>
            <div class="stat-card-value sm"><c:out value="${u:rp(ringkasan.totalPemasukan)}"/></div>
        </div>
    </div>
    <div class="col-12 col-md-4">
        <div class="stat-card">
            <div class="stat-card-label">Total Pengeluaran</div>
            <div class="stat-card-value sm" style="color: var(--bad-text);"><c:out value="${u:rp(ringkasan.totalPengeluaran)}"/></div>
        </div>
    </div>
    <div class="col-12 col-md-4">
        <div class="stat-card">
            <div class="stat-card-label">Selisih Kas (Surplus / Defisit)</div>
            <div class="stat-card-value sm" style="color: ${ringkasan.selisihKas >= 0 ? 'var(--ok-text)' : 'var(--bad-text)'};">
                <c:out value="${u:rp(ringkasan.selisihKas)}"/>
            </div>
        </div>
    </div>
</div>

<div class="panel table-responsive">
    <table class="table align-middle mb-0">
        <thead>
        <tr>
            <th>Tanggal</th>
            <th>Jenis</th>
            <th>Kategori</th>
            <th>Sumber</th>
            <th>Keterangan</th>
            <th>Metode</th>
            <th class="text-end">Nominal</th>
            <th>Aksi</th>
        </tr>
        </thead>
        <tbody>
        <c:choose>
            <c:when test="${empty daftarKeuangan}">
                <tr><td colspan="8" class="empty">Belum ada catatan keuangan pada periode ini.</td></tr>
            </c:when>
            <c:otherwise>
                <c:forEach var="k" items="${daftarKeuangan}">
                    <tr>
                        <td><c:out value="${u:tgl(k.tanggal)}"/></td>
                        <td>
                            <t:flag icon="${k.pemasukan ? 'in' : 'out'}"
                                    tone="${k.pemasukan ? 'ok' : 'bad'}"
                                    text="${k.jenis.label}"/>
                        </td>
                        <td><strong><c:out value="${k.kategori}"/></strong></td>
                        <td>
                            <t:flag icon="${k.sumber.label == 'Penjualan' ? 'receipt' : 'edit'}"
                                    tone="${k.sumber.label == 'Penjualan' ? 'off' : 'warn'}"
                                    text="${k.sumber.label}"/>
                        </td>
                        <td class="small text-muted"><c:out value="${not empty k.keterangan ? k.keterangan : '-'}"/></td>
                        <td><c:out value="${k.metode.namaMetode}"/></td>
                        <td class="text-end num"><strong><c:out value="${u:rp(k.total)}"/></strong></td>
                        <td>
                            <c:choose>
                                <c:when test="${k.bolehDiubahLewatKeuangan()}">
                                    <div class="d-flex gap-1">
                                        <button type="button" class="btn btn-sm btn-outline-secondary btn-ubah-keu"
                                                data-id="${k.idTransaksi}"
                                                data-tgl="${k.tanggal.toLocalDate()}"
                                                data-kategori="<c:out value='${k.kategori}'/>"
                                                data-total="${k.total}"
                                                data-ket="<c:out value='${k.keterangan}'/>"
                                                data-metode="${k.metode.idMetode}">
                                            Ubah
                                        </button>
                                        <form method="post" action="${pageContext.request.contextPath}/keuangan" class="d-inline"
                                              onsubmit="return confirm('Hapus catatan keuangan manual ini?');">
                                            <input type="hidden" name="aksi" value="hapus">
                                            <input type="hidden" name="idTransaksi" value="${k.idTransaksi}">
                                            <button type="submit" class="btn btn-sm btn-outline-danger">Hapus</button>
                                        </form>
                                    </div>
                                </c:when>
                                <c:otherwise>
                                    <span class="small text-muted">Otomatis dari Kasir</span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                    </tr>
                </c:forEach>
            </c:otherwise>
        </c:choose>
        </tbody>
    </table>
</div>

<!-- Modal Tambah Catatan Manual -->
<div class="modal fade" id="modalTambahKeuangan" tabindex="-1">
    <div class="modal-dialog modal-dialog-centered">
        <form method="post" action="${pageContext.request.contextPath}/keuangan" class="modal-content">
            <input type="hidden" name="aksi" value="tambah">
            <div class="modal-header">
                <h5 class="modal-title">Tambah Catatan Keuangan Manual</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
            </div>
            <div class="modal-body">
                <div class="row g-2 mb-3">
                    <div class="col-6">
                        <label class="form-label" for="addKeuTgl">Tanggal</label>
                        <input type="date" id="addKeuTgl" name="tanggal" value="${hariIniStr}" class="form-control" required>
                    </div>
                    <div class="col-6">
                        <label class="form-label" for="addKeuJenis">Jenis</label>
                        <select id="addKeuJenis" name="jenis" class="form-select" required>
                            <c:forEach var="j" items="${daftarJenis}">
                                <option value="${j.label}"><c:out value="${j.label}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                </div>
                <div class="row g-2 mb-3">
                    <div class="col-6">
                        <label class="form-label" for="addKeuKat">Kategori (Bahan Baku, Listrik, Gaji, Modal)</label>
                        <input id="addKeuKat" name="kategori" maxlength="50" class="form-control" placeholder="Mis. Bahan Baku" required>
                    </div>
                    <div class="col-6">
                        <label class="form-label" for="addKeuTotal">Nominal Total (Rp)</label>
                        <input type="number" min="1" step="100" id="addKeuTotal" name="total" class="form-control" required>
                    </div>
                </div>
                <div class="mb-3">
                    <label class="form-label" for="addKeuMetode">Metode Pembayaran</label>
                    <select id="addKeuMetode" name="idMetodePembayaran" class="form-select" required>
                        <c:forEach var="m" items="${metodeAktif}">
                            <option value="${m.idMetode}"><c:out value="${m.namaMetode}"/> (<c:out value="${m.jenis.label}"/>)</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="mb-2">
                    <label class="form-label" for="addKeuKet">Keterangan</label>
                    <input id="addKeuKet" name="keterangan" maxlength="255" class="form-control" placeholder="Keterangan tambahan">
                </div>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Batal</button>
                <button type="submit" class="btn btn-brand">Simpan Catatan</button>
            </div>
        </form>
    </div>
</div>

<!-- Modal Ubah Catatan Manual -->
<div class="modal fade" id="modalUbahKeuangan" tabindex="-1">
    <div class="modal-dialog modal-dialog-centered">
        <form method="post" action="${pageContext.request.contextPath}/keuangan" class="modal-content">
            <input type="hidden" name="aksi" value="ubah">
            <input type="hidden" name="idTransaksi" id="editKeuId">
            <div class="modal-header">
                <h5 class="modal-title">Ubah Catatan Keuangan Manual</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
            </div>
            <div class="modal-body">
                <div class="row g-2 mb-3">
                    <div class="col-6">
                        <label class="form-label" for="editKeuTgl">Tanggal</label>
                        <input type="date" id="editKeuTgl" name="tanggal" class="form-control" required>
                    </div>
                    <div class="col-6">
                        <label class="form-label" for="editKeuKat">Kategori</label>
                        <input id="editKeuKat" name="kategori" maxlength="50" class="form-control" required>
                    </div>
                </div>
                <div class="row g-2 mb-3">
                    <div class="col-6">
                        <label class="form-label" for="editKeuTotal">Nominal Total (Rp)</label>
                        <input type="number" min="1" step="100" id="editKeuTotal" name="total" class="form-control" required>
                    </div>
                    <div class="col-6">
                        <label class="form-label" for="editKeuMetode">Metode Pembayaran</label>
                        <select id="editKeuMetode" name="idMetodePembayaran" class="form-select" required>
                            <c:forEach var="m" items="${metodeAktif}">
                                <option value="${m.idMetode}"><c:out value="${m.namaMetode}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                </div>
                <div class="mb-2">
                    <label class="form-label" for="editKeuKet">Keterangan</label>
                    <input id="editKeuKet" name="keterangan" maxlength="255" class="form-control">
                </div>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Batal</button>
                <button type="submit" class="btn btn-brand">Simpan Perubahan</button>
            </div>
        </form>
    </div>
</div>

<script>
    document.addEventListener('DOMContentLoaded', function () {
        var modalEdit = new bootstrap.Modal(document.getElementById('modalUbahKeuangan'));
        document.querySelectorAll('.btn-ubah-keu').forEach(function (btn) {
            btn.addEventListener('click', function () {
                document.getElementById('editKeuId').value = btn.dataset.id;
                document.getElementById('editKeuTgl').value = btn.dataset.tgl;
                document.getElementById('editKeuKat').value = btn.dataset.kategori;
                document.getElementById('editKeuTotal').value = Math.round(parseFloat(btn.dataset.total));
                document.getElementById('editKeuKet').value = btn.dataset.ket || '';
                document.getElementById('editKeuMetode').value = btn.dataset.metode;
                modalEdit.show();
            });
        });
    });
</script>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
