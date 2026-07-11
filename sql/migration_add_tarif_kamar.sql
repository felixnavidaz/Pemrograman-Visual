-- Tambah tarif kamar per hari (untuk perhitungan biaya rawat inap).
-- Jalankan sekali pada database yang sudah memakai schema lama tanpa kolom ini.
-- Jika muncul error kolom sudah ada, abaikan — database Anda sudah terbarui.

ALTER TABLE tb_kamar ADD COLUMN tarif_harian INT NOT NULL DEFAULT 500000;

UPDATE tb_kamar SET tarif_harian = 850000 WHERE kelas LIKE '%Kelas I%' OR kelas = 'Kelas I';
UPDATE tb_kamar SET tarif_harian = 550000 WHERE kelas LIKE '%Kelas II%' OR kelas = 'Kelas II';
UPDATE tb_kamar SET tarif_harian = 2500000 WHERE kelas LIKE '%ICU%' OR UPPER(kelas) = 'ICU';
UPDATE tb_kamar SET tarif_harian = 1800000 WHERE kelas LIKE '%VIP%' OR UPPER(kelas) = 'VIP';
