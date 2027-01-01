<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<div class="page-head">
    <div>
        <h1>Manajemen Akun Pengguna</h1>
        <p class="page-sub">Kelola akses Owner, Employee (Kasir), dan Administrator. Akun dengan riwayat login akan dinonaktifkan agar audit terjaga.</p>
    </div>
    <button type="button" class="btn btn-brand" data-bs-toggle="modal" data-bs-target="#modalTambahAkun">
        + Tambah Akun Baru
    </button>
</div>

<div class="panel table-responsive">
    <table class="table align-middle mb-0">
        <thead>
        <tr>
            <th>ID</th>
            <th>Nama Pengguna</th>
            <th>Nama Lengkap</th>
            <th>Peran</th>
            <th>Status</th>
            <th>Login Terakhir</th>
            <th>Aksi</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="akun" items="${daftarAkun}">
            <tr>
                <td class="mono-code text-muted">#<c:out value="${akun.idPengguna}"/></td>
                <td><strong><c:out value="${akun.namaPengguna}"/></strong></td>
                <td><c:out value="${akun.namaLengkap}"/></td>
                <td>
                    <t:flag icon="${akun.role.label == 'Owner' ? 'owner' : (akun.role.label == 'Employee' ? 'employee' : 'admin')}"
                            tone="${akun.role.label == 'Owner' ? 'ok' : (akun.role.label == 'Employee' ? 'warn' : 'off')}"
                            text="${akun.role.label}"/>
                </td>
                <td>
                    <t:flag icon="${akun.status.label == 'Aktif' ? 'check' : 'pause'}"
                            tone="${akun.status.label == 'Aktif' ? 'ok' : 'muted'}"
                            text="${akun.status.label}"/>
                </td>
                <td class="small">
                    <c:choose>
                        <c:when test="${akun.terakhirLogin != null}">
                            <c:out value="${u:waktu(akun.terakhirLogin)}"/>
                        </c:when>
                        <c:otherwise>
                            <span class="text-muted">Belum pernah login</span>
                        </c:otherwise>
                    </c:choose>
                </td>
                <td>
                    <div class="d-flex flex-wrap gap-2">
                        <button type="button" class="btn btn-sm btn-outline-secondary btn-ubah-akun"
                                data-id="${akun.idPengguna}"
                                data-username="<c:out value='${akun.namaPengguna}'/>"
                                data-nama="<c:out value='${akun.namaLengkap}'/>"
                                data-role="${akun.role.label}"
                                data-status="${akun.status.label}">
                            Ubah
                        </button>
                        <c:if test="${akun.idPengguna != penggunaAktif.idPengguna}">
                            <form method="post" action="${pageContext.request.contextPath}/akun" class="d-inline"
                                  onsubmit="return confirm('Lanjutkan aksi pada akun ${akun.namaPengguna}?');">
                                <input type="hidden" name="aksi" value="hapus">
                                <input type="hidden" name="idPengguna" value="${akun.idPengguna}">
                                <button type="submit" class="btn btn-sm btn-outline-danger">
                                    ${akun.terakhirLogin == null ? 'Hapus' : 'Nonaktifkan'}
                                </button>
                            </form>
                        </c:if>
                    </div>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>

<!-- Modal Tambah Akun -->
<div class="modal fade" id="modalTambahAkun" tabindex="-1">
    <div class="modal-dialog modal-dialog-centered">
        <form method="post" action="${pageContext.request.contextPath}/akun" class="modal-content">
            <input type="hidden" name="aksi" value="tambah">
            <div class="modal-header">
                <h5 class="modal-title">Tambah Akun Pengguna</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
            </div>
            <div class="modal-body">
                <div class="mb-3">
                    <label class="form-label" for="addUsername">Nama Pengguna (4-30 karakter, huruf/angka/_)</label>
                    <input id="addUsername" name="namaPengguna" class="form-control" minlength="4" maxlength="30" required>
                </div>
                <div class="mb-3">
                    <label class="form-label" for="addNamaLengkap">Nama Lengkap</label>
                    <input id="addNamaLengkap" name="namaLengkap" class="form-control" maxlength="100" required>
                </div>
                <div class="mb-3">
                    <label class="form-label" for="addRole">Role Pengguna</label>
                    <select id="addRole" name="role" class="form-select" required>
                        <c:forEach var="r" items="${roles}">
                            <option value="${r.label}"><c:out value="${r.label}"/></option>
                        </c:forEach>
                    </select>
                </div>
                <div class="mb-2">
                    <label class="form-label" for="addSandi">Kata Sandi Awal (8-50 karakter)</label>
                    <input id="addSandi" name="kataSandi" type="password" class="form-control" minlength="8" maxlength="50" required>
                </div>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Batal</button>
                <button type="submit" class="btn btn-brand">Simpan Akun</button>
            </div>
        </form>
    </div>
</div>

<!-- Modal Ubah Akun -->
<div class="modal fade" id="modalUbahAkun" tabindex="-1">
    <div class="modal-dialog modal-dialog-centered">
        <form method="post" action="${pageContext.request.contextPath}/akun" class="modal-content">
            <input type="hidden" name="aksi" value="ubah">
            <input type="hidden" name="idPengguna" id="editIdPengguna">
            <div class="modal-header">
                <h5 class="modal-title">Ubah Akun: <span id="editLabelUser"></span></h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
            </div>
            <div class="modal-body">
                <div class="mb-3">
                    <label class="form-label" for="editNamaLengkap">Nama Lengkap</label>
                    <input id="editNamaLengkap" name="namaLengkap" class="form-control" maxlength="100" required>
                </div>
                <div class="row g-2 mb-3">
                    <div class="col-6">
                        <label class="form-label" for="editRole">Role</label>
                        <select id="editRole" name="role" class="form-select" required>
                            <c:forEach var="r" items="${roles}">
                                <option value="${r.label}"><c:out value="${r.label}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="col-6">
                        <label class="form-label" for="editStatus">Status</label>
                        <select id="editStatus" name="status" class="form-select" required>
                            <c:forEach var="s" items="${statuses}">
                                <option value="${s.label}"><c:out value="${s.label}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                </div>
                <div class="mb-2">
                    <label class="form-label" for="editSandiBaru">Kata Sandi Baru (opsional, isi 8-50 karakter jika ingin reset)</label>
                    <input id="editSandiBaru" name="sandiBaru" type="password" class="form-control" maxlength="50" placeholder="Kosongkan jika tidak diubah">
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
        var modal = new bootstrap.Modal(document.getElementById('modalUbahAkun'));
        document.querySelectorAll('.btn-ubah-akun').forEach(function (btn) {
            btn.addEventListener('click', function () {
                document.getElementById('editIdPengguna').value = btn.dataset.id;
                document.getElementById('editLabelUser').textContent = btn.dataset.username;
                document.getElementById('editNamaLengkap').value = btn.dataset.nama;
                document.getElementById('editRole').value = btn.dataset.role;
                document.getElementById('editStatus').value = btn.dataset.status;
                document.getElementById('editSandiBaru').value = '';
                modal.show();
            });
        });
    });
</script>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
