<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<!DOCTYPE html>
<html lang="id" data-theme="light">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Masuk — Pisang Ijo Royo-Royo Kasir UMKM</title>
    <script>
        (function () {
            try {
                var t = localStorage.getItem('umkm_pbo_theme_v2') || 'light';
                document.documentElement.setAttribute('data-theme', t);
            } catch (e) {}
        })();
    </script>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://fonts.googleapis.com/css2?family=JetBrains+Mono:wght@400;600&family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/assets/css/style.css?v=20270102-5" rel="stylesheet">
</head>
<body>
<section class="login-shell">
    <div class="login-showcase">
        <div class="login-showcase-badge">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M5 12h14"/><path d="M6 12a6 6 0 0 0 12 0"/><path d="M8 18h8"/>
            </svg>
            <span>Pisang Ijo Royo-Royo • Kasir UMKM</span>
        </div>

        <div class="my-4">
            <h1>Satu layar kerja untuk kasir, stok dapur, dan catatan omzet.</h1>
            <p class="lead mb-4">Dirancang khusus untuk operasional harian outlet Pisang Ijo Royo-Royo — dari pencatatan pesanan hingga pantauan bahan baku otomatis.</p>
            <div class="login-highlights">
                <div class="login-highlight-item">
                    <strong>Kasir Cepat &amp; Struk Langsung</strong>
                    <span>Input pesanan cepat dengan hitung kembalian dan cetak struk siap print.</span>
                </div>
                <div class="login-highlight-item">
                    <strong>Kontrol Resep &amp; Bahan Otomatis</strong>
                    <span>Setiap porsi terjual otomatis memotong stok produk jadi dan bahan dapur.</span>
                </div>
                <div class="login-highlight-item">
                    <strong>Pemantauan Arus Kas &amp; Asisten Usaha</strong>
                    <span>Pantau menu terlaris, stok kritis, dan ringkasan kas harian usaha.</span>
                </div>
            </div>
        </div>

        <div class="small" style="color: rgba(255,255,255,0.72);">
            Kelompok 4 PBO • Program Studi Teknologi Informasi, Telkom University Surabaya
        </div>
    </div>

    <div class="login-form-pane">
        <form method="post" action="${pageContext.request.contextPath}/login" class="login-card">
            <div class="login-card-heading">Masuk ke Aplikasi</div>
            <p class="text-muted small mb-4">Silakan masukkan akun kasir, owner, atau administrator Anda.</p>

            <c:if test="${not empty loginError}">
                <div class="flash-alert err mb-3"><c:out value="${loginError}"/></div>
            </c:if>

            <div class="mb-3">
                <label class="form-label" for="namaPengguna">Nama Pengguna</label>
                <input id="namaPengguna" name="namaPengguna" class="form-control"
                       value="<c:out value='${lastUsername}'/>"
                       autocomplete="username" placeholder="Masukkan username..." required>
            </div>
            <div class="mb-4">
                <label class="form-label" for="kataSandi">Kata Sandi</label>
                <input id="kataSandi" name="kataSandi" type="password" class="form-control"
                       autocomplete="current-password" placeholder="Masukkan kata sandi..." required>
            </div>
            <button type="submit" class="btn btn-brand">Masuk ke Kasir</button>
        </form>

        <div class="demo-accounts">
            <div class="demo-title">Akun Demo Uji Coba</div>
            <table class="table mb-0">
                <thead>
                <tr>
                    <th>Username</th>
                    <th>Password</th>
                    <th>Peran</th>
                    <th>Akses</th>
                </tr>
                </thead>
                <tbody>
                <tr data-u="owner" data-p="owner1234">
                    <td class="mono-code fw-semibold">owner</td>
                    <td class="mono-code">owner1234</td>
                    <td><t:flag icon="owner" tone="ok" text="Owner"/></td>
                    <td class="text-muted">Penuh &amp; analisis</td>
                </tr>
                <tr data-u="karyawan" data-p="karyawan1234">
                    <td class="mono-code fw-semibold">karyawan</td>
                    <td class="mono-code">karyawan1234</td>
                    <td><t:flag icon="employee" tone="warn" text="Employee"/></td>
                    <td class="text-muted">Kasir &amp; stok</td>
                </tr>
                <tr data-u="admin" data-p="admin1234">
                    <td class="mono-code fw-semibold">admin</td>
                    <td class="mono-code">admin1234</td>
                    <td><t:flag icon="admin" tone="off" text="Administrator"/></td>
                    <td class="text-muted">Kelola akun</td>
                </tr>
                <tr data-u="karyawan_baru" data-p="baru12345">
                    <td class="mono-code fw-semibold">karyawan_baru</td>
                    <td class="mono-code">baru12345</td>
                    <td><t:flag icon="employee" tone="warn" text="Employee"/></td>
                    <td class="text-muted">Akun baru</td>
                </tr>
                </tbody>
            </table>
            <div class="demo-hint">Klik baris akun di atas untuk mengisi form login secara otomatis.</div>
        </div>
    </div>
</section>

<script src="${pageContext.request.contextPath}/assets/js/app.js?v=20270102-5"></script>
</body>
</html>
