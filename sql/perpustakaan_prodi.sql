-- =====================================================================
-- Sistem Informasi Perpustakaan Prodi (UAS PBO SOB213, NIM akhir 2)
-- MySQL 8 / MariaDB, engine InnoDB
-- Login awal: username admin, password admin123 (disimpan sebagai SHA-256)
-- =====================================================================
DROP DATABASE IF EXISTS perpustakaan_prodi;
CREATE DATABASE perpustakaan_prodi CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE perpustakaan_prodi;

-- ---------------------------------------------------------------------
-- 1. PETUGAS
-- ---------------------------------------------------------------------
CREATE TABLE petugas (
    id        INT          NOT NULL AUTO_INCREMENT,
    username  VARCHAR(30)  NOT NULL,
    password  VARCHAR(64)  NOT NULL,
    nama      VARCHAR(100) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_petugas_username (username)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 2. ANGGOTA (kolom jenis: MAHASISWA / DOSEN)
-- ---------------------------------------------------------------------
CREATE TABLE anggota (
    id      INT          NOT NULL AUTO_INCREMENT,
    jenis   ENUM('MAHASISWA','DOSEN') NOT NULL,
    nama    VARCHAR(100) NOT NULL,
    no_hp   VARCHAR(20)  NOT NULL,
    nim     VARCHAR(20)  NULL,
    prodi   VARCHAR(60)  NULL,
    nidn    VARCHAR(20)  NULL,
    unit    VARCHAR(60)  NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_anggota_nim (nim),
    UNIQUE KEY uk_anggota_nidn (nidn)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 3. KOLEKSI (kolom jenis: BUKU / SKRIPSI)
-- ---------------------------------------------------------------------
CREATE TABLE koleksi (
    id      INT          NOT NULL AUTO_INCREMENT,
    jenis   ENUM('BUKU','SKRIPSI') NOT NULL,
    kode    VARCHAR(20)  NOT NULL,
    judul   VARCHAR(200) NOT NULL,
    stok    INT          NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_koleksi_kode (kode)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 4. PEMINJAMAN (header)
-- ---------------------------------------------------------------------
CREATE TABLE peminjaman (
    id             INT         NOT NULL AUTO_INCREMENT,
    no_peminjaman  VARCHAR(25) NOT NULL,
    tanggal        DATE        NOT NULL,
    id_anggota     INT         NOT NULL,
    id_petugas     INT         NOT NULL,
    status         ENUM('DIPINJAM','KEMBALI') NOT NULL DEFAULT 'DIPINJAM',
    PRIMARY KEY (id),
    UNIQUE KEY uk_peminjaman_no (no_peminjaman),
    KEY idx_peminjaman_tanggal (tanggal),
    CONSTRAINT fk_pinjam_anggota FOREIGN KEY (id_anggota)
        REFERENCES anggota (id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_pinjam_petugas FOREIGN KEY (id_petugas)
        REFERENCES petugas (id) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 5. DETAIL_PEMINJAMAN
-- ---------------------------------------------------------------------
CREATE TABLE detail_peminjaman (
    id             INT  NOT NULL AUTO_INCREMENT,
    id_peminjaman  INT  NOT NULL,
    id_koleksi     INT  NOT NULL,
    jumlah         INT  NOT NULL,
    tgl_kembali    DATE NULL,
    denda          INT  NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT fk_detail_peminjaman FOREIGN KEY (id_peminjaman)
        REFERENCES peminjaman (id) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_detail_koleksi FOREIGN KEY (id_koleksi)
        REFERENCES koleksi (id) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- =====================================================================
-- DATA CONTOH
-- =====================================================================
INSERT INTO petugas (id, username, password, nama) VALUES
(1, 'admin', SHA2('admin123', 256), 'Petugas Perpustakaan');

INSERT INTO anggota (id, jenis, nama, no_hp, nim, prodi, nidn, unit) VALUES
(1, 'MAHASISWA', 'Andi Prasetyo',        '081234567801', '202352001', 'Sistem Informasi', NULL, NULL),
(2, 'MAHASISWA', 'Budi Santoso',         '081234567802', '202352002', 'Sistem Informasi', NULL, NULL),
(3, 'MAHASISWA', 'Citra Lestari',        '081234567803', '202352003', 'Sistem Informasi', NULL, NULL),
(4, 'DOSEN',     'Dr. Siti Nurhaliza',   '081234567804', NULL, NULL, '0601018801', 'Prodi Sistem Informasi'),
(5, 'DOSEN',     'Rudi Hartono, M.Kom.', '081234567805', NULL, NULL, '0612057502', 'Prodi Sistem Informasi');

-- Nilai stok adalah stok saat ini (sudah dikurangi pinjaman yang belum kembali)
INSERT INTO koleksi (id, jenis, kode, judul, stok) VALUES
(1, 'BUKU',    'BK001', 'Pemrograman Java Dasar',                10),
(2, 'BUKU',    'BK002', 'Basis Data MySQL',                       8),
(3, 'BUKU',    'BK003', 'Rekayasa Perangkat Lunak',               6),
(4, 'SKRIPSI', 'SK001', 'Sistem Informasi Akademik Berbasis Web', 2),
(5, 'SKRIPSI', 'SK002', 'Analisis Sistem E-Commerce UMKM',        3);

INSERT INTO peminjaman (id, no_peminjaman, tanggal, id_anggota, id_petugas, status) VALUES
(1, 'PJM-20261201-001', '2026-12-01', 1, 1, 'KEMBALI'),
(2, 'PJM-20261205-002', '2026-12-05', 4, 1, 'DIPINJAM'),
(3, 'PJM-20261210-003', '2026-12-10', 2, 1, 'DIPINJAM');

-- Transaksi 1 dikembalikan 06 Des (terlambat 2 hari):
--   BK001 1 x 2 hari x 2.000 = 4.000 ; SK001 1 x 2 hari x 5.000 = 10.000
INSERT INTO detail_peminjaman (id, id_peminjaman, id_koleksi, jumlah, tgl_kembali, denda) VALUES
(1, 1, 1, 1, '2026-12-06',  4000),
(2, 1, 4, 1, '2026-12-06', 10000),
(3, 2, 2, 2, NULL, 0),
(4, 2, 3, 1, NULL, 0),
(5, 3, 5, 1, NULL, 0);