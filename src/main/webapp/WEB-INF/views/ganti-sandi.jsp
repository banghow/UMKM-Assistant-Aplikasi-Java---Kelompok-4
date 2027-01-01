<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<div class="page-head">
    <div>
        <h1>Profil &amp; Keamanan Akun</h1>
        <p class="page-sub">Perbarui kata sandi Anda secara berkala untuk menjaga keamanan akun operasional toko.</p>
    </div>
</div>

<div class="row g-3">
    <div class="col-12 col-lg-5">
        <div class="panel table-responsive">
            <h2 class="p-3 pb-2 mb-0">Informasi Akun Aktif</h2>
            <table class="table mb-0">
                <tbody>
                <tr>
                    <td class="text-muted">Nama Pengguna</td>
                    <td class="mono-code"><strong><c:out value="${penggunaAktif.namaPengguna}"/></strong></td>
                </tr>
                <tr>
                    <td class="text-muted">Nama Lengkap</td>
                    <td><c:out value="${penggunaAktif.namaLengkap}"/></td>
                </tr>
                <tr>
                    <td class="text-muted">Peran (Role)</td>
                    <td>
                        <t:flag icon="${penggunaAktif.role.label == 'Owner' ? 'owner' : (penggunaAktif.role.label == 'Employee' ? 'employee' : 'admin')}"
                                tone="${penggunaAktif.role.label == 'Owner' ? 'ok' : (penggunaAktif.role.label == 'Employee' ? 'warn' : 'off')}"
                                text="${penggunaAktif.role.label}"/>
                    </td>
                </tr>
                <tr>
                    <td class="text-muted">Hak Akses</td>
                    <td class="small"><c:out value="${penggunaAktif.hakAkses}"/></td>
                </tr>
                </tbody>
            </table>
        </div>
    </div>

    <div class="col-12 col-lg-7">
        <div class="panel">
            <h2>Ubah Kata Sandi</h2>
            <form method="post" action="${pageContext.request.contextPath}/ganti-sandi">
                <div class="mb-3">
                    <label class="form-label" for="sandiLama">Kata Sandi Lama</label>
                    <input type="password" id="sandiLama" name="sandiLama" class="form-control" required>
                </div>
                <div class="mb-3">
                    <label class="form-label" for="sandiBaru">Kata Sandi Baru (8-50 karakter)</label>
                    <input type="password" id="sandiBaru" name="sandiBaru" minlength="8" maxlength="50" class="form-control" required>
                </div>
                <div class="mb-3">
                    <label class="form-label" for="konfirmasiSandi">Konfirmasi Kata Sandi Baru</label>
                    <input type="password" id="konfirmasiSandi" name="konfirmasiSandi" minlength="8" maxlength="50" class="form-control" required>
                </div>
                <button type="submit" class="btn btn-brand">Simpan Kata Sandi Baru</button>
            </form>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
