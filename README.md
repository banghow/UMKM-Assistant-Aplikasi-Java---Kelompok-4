# UMKM Assistant — Aplikasi Web Manajemen Penjualan, Stok Bahan Baku, Keuangan & Insight UMKM

Aplikasi web berbasis **Java (Servlet, JSP, JSTL & JDBC MySQL)** dengan arsitektur **Model-View-Controller (MVC)** yang dirancang menggunakan pendekatan **Pemrograman Berorientasi Objek (PBO)**. Studi kasus proyek ini adalah usaha kuliner **Pisang Ijo Royo-Royo**.

Proyek ini dikembangkan oleh **Kelompok 4** untuk memenuhi Tugas Besar Mata Kuliah **Pemrograman Berorientasi Objek**, Program Studi Teknologi Informasi, Fakultas Informatika, **Universitas Telkom Surabaya** (Dosen Pengampu: Yohanes Setiawan, S.Si., M.Kom.).

---

## Deskripsi Proyek & Latar Belakang

Banyak pelaku Usaha Mikro, Kecil, dan Menengah (UMKM) masih mencatat penjualan, stok barang, bahan baku, dan arus kas secara manual di buku tulis atau spreadsheet terpisah. Hal ini sering memicu kesalahan hitung, keterlambatan mengetahui stok yang menipis, serta kesulitan menghitung kondisi keuangan secara cepat.

**UMKM Assistant** hadir sebagai aplikasi web terintegrasi yang menyatukan seluruh pencatatan operasional harian UMKM dalam satu sistem:

1. **Kasir Penjualan Terhubung Resep**: Setiap penjualan produk di kasir secara otomatis memvalidasi dan mengurangi stok produk jadi sekaligus stok bahan baku berdasarkan takaran resep per porsi secara atomik (satu transaksi database).
2. **Manajemen Stok Produk & Bahan Baku**: Pencatatan mutasi stok lengkap (`stok_awal`, `stok_masuk`, `stok_keluar`, alasan perubahan, pelaku, dan kondisi `Aman` / `Menipis` / `Habis`).
3. **Catatan Keuangan & Laporan Terpadu**: Pemasukan penjualan tercatat otomatis dan terkunci dari modifikasi manual, sementara pengeluaran/pemasukan lain (listrik, gaji, modal, belanja bahan) dicatat di menu Keuangan, dilengkapi 5 jenis laporan siap cetak dan ekspor CSV.
4. **UMKM Assistant (Rule-Based Insight)**: Mesin analisis berbasis aturan (*jika-maka*) yang mengevaluasi stok menipis, pengeluaran melebihi pemasukan, produk terlaris, dan tren penjualan antar-periode untuk memberi saran tindakan kepada pemilik usaha.

---

## Peran Pengguna & Hak Akses

Aplikasi membagi hak akses ke dalam tiga peran yang mewarisi kelas abstrak `Pengguna`:

| Menu / Fitur | Owner | Employee | Administrator |
| :--- | :---: | :---: | :---: |
| Login & Ganti Kata Sandi | Ya | Ya | Ya |
| Manajemen Akun Pengguna | - | - | Ya |
| Kasir Penjualan & Cetak Struk | Ya | Ya | - |
| Riwayat Transaksi Penjualan | Ya | Ya (Penjualan saja) | - |
| Ubah & Batalkan/Hapus Transaksi | Ya | - | - |
| Tambah, Ubah, Hapus Produk | Ya | - | - |
| Info & Penyesuaian Stok Produk | Ya | Ya | - |
| Tambah, Ubah, Hapus Bahan & Atur Resep | Ya | - | - |
| Catat Pembelian & Penyesuaian Stok Bahan | Ya | Ya | - |
| Catatan Keuangan & Ringkasan Kas | Ya | - | - |
| Dashboard | Lengkap (+ Insight) | Ringkas (Operasional) | - |
| Laporan | Semua (5 Jenis) | Terbatas (Transaksi & Stok) | - |
| Analisis Data & UMKM Assistant | Ya | - | - |

---

## Arsitektur & Penerapan Konsep OOP

Aplikasi ini mengimplementasikan **45 class utama, 9 enumeration, 7 class DAO, serta lapisan Servlet Controller & JSP View**:

