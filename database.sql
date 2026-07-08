-- Buat Database
CREATE DATABASE IF NOT EXISTS db_sate_maranggi;
USE db_sate_maranggi;

-- Tabel Users
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(50) NOT NULL,
    role VARCHAR(20) NOT NULL
);

-- Data Awal Users
INSERT INTO users (username, password, role) VALUES 
('admin', '123', 'Admin'),
('kasir', '123', 'Kasir'),
('pemilik', '123', 'Pemilik');

-- Tabel Bahan Baku
CREATE TABLE IF NOT EXISTS bahan_baku (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    stok INT NOT NULL,
    harga INT NOT NULL
);

-- Data Awal Bahan Baku
INSERT INTO bahan_baku (nama, stok, harga) VALUES 
('Daging Sapi', 50, 120000),
('Bumbu Maranggi', 20, 30000),
('Kecap', 15, 25000),
('Arang', 10, 15000);

-- Tabel Menu Makanan
CREATE TABLE IF NOT EXISTS menu_makanan (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    harga INT NOT NULL
);

-- Data Awal Menu Makanan
INSERT INTO menu_makanan (nama, harga) VALUES 
('Sate Maranggi Original', 30000),
('Sate Maranggi Jumbo', 40000),
('Nasi', 5000),
('Es Teh', 5000),
('Air Mineral', 4000);

-- Tabel Transaksi (Laporan Harian)
CREATE TABLE IF NOT EXISTS transaksi (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama_pembeli VARCHAR(100) NOT NULL,
    subtotal INT NOT NULL,
    diskon INT NOT NULL DEFAULT 0,
    pajak INT NOT NULL DEFAULT 0,
    total_bayar INT NOT NULL,
    tanggal TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tabel Laporan Pengeluaran (Bahan Baku)
CREATE TABLE IF NOT EXISTS pengeluaran (
    id INT AUTO_INCREMENT PRIMARY KEY,
    keterangan VARCHAR(200) NOT NULL,
    jumlah_pengeluaran INT NOT NULL,
    tanggal TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Data Awal Pengeluaran (Untuk Laporan Pemilik)
INSERT INTO pengeluaran (keterangan, jumlah_pengeluaran, tanggal) VALUES 
('Beli Daging Sapi', 700000, '2026-06-01 08:00:00'),
('Beli Bumbu & Kecap', 200000, '2026-06-02 08:00:00');

-- Data Awal Transaksi Pemasukan (Simulasi untuk laporan Pemilik)
INSERT INTO transaksi (nama_pembeli, subtotal, diskon, pajak, total_bayar, tanggal) VALUES 
('Pelanggan 1', 100000, 5000, 9500, 104500, '2026-06-01 12:00:00'),
('Pelanggan 2', 50000, 0, 5000, 55000, '2026-06-01 13:00:00');
