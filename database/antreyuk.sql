-- =========================================================
-- Database AntreYuk
-- Satu database untuk aplikasi Admin dan Pasien.
-- Import: buka phpMyAdmin / HeidiSQL lalu jalankan file ini,
-- atau lewat terminal: mysql -u root < database/antreyuk.sql
-- =========================================================

CREATE DATABASE IF NOT EXISTS antreyuk;
USE antreyuk;

-- Tabel pengguna: menyimpan akun admin dan pasien
CREATE TABLE IF NOT EXISTS pengguna (
    id_pengguna INT AUTO_INCREMENT PRIMARY KEY,
    nama        VARCHAR(100) NOT NULL,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(100) NOT NULL,
    no_telepon  VARCHAR(20),
    role        ENUM('ADMIN', 'PASIEN') NOT NULL
);

-- Tabel antrean: nomor antrean Poli Umum, urut per hari
CREATE TABLE IF NOT EXISTS antrean (
    id_antrean      INT AUTO_INCREMENT PRIMARY KEY,
    id_pasien       INT NOT NULL,
    nomor_antrean   INT NOT NULL,
    tanggal_antrean DATE NOT NULL,
    status_antrean  ENUM('MENUNGGU', 'DIPANGGIL', 'SEDANG_DILAYANI', 'SELESAI') NOT NULL DEFAULT 'MENUNGGU',
    hadir           BOOLEAN NOT NULL DEFAULT FALSE,
    waktu_daftar    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_pasien) REFERENCES pengguna(id_pengguna),
    UNIQUE (tanggal_antrean, nomor_antrean)
);

-- Akun awal
-- Admin  : admin / admin123
-- Pasien : budi  / budi123
INSERT INTO pengguna (nama, username, password, no_telepon, role) VALUES
('Admin Klinik', 'admin', 'admin123', NULL, 'ADMIN'),
('Budi Santoso', 'budi', 'budi123', '081234567890', 'PASIEN')
ON DUPLICATE KEY UPDATE username = VALUES(username);