| Konsep OOP / Pola Desain | Implementasi di Proyek |
| :--- | :--- |
| **Inheritance** | `Pengguna` &rarr; `Owner`, `Employee`, `Administrator`; `ItemInventori` &rarr; `Produk`, `BahanBaku`; `Transaksi` &rarr; `TransaksiPenjualan`, `CatatanKeuangan`; `Laporan` &rarr; `LaporanTransaksi`, `LaporanPenjualan`, `LaporanPemasukan`, `LaporanPengeluaran`, `LaporanStok`; `Dashboard` &rarr; `DashboardOwner`, `DashboardEmployee` |
| **Abstract Class** | `Pengguna`, `ItemInventori`, `Transaksi`, `Laporan`, `Dashboard` |
| **Interface** | `AturanInsight` diimplementasikan oleh `AturanStokMenipis`, `AturanProdukTerlaris`, `AturanTrenPenjualan`, dan `AturanPengeluaranMelebihiPemasukan` |
| **Polymorphism** | `getMenu()` dan `getHakAkses()` berbeda tiap peran; `Produk` dan `BahanBaku` diproses seragam lewat `ItemInventori`; `ambilData()` berbeda tiap subclass `Laporan`; `susun()` berbeda untuk `DashboardOwner` vs `DashboardEmployee`; `bolehDiubahLewatKeuangan()` mengunci `TransaksiPenjualan` dan mengizinkan `CatatanKeuangan` |
| **Encapsulation** | Atribut `private`/`protected` dengan validasi di method domain (`tambahStok`, `kurangiStok`, `sesuaikanStok` menjaga stok tidak pernah minus; kata sandi hanya disimpan sebagai SHA-256 + salt acak 32 karakter) |
| **Composition & Aggregation** | Komposisi: `TransaksiPenjualan` memiliki `DetailTransaksi`, `Resep` memiliki `ItemResep`. Agregasi: `Laporan` merangkum `BarisLaporan`, `UmkmAssistant` mengelola daftar `AturanInsight`, `ProdukManager` & `BahanManager` mengelola koleksi objek |
| **Design Patterns** | **Singleton** (`SesiLogin`), **Factory** (`LaporanFactory.buat()`, `Dashboard.untuk()`), **Template Method** (`Laporan.generate()`), **Strategy** (`AturanInsight` pada `UmkmAssistant`), **DAO + MVC** |

---

## Pembagian Tugas Kelompok 4

Pengembangan dikerjakan secara modular per fitur utuh (Model OOP, logika bisnis, DAO database, Servlet Controller, hingga halaman JSP):

