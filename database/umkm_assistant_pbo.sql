-- ============================================================================
-- Schema & Seed Database: UMKM Assistant (Pisang Ijo Royo-Royo)
-- Tugas Besar Pemrograman Berorientasi Objek - Kelompok 4 (Telkom University)
-- Mengacu pada ERD & Data Dictionary UMKM Assistant
-- ============================================================================

CREATE DATABASE IF NOT EXISTS umkm_assistant_pbo
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE umkm_assistant_pbo;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS detail_transaksi;
DROP TABLE IF EXISTS transaksi;
DROP TABLE IF EXISTS metode_pembayaran;
DROP TABLE IF EXISTS resep;
DROP TABLE IF EXISTS bahan_baku;
DROP TABLE IF EXISTS produk;
DROP TABLE IF EXISTS pengguna;
SET FOREIGN_KEY_CHECKS = 1;

-- 1. Tabel D1: PENGGUNA
CREATE TABLE pengguna (
    id_pengguna INT UNSIGNED NOT NULL AUTO_INCREMENT,
    nama_pengguna VARCHAR(30) NOT NULL,
    kata_sandi CHAR(64) NOT NULL,
    salt CHAR(32) NOT NULL,
    nama_lengkap VARCHAR(100) NOT NULL,
    role ENUM('Owner', 'Employee', 'Administrator') NOT NULL,
    status ENUM('Aktif', 'Nonaktif') NOT NULL DEFAULT 'Aktif',
    terakhir_login DATETIME NULL,
    dibuat_pada DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    diubah_pada DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id_pengguna),
    UNIQUE KEY uq_pengguna_username (nama_pengguna)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. Tabel D2: PRODUK
