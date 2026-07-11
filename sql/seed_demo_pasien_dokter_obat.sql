-- Data contoh: pasien, dokter, obat — untuk import di phpMyAdmin ke database db_login.
-- Format ID mengikuti aplikasi (AutoId): PSN######, DKT######, OBT######.
-- Pakai INSERT IGNORE: jika primary key sudah ada, baris dilewati (tidak error).
-- Pastikan tabel tb_pasien, tb_dokter, tb_obat sudah ada (mis. dari db_login.sql).

SET NAMES utf8mb4;
USE db_login;

INSERT IGNORE INTO tb_pasien (id_pasien, nama_pasien, hp, alamat) VALUES
  ('PSN000001', 'Budi Santoso', '081234500001', 'Jl. Melati No. 10, Bandung'),
  ('PSN000002', 'Siti Aminah', '081234500002', 'Jl. Kenanga 5, Bandung'),
  ('PSN000003', 'Ahmad Wijaya', '081234500003', 'Perumahan Taman Asri Blok C/12, Cimahi'),
  ('PSN000004', 'Rina Kusuma', '081234500004', 'Jl. Sudirman No. 88, Bandung'),
  ('PSN000005', 'Eko Prasetyo', '081234500005', 'Jl. Cendrawasih 22, Bandung'),
  ('PSN000006', 'Dewi Lestari', '081234500006', 'Komplek Griya Indah A3, Bandung'),
  ('PSN000007', 'Hendra Gunawan', '081234500007', 'Jl. Pajajaran No. 45, Bandung');

INSERT IGNORE INTO tb_dokter (id_dokter, nama_dokter, jabatan, hp, alamat) VALUES
  ('DKT000001', 'dr. Andi Permana, Sp.PD', 'Dokter Spesialis Penyakit Dalam', '081255500001', 'Jl. Diponegoro 15, Bandung'),
  ('DKT000002', 'dr. Maya Kartika, Sp.An', 'Dokter Spesialis Anestesi', '081255500002', 'Jl. Asia Afrika 30, Bandung'),
  ('DKT000003', 'dr. Bambang Setiawan', 'Dokter Umum', '081255500003', 'Jl. Braga 8, Bandung'),
  ('DKT000004', 'dr. Citra Anggraini, Sp.PD', 'Dokter Spesialis Penyakit Dalam', '081255500004', 'Jl. Gatot Subroto 101, Bandung'),
  ('DKT000005', 'dr. Fajar Nugroho, Sp.B', 'Dokter Spesialis Bedah', '081255500005', 'Jl. Soekarno-Hatta 200, Bandung');

INSERT IGNORE INTO tb_obat (kode_obat, nama_obat, jenis_obat, stok_obat, harga_obat) VALUES
  ('OBT000001', 'Paracetamol 500 mg', 'Tablet', 500, 500),
  ('OBT000002', 'Amoxicillin 500 mg', 'Kapsul', 200, 3500),
  ('OBT000003', 'Ibuprofen 400 mg', 'Tablet', 300, 2500),
  ('OBT000004', 'Omeprazole 20 mg', 'Kapsul', 150, 6000),
  ('OBT000005', 'Cetirizine 10 mg', 'Tablet', 250, 1500),
  ('OBT000006', 'Antasida DOEN', 'Sirup', 80, 12000),
  ('OBT000007', 'Vitamin B Complex', 'Tablet', 400, 2000),
  ('OBT000008', 'Salbutamol Inhaler', 'Inhaler', 40, 85000),
  ('OBT000009', 'Loperamide 2 mg', 'Tablet', 180, 1000),
  ('OBT000010', 'Betadine Solution 15 ml', 'Cairan topikal', 60, 18000);