| No | Anggota Kelompok | NIM | Fitur Tanggung Jawab | Kelas, DAO & Controller yang Dikerjakan |
| :-: | :--- | :--- | :--- | :--- |
| 1 | **Athaya Yazid Rosyidan S.** | `103092400039` | **Fitur 1: Manajemen Akun & Hak Akses** | `Pengguna` *(abstract)*, `Owner`, `Employee`, `Administrator`, `AuthService`, `PasswordHasher`, `SesiLogin`, `Periode`, `Role`, `Status`, `PenggunaDao`, `LoginServlet`, `LogoutServlet`, `GantiSandiServlet`, `AkunServlet`, `AuthFilter`, `login.jsp`, `akun.jsp`, `ganti-sandi.jsp` |
| 2 | **Muhammad Fathur Ilham.F** | `103092400063` | **Fitur 2: Produk & Stok** | `ItemInventori` *(abstract)*, `Produk`, `ProdukManager`, `KondisiStok`, `JenisPerubahan`, `ProdukDao`, `ProdukServlet`, `produk.jsp` |
| 3 | **Gabriel Tumbur M. Hutasoit** | `103092400079` | **Fitur 3: Bahan Baku & Resep** | `BahanBaku`, `ItemResep`, `Resep`, `BahanManager`, `BahanDao`, `ResepDao`, `BahanServlet`, `ResepServlet`, `bahan.jsp`, `resep.jsp` |
| 4 | **Muhammad Verrel Abyaz Nabeel Putra** | `103092400054` | **Fitur 4: Transaksi Penjualan & Struk** | `Transaksi` *(abstract)*, `TransaksiPenjualan`, `DetailTransaksi`, `MetodePembayaran`, `PengelolaTransaksi`, `Struk`, `JenisTransaksi`, `SumberTransaksi`, `JenisMetode`, `TransaksiDao`, `MetodePembayaranDao`, `KasirServlet`, `TransaksiServlet`, `kasir.jsp`, `transaksi.jsp`, `struk.jsp` |
| 5 | **Rafael Ibrani Sinata** | `103092400005` | **Fitur 5: Keuangan & Laporan** | `CatatanKeuangan`, `RingkasanKas`, `PengelolaKeuangan`, `BarisLaporan`, `Laporan` *(abstract)*, `LaporanTransaksi`, `LaporanPenjualan`, `LaporanPemasukan`, `LaporanPengeluaran`, `LaporanStok`, `LaporanFactory`, `JenisLaporan`, `KeuanganDao`, `KeuanganServlet`, `LaporanServlet`, `keuangan.jsp`, `laporan.jsp` |
| 6 | **Jecolin Orlando Tarigan** | `103092400059` | **Fitur 6: Dashboard, Analisis & UMKM Assistant** | `Dashboard` *(abstract)*, `DashboardOwner`, `DashboardEmployee`, `AnalisisData`, `HasilAnalisis`, `ProdukTerlaris`, `AturanInsight` *(interface)*, `AturanStokMenipis`, `AturanProdukTerlaris`, `AturanTrenPenjualan`, `AturanPengeluaranMelebihiPemasukan`, `UmkmAssistant`, `Insight`, `JenisInsight`, `DashboardServlet`, `AnalisisServlet`, `dashboard-owner.jsp`, `dashboard-employee.jsp`, `analisis.jsp` |

### Alur Kolaborasi & Integrasi Tim
1. **Tahap Fondasi & Kontrak Kelas**: Menyiapkan struktur proyek Maven Web, koneksi database (`KoneksiDatabase`), 9 enumeration bersama, serta mengunci signature kelas induk bersama (`Pengguna`, `Periode`, `ItemInventori`, `Transaksi`, `Laporan`, `AturanInsight`).
2. **Tahap Implementasi Fitur Paralel (Per Branch Git)**: Masing-masing anggota mengerjakan model, logika validasi, DAO JDBC, Servlet, dan JSP pada branch terpisah (`fitur-1-akun` hingga `fitur-6-dashboard`).
3. **Tahap Integrasi 1 (Alur Penjualan End-to-End)**: Menghubungkan `ProdukManager` (Fathur) dan `Resep` / `BahanManager` (Gabriel) ke dalam `PengelolaTransaksi` (Verrel) agar penjualan memotong stok produk dan bahan baku secara atomik.
4. **Tahap Integrasi 2 (Keuangan, Laporan & Insight)**: Menyambungkan `Transaksi` & `Periode` ke `PengelolaKeuangan` dan `LaporanFactory` (Rafael), lalu menghubungkan seluruh data operasional ke `AnalisisData`, `UmkmAssistant`, dan `Dashboard` (Jecolin).
5. **Tahap Pengujian & Stabilisasi**: Menulis unit test JUnit 5 dan menguji seluruh skenario hak akses peran serta alur bisnis di Apache Tomcat 9 + MySQL.

---

## Struktur Proyek