CREATE TABLE produk (
    id_produk INT UNSIGNED NOT NULL AUTO_INCREMENT,
    nama_produk VARCHAR(100) NOT NULL,
    harga_satuan DECIMAL(12,2) NOT NULL,
    satuan VARCHAR(20) NOT NULL,
    stok INT NOT NULL DEFAULT 0,
    batas_minimum INT NOT NULL DEFAULT 0,
    status ENUM('Aktif', 'Nonaktif') NOT NULL DEFAULT 'Aktif',
    stok_awal INT NOT NULL DEFAULT 0,
    stok_masuk INT NOT NULL DEFAULT 0,
    stok_keluar INT NOT NULL DEFAULT 0,
    jenis_perubahan ENUM('Stok Awal', 'Penjualan', 'Pembatalan', 'Perubahan Transaksi', 'Penyesuaian') NOT NULL DEFAULT 'Stok Awal',
    jumlah_perubahan INT NOT NULL DEFAULT 0,
    alasan_perubahan VARCHAR(255) NULL,
    waktu_perubahan DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    diubah_oleh INT UNSIGNED NOT NULL,
    PRIMARY KEY (id_produk),
    KEY idx_produk_status (status),
    CONSTRAINT fk_produk_pengguna FOREIGN KEY (diubah_oleh) REFERENCES pengguna (id_pengguna)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Tabel D2: BAHAN_BAKU
CREATE TABLE bahan_baku (
    id_bahan INT UNSIGNED NOT NULL AUTO_INCREMENT,
    nama_bahan VARCHAR(100) NOT NULL,
    satuan VARCHAR(20) NOT NULL,
    stok DECIMAL(12,3) NOT NULL DEFAULT 0.000,
    stok_awal DECIMAL(12,3) NOT NULL DEFAULT 0.000,
    stok_masuk DECIMAL(12,3) NOT NULL DEFAULT 0.000,
    stok_keluar DECIMAL(12,3) NOT NULL DEFAULT 0.000,
    batas_minimum DECIMAL(12,3) NOT NULL DEFAULT 0.000,
    status ENUM('Aktif', 'Nonaktif') NOT NULL DEFAULT 'Aktif',
    jenis_perubahan ENUM('Stok Awal', 'Pembelian', 'Pemakaian', 'Perubahan Transaksi', 'Pembatalan', 'Penyesuaian') NOT NULL DEFAULT 'Stok Awal',
    jumlah_perubahan DECIMAL(12,3) NOT NULL DEFAULT 0.000,
    alasan_perubahan VARCHAR(255) NULL,
    waktu_perubahan DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    diubah_oleh INT UNSIGNED NOT NULL,
    PRIMARY KEY (id_bahan),
    UNIQUE KEY uq_bahan_nama (nama_bahan),
    KEY idx_bahan_status (status),
    CONSTRAINT fk_bahan_pengguna FOREIGN KEY (diubah_oleh) REFERENCES pengguna (id_pengguna)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Tabel D2: RESEP
CREATE TABLE resep (
    id_resep INT UNSIGNED NOT NULL AUTO_INCREMENT,
    id_produk INT UNSIGNED NOT NULL,
    id_bahan INT UNSIGNED NOT NULL,
    jumlah_per_porsi DECIMAL(12,3) NOT NULL,
    PRIMARY KEY (id_resep),
    UNIQUE KEY uq_resep_produk_bahan (id_produk, id_bahan),
    CONSTRAINT fk_resep_produk FOREIGN KEY (id_produk) REFERENCES produk (id_produk)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_resep_bahan FOREIGN KEY (id_bahan) REFERENCES bahan_baku (id_bahan)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. Tabel D3: METODE_PEMBAYARAN
CREATE TABLE metode_pembayaran (
    id_metode_pembayaran INT UNSIGNED NOT NULL AUTO_INCREMENT,
    nama_metode VARCHAR(50) NOT NULL,
    jenis ENUM('Tunai', 'Non-Tunai') NOT NULL,
    keterangan VARCHAR(255) NULL,
    status ENUM('Aktif', 'Nonaktif') NOT NULL DEFAULT 'Aktif',
    PRIMARY KEY (id_metode_pembayaran),
    UNIQUE KEY uq_metode_nama (nama_metode)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. Tabel D3: TRANSAKSI
CREATE TABLE transaksi (
    id_transaksi INT UNSIGNED NOT NULL AUTO_INCREMENT,
    tanggal DATETIME NOT NULL,
    jenis ENUM('Pemasukan', 'Pengeluaran') NOT NULL,
    kategori VARCHAR(50) NOT NULL,
    sumber ENUM('Penjualan', 'Manual') NOT NULL,
    total DECIMAL(14,2) NOT NULL,
    keterangan VARCHAR(255) NULL,
    id_metode_pembayaran INT UNSIGNED NOT NULL,
    id_pengguna INT UNSIGNED NOT NULL,
    jenis_insight ENUM('Stok Menipis', 'Pengeluaran Melebihi Pemasukan') NULL,
    pesan_insight TEXT NULL,
    rekomendasi VARCHAR(255) NULL,
    PRIMARY KEY (id_transaksi),
    KEY idx_transaksi_tanggal (tanggal),
    KEY idx_transaksi_sumber (sumber),
    CONSTRAINT fk_transaksi_metode FOREIGN KEY (id_metode_pembayaran) REFERENCES metode_pembayaran (id_metode_pembayaran)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_transaksi_pengguna FOREIGN KEY (id_pengguna) REFERENCES pengguna (id_pengguna)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 7. Tabel D3: DETAIL_TRANSAKSI
CREATE TABLE detail_transaksi (
    id_detail INT UNSIGNED NOT NULL AUTO_INCREMENT,
    id_transaksi INT UNSIGNED NOT NULL,
    id_produk INT UNSIGNED NOT NULL,
    jumlah INT NOT NULL,
    harga_satuan DECIMAL(12,2) NOT NULL,
    subtotal DECIMAL(14,2) NOT NULL,
    PRIMARY KEY (id_detail),
    UNIQUE KEY uq_detail_trx_produk (id_transaksi, id_produk),
    CONSTRAINT fk_detail_transaksi FOREIGN KEY (id_transaksi) REFERENCES transaksi (id_transaksi)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_detail_produk FOREIGN KEY (id_produk) REFERENCES produk (id_produk)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- DATA AWAL (SEEDER PISANG IJO ROYO-ROYO)
-- Password demo:
--   owner / owner1234
--   karyawan / karyawan1234
--   admin / admin1234
--   karyawan_baru / baru12345 (belum pernah login -> bisa diuji hapus akun)
-- ============================================================================

INSERT INTO pengguna (id_pengguna, nama_pengguna, kata_sandi, salt, nama_lengkap, role, status, terakhir_login, dibuat_pada, diubah_pada) VALUES
(1, 'owner', 'd8232b4cfa666bfaa3e1d5e515cef2fcb5ea0f330a11068be9836b9c39c08774', 'a1b2c3d4e5f60718293a4b5c6d7e8f90', 'Mas Fathur (Owner)', 'Owner', 'Aktif', DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 35 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY)),
(2, 'karyawan', '505f6d6d1300310af3df1b35f5ff8d8977c5bbf3112995a512a89b704a1773be', '11223344556677889900aabbccddeeff', 'Rafael Ibrani', 'Employee', 'Aktif', DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 35 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY)),
(3, 'admin', '915d77022fe968b1d77293a367b911cff7954dcb7a664f986499321061b25b24', 'ffeeddccbbaa99887766554433221100', 'Athaya Admin', 'Administrator', 'Aktif', DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 35 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY)),
(4, 'karyawan_baru', 'ef4df34fe9a5b9870b87c9f8b2a531f09836db53c8f902aeedf7c470426fa202', '0f1e2d3c4b5a69788796a5b4c3d2e1f0', 'Dimas (Akun Baru)', 'Employee', 'Aktif', NULL, DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY));

INSERT INTO metode_pembayaran (id_metode_pembayaran, nama_metode, jenis, keterangan, status) VALUES
(1, 'Tunai', 'Tunai', 'Pembayaran uang tunai di kasir', 'Aktif'),
(2, 'QRIS', 'Non-Tunai', 'Pembayaran QRIS statis toko', 'Aktif'),
(3, 'Transfer Bank', 'Non-Tunai', 'Transfer rekening BCA/Mandiri usaha', 'Aktif');

INSERT INTO produk (id_produk, nama_produk, harga_satuan, satuan, stok, batas_minimum, status, stok_awal, stok_masuk, stok_keluar, jenis_perubahan, jumlah_perubahan, alasan_perubahan, waktu_perubahan, diubah_oleh) VALUES
(1, 'Pisang Ijo Original', 12000.00, 'porsi', 28, 5, 'Aktif', 35, 0, 7, 'Penjualan', -2, 'Penjualan kasir', NOW(), 2),
(2, 'Pisang Ijo Keju', 15000.00, 'porsi', 24, 5, 'Aktif', 30, 0, 6, 'Penjualan', -1, 'Penjualan kasir', NOW(), 2),
(3, 'Pisang Ijo Susu Cokelat', 16000.00, 'porsi', 18, 5, 'Aktif', 20, 0, 2, 'Penjualan', -2, 'Penjualan kasir', DATE_SUB(NOW(), INTERVAL 4 DAY), 2),
(4, 'Es Teh Manis', 5000.00, 'gelas', 40, 10, 'Aktif', 40, 0, 0, 'Stok Awal', 40, 'Stok awal pembukaan', DATE_SUB(NOW(), INTERVAL 30 DAY), 1),
(5, 'Es Kelapa Muda', 8000.00, 'gelas', 0, 5, 'Nonaktif', 0, 0, 0, 'Stok Awal', 0, 'Menu musiman nonaktif', DATE_SUB(NOW(), INTERVAL 30 DAY), 1),
(6, 'Pisang Ijo Musiman', 10000.00, 'porsi', 4, 5, 'Aktif', 4, 0, 0, 'Stok Awal', 4, 'Stok terbatas', DATE_SUB(NOW(), INTERVAL 10 DAY), 1);

INSERT INTO bahan_baku (id_bahan, nama_bahan, satuan, stok, stok_awal, stok_masuk, stok_keluar, batas_minimum, status, jenis_perubahan, jumlah_perubahan, alasan_perubahan, waktu_perubahan, diubah_oleh) VALUES
(1, 'Pisang Raja', 'buah', 85.000, 100.000, 0.000, 15.000, 20.000, 'Aktif', 'Pemakaian', -3.000, 'Pemakaian resep penjualan', NOW(), 2),
(2, 'Tepung Beras', 'kg', 4.550, 5.000, 0.000, 0.450, 1.000, 'Aktif', 'Pemakaian', -0.090, 'Pemakaian resep penjualan', NOW(), 2),
(3, 'Santan Kental', 'liter', 2.550, 3.000, 0.000, 0.450, 0.500, 'Aktif', 'Pemakaian', -0.090, 'Pemakaian resep penjualan', NOW(), 2),
(4, 'Pewarna Pandan', 'ml', 85.000, 100.000, 0.000, 15.000, 20.000, 'Aktif', 'Pemakaian', -3.000, 'Pemakaian resep penjualan', NOW(), 2),
(5, 'Gula Pasir', 'kg', 2.775, 3.000, 0.000, 0.225, 0.500, 'Aktif', 'Pemakaian', -0.045, 'Pemakaian resep penjualan', NOW(), 2),
(6, 'Susu Kental Manis', 'sachet', 4.000, 4.000, 0.000, 0.000, 5.000, 'Aktif', 'Stok Awal', 4.000, 'Input stok awal bahan baku', DATE_SUB(NOW(), INTERVAL 30 DAY), 1),
(7, 'Keju Parut', 'gram', 320.000, 500.000, 0.000, 180.000, 100.000, 'Aktif', 'Pemakaian', -30.000, 'Pemakaian resep penjualan', NOW(), 2),
(8, 'Sirup Cokelat', 'ml', 480.000, 600.000, 0.000, 120.000, 100.000, 'Aktif', 'Pemakaian', -120.000, 'Pemakaian resep penjualan', DATE_SUB(NOW(), INTERVAL 4 DAY), 2),
(9, 'Es Batu', 'kg', 5.000, 5.000, 0.000, 0.000, 1.000, 'Aktif', 'Stok Awal', 5.000, 'Input stok awal bahan baku', DATE_SUB(NOW(), INTERVAL 30 DAY), 1),
(10, 'Daun Pandan', 'lembar', 5.000, 5.000, 0.000, 0.000, 5.000, 'Aktif', 'Stok Awal', 5.000, 'Input stok awal bahan baku', DATE_SUB(NOW(), INTERVAL 30 DAY), 1),
(11, 'Kelapa Muda', 'buah', 0.000, 0.000, 0.000, 0.000, 5.000, 'Nonaktif', 'Stok Awal', 0.000, 'Stok kosong / belum musim', DATE_SUB(NOW(), INTERVAL 30 DAY), 1);

-- Resep Produk
INSERT INTO resep (id_produk, id_bahan, jumlah_per_porsi) VALUES
-- Produk 1: Pisang Ijo Original
(1, 1, 1.000), (1, 2, 0.030), (1, 3, 0.030), (1, 4, 1.000), (1, 5, 0.015),
-- Produk 2: Pisang Ijo Keju
(2, 1, 1.000), (2, 2, 0.030), (2, 3, 0.030), (2, 4, 1.000), (2, 5, 0.015), (2, 7, 30.000),
-- Produk 3: Pisang Ijo Susu Cokelat
(3, 1, 1.000), (3, 2, 0.030), (3, 3, 0.030), (3, 4, 1.000), (3, 5, 0.015), (3, 8, 60.000),
-- Produk 4: Es Teh Manis
(4, 5, 0.010), (4, 9, 0.100),
-- Produk 6: Pisang Ijo Musiman
(6, 1, 1.000), (6, 2, 0.030), (6, 3, 0.030), (6, 5, 0.015);

-- Transaksi Penjualan & Catatan Keuangan Manual
INSERT INTO transaksi (id_transaksi, tanggal, jenis, kategori, sumber, total, keterangan, id_metode_pembayaran, id_pengguna, jenis_insight, pesan_insight, rekomendasi) VALUES
(1, DATE_SUB(NOW(), INTERVAL 35 DAY), 'Pemasukan', 'Penjualan', 'Penjualan', 24000.00, 'Penjualan bulan sebelumnya', 1, 2, NULL, NULL, NULL),
(2, DATE_FORMAT(NOW(), '%Y-%m-01 09:30:00'), 'Pemasukan', 'Modal', 'Manual', 2000000.00, 'Setoran modal operasional warung', 3, 1, NULL, NULL, NULL),
(3, DATE_SUB(NOW(), INTERVAL 4 DAY), 'Pemasukan', 'Penjualan', 'Penjualan', 68000.00, 'Penjualan kasir harian', 1, 2, NULL, NULL, NULL),
(4, DATE_SUB(NOW(), INTERVAL 3 DAY), 'Pengeluaran', 'Listrik', 'Manual', 350000.00, 'Tagihan listrik bulanan warung', 1, 1, NULL, NULL, NULL),
(5, DATE_SUB(NOW(), INTERVAL 2 DAY), 'Pemasukan', 'Penjualan', 'Penjualan', 75000.00, 'Penjualan kasir paket keju', 2, 2, NULL, NULL, NULL),
(6, DATE_SUB(NOW(), INTERVAL 1 DAY), 'Pengeluaran', 'Bahan Baku', 'Manual', 185000.00, 'Belanja pisang raja, tepung beras, dan santan', 1, 1, NULL, NULL, NULL),
(7, NOW(), 'Pemasukan', 'Penjualan', 'Penjualan', 39000.00, 'Penjualan hari ini', 2, 2, 'Stok Menipis', 'Stok menipis pada produk Pisang Ijo Musiman (4 porsi) serta bahan Susu Kental Manis (4 sachet) dan Daun Pandan (5 lembar).', 'Segera lakukan restok produk/bahan menipis dan catat pembelian bahan baku.');

INSERT INTO detail_transaksi (id_transaksi, id_produk, jumlah, harga_satuan, subtotal) VALUES
(1, 1, 2, 12000.00, 24000.00),
(3, 1, 3, 12000.00, 36000.00),
(3, 3, 2, 16000.00, 32000.00),
(5, 2, 5, 15000.00, 75000.00),
(7, 1, 2, 12000.00, 24000.00),
(7, 2, 1, 15000.00, 15000.00);
