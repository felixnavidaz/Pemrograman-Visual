-- Banyak data contoh perawat + obat untuk uji SIM rawat inap (import ke db_login).
-- INSERT IGNORE: tidak menimpa baris yang sudah ada dengan PK sama.
-- Pastikan tabel tb_perawat & tb_obat sudah ada (db_login.sql).

SET NAMES utf8mb4;
USE db_login;

INSERT IGNORE INTO tb_perawat (id_perawat, nama_perawat, no_hp, alamat) VALUES
  ('PRW000001', 'Nurhaliza Wijaya', '081300000001', 'Jl. Setiabudi 1, Bandung'),
  ('PRW000002', 'Rudi Hartono', '081300000002', 'Jl. Cihampelas 45, Bandung'),
  ('PRW000003', 'Melati Sari', '081300000003', 'Komplek Anggrek B2, Bandung'),
  ('PRW000004', 'Agus Pratama', '081300000004', 'Jl. Pasteur 12, Bandung'),
  ('PRW000005', 'Fitri Handayani', '081300000005', 'Perum Griya Asri C10, Cimahi'),
  ('PRW000006', 'Yoga Mahendra', '081300000006', 'Jl. Soekarno-Hatta 400, Bandung'),
  ('PRW000007', 'Lina Marlina', '081300000007', 'Jl. Braga 3, Bandung'),
  ('PRW000008', 'Hadi Susanto', '081300000008', 'Jl. Asia Afrika 90, Bandung'),
  ('PRW000009', 'Salsa Nabila', '081300000009', 'Jl. Dago 55, Bandung'),
  ('PRW000010', 'Taufik Ramadhan', '081300000010', 'Jl. Riau 22, Bandung');

INSERT IGNORE INTO tb_obat (kode_obat, nama_obat, jenis_obat, stok_obat, harga_obat) VALUES
  ('OBT000011', 'Sanmol Forte 650 mg', 'Tablet', 400, 1200),
  ('OBT000012', 'Bisolvon Sirup 50 ml', 'Sirup', 120, 45000),
  ('OBT000013', 'CTM 4 mg', 'Tablet', 350, 800),
  ('OBT000014', 'Mefenamic Acid 500 mg', 'Kapsul', 280, 2200),
  ('OBT000015', 'Ranitidine 150 mg', 'Tablet', 200, 3500),
  ('OBT000016', 'Dextromethorphan Sirup', 'Sirup', 90, 28000),
  ('OBT000017', 'Trolit 4 mg', 'Tablet', 220, 1500),
  ('OBT000018', 'Amlodipine 5 mg', 'Tablet', 310, 4500),
  ('OBT000019', 'Losartan 50 mg', 'Tablet', 270, 5500),
  ('OBT000020', 'Metformin 500 mg', 'Tablet', 500, 1800),
  ('OBT000021', 'Glibenclamide 5 mg', 'Tablet', 180, 1200),
  ('OBT000022', 'Simvastatin 20 mg', 'Tablet', 240, 6500),
  ('OBT000023', 'Aspirin 80 mg', 'Tablet', 600, 900),
  ('OBT000024', 'Diclofenac Sodium 50 mg', 'Tablet', 190, 2500),
  ('OBT000025', 'Dexamethasone 0.5 mg', 'Tablet', 160, 800),
  ('OBT000026', 'Prednisone 5 mg', 'Tablet', 140, 1100),
  ('OBT000027', 'Clindamycin 300 mg', 'Kapsul', 95, 12000),
  ('OBT000028', 'Azithromycin 500 mg', 'Tablet', 85, 25000),
  ('OBT000029', 'Clarithromycin 500 mg', 'Tablet', 75, 32000),
  ('OBT000030', 'Fluconazole 150 mg', 'Kapsul', 60, 15000),
  ('OBT000031', 'Ketoconazole Cream 10 g', 'Salep', 100, 22000),
  ('OBT000032', 'Gentamicin Salep', 'Salep', 80, 18000),
  ('OBT000033', 'Tetes Mata Visine', 'Tetes', 70, 35000),
  ('OBT000034', 'Tetes Telinga Otopain', 'Tetes', 45, 42000),
  ('OBT000035', 'ORS Oralit', 'Serbuk', 300, 2500),
  ('OBT000036', 'Entrostop', 'Tablet', 250, 3500),
  ('OBT000037', 'Diapet', 'Tablet', 200, 4000),
  ('OBT000038', 'Mylanta Double Action', 'Tablet', 180, 8500),
  ('OBT000039', 'Polysilane', 'Tablet', 150, 6000),
  ('OBT000040', 'Sucralfate 500 mg', 'Tablet', 110, 9000),
  ('OBT000041', 'Dulcolax 5 mg', 'Tablet', 170, 4500),
  ('OBT000042', 'Bisacodyl 5 mg', 'Tablet', 130, 3000),
  ('OBT000043', 'Insulin R 10 ml', 'Injeksi', 35, 125000),
  ('OBT000044', 'Glimepiride 2 mg', 'Tablet', 140, 5500),
  ('OBT000045', 'Furosemide 40 mg', 'Tablet', 160, 1500),
  ('OBT000046', 'Spironolactone 25 mg', 'Tablet', 120, 3500),
  ('OBT000047', 'Atenolol 50 mg', 'Tablet', 200, 2500),
  ('OBT000048', 'Propranolol 10 mg', 'Tablet', 190, 2000),
  ('OBT000049', 'Warfarin 2 mg', 'Tablet', 55, 8000),
  ('OBT000050', 'Clopidogrel 75 mg', 'Tablet', 100, 18000);