```text
umkm-assistant-java-web/
├── database/
│   └── umkm_assistant_pbo.sql          # Skema DDL 7 tabel + data awal Pisang Ijo Royo-Royo
├── pom.xml                             # Konfigurasi Maven WAR (Java 17, Servlet 4, JSTL, MySQL, JUnit 5)
└── src/
    ├── main/
    │   ├── java/com/kelompok4/umkm/
    │   │   ├── akun/                   # Fitur 1: Pengguna, Owner, Employee, Administrator, AuthService, SesiLogin, Periode
    │   │   ├── produk/                 # Fitur 2: ItemInventori, Produk, ProdukManager
    │   │   ├── bahan/                  # Fitur 3: BahanBaku, ItemResep, Resep, BahanManager
    │   │   ├── transaksi/              # Fitur 4: Transaksi, TransaksiPenjualan, DetailTransaksi, MetodePembayaran, PengelolaTransaksi, Struk
    │   │   ├── keuangan/               # Fitur 5: CatatanKeuangan, RingkasanKas, PengelolaKeuangan, Laporan*, LaporanFactory
    │   │   ├── analisis/               # Fitur 6: Dashboard*, AnalisisData, HasilAnalisis, AturanInsight*, UmkmAssistant, Insight
    │   │   ├── dao/                    # Akses database JDBC (PenggunaDao, ProdukDao, BahanDao, ResepDao, TransaksiDao, KeuanganDao, MetodePembayaranDao)
    │   │   ├── enums/                  # 9 Enumeration bersama
    │   │   ├── config/                 # KoneksiDatabase
    │   │   └── web/                    # Servlet Controllers, AuthFilter, EncodingFilter, WebHelper
    │   ├── resources/
    │   │   └── db.properties.example   # Template konfigurasi URL, username & password MySQL (salin ke db.properties)
    │   └── webapp/
    │       ├── assets/                 # CSS & JavaScript (tema Pisang Ijo gelap/terang)
    │       └── WEB-INF/
    │           ├── web.xml
    │           ├── umkm.tld            # Custom EL tag helper format Rupiah, qty, tanggal
    │           └── views/              # Seluruh halaman JSP MVC
    └── test/
        └── java/com/kelompok4/umkm/
            └── UmkmDomainTest.java     # Unit test JUnit 5 untuk seluruh fitur 1-6
```

---

## Teknologi yang Digunakan

- **Bahasa Pemrograman**: Java (kompatibel JDK 17+)
- **Arsitektur Web**: Java Servlet 4.0, JSP & JSTL 1.2 (MVC)
- **Server Aplikasi**: Apache Tomcat 9
- **Database**: MySQL (via JDBC `mysql-connector-j`)
- **Frontend**: HTML5, CSS3 (Tema Gelap & Terang), Bootstrap 5.3, JavaScript
- **Build & Testing**: Apache Maven & JUnit 5 (Jupiter)
- **IDE**: Apache NetBeans IDE

---

## Cara Menjalankan Proyek

### 1. Siapkan Database MySQL
Import skema dan data awal ke server MySQL lokal:
```bash
mysql -u root -p < database/umkm_assistant_pbo.sql
```
Lalu salin template konfigurasi database dan sesuaikan kredensial MySQL lokal pada file `src/main/resources/db.properties`:
```bash
cp src/main/resources/db.properties.example src/main/resources/db.properties
```
```properties
db.url=jdbc:mysql://127.0.0.1:3306/umkm_assistant_pbo?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta&characterEncoding=UTF-8
db.user=root
db.password=PASSWORD_MYSQL_ANDA
```

### 2. Build & Jalankan Unit Test (Maven / NetBeans)
Di terminal atau melalui **Apache NetBeans** (*Open Project* &rarr; pilih folder `umkm-assistant-java-web`):
```bash
mvn clean test package
```
Output paket aplikasi web akan terbentuk di `target/umkm-assistant.war`.

### 3. Deploy ke Apache Tomcat 9
Salin file `target/umkm-assistant.war` ke folder `webapps/` Apache Tomcat 9 (atau langsung tekan **Run** di Apache NetBeans dengan target server Tomcat 9):
```bash
cp target/umkm-assistant.war /path/ke/tomcat9/webapps/umkm-assistant.war
```
Kemudian akses aplikasi di browser:
```text
http://localhost:8080/umkm-assistant/
```

---

## Akun Demo Awal

| Username | Password | Peran | Keterangan |
| :--- | :--- | :--- | :--- |
| `owner` | `owner1234` | **Owner** | Akses penuh seluruh fitur bisnis & UMKM Assistant |
| `karyawan` | `karyawan1234` | **Employee** | Kasir, penyesuaian stok, pembelian bahan, laporan terbatas |
| `admin` | `admin1234` | **Administrator** | Khusus manajemen akun pengguna |
| `karyawan_baru` | `baru12345` | **Employee** | Akun baru yang belum pernah login (untuk uji hapus akun) |
