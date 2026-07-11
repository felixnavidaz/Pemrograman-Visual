-- SIM Rawat Inap v2: master kamar + transaksi induk kunjungan + FK ke transaksi turunan.
-- Jalankan di database MySQL yang sama dengan aplikasi (default: db_login).
-- Dev: menghapus data transaksi lama pada tb_pembayaran, tb_pemeriksaan, tb_rawatinap.

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS tb_pembayaran;
DROP TABLE IF EXISTS tb_pemeriksaan;
DROP TABLE IF EXISTS tb_rawatinap;
DROP TABLE IF EXISTS tb_kunjungan;
DROP TABLE IF EXISTS tb_kamar;

SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE tb_kamar (
  id_kamar VARCHAR(32) NOT NULL,
  nama_ruang VARCHAR(120) NOT NULL,
  kelas VARCHAR(60) NOT NULL,
  tarif_harian INT NOT NULL DEFAULT 500000,
  aktif TINYINT(1) NOT NULL DEFAULT 1,
  PRIMARY KEY (id_kamar)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE tb_kunjungan (
  id_kunjungan VARCHAR(32) NOT NULL,
  id_pasien VARCHAR(64) NOT NULL,
  tanggal_masuk DATETIME NOT NULL,
  tanggal_keluar DATETIME NULL,
  id_kamar VARCHAR(32) NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'dirawat',
  id_dokter_dpjp VARCHAR(64) NULL,
  PRIMARY KEY (id_kunjungan),
  KEY idx_kunjungan_pasien (id_pasien),
  KEY idx_kunjungan_status (status),
  CONSTRAINT fk_kunjungan_pasien FOREIGN KEY (id_pasien) REFERENCES tb_pasien (id_pasien)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT fk_kunjungan_kamar FOREIGN KEY (id_kamar) REFERENCES tb_kamar (id_kamar)
    ON UPDATE CASCADE ON DELETE SET NULL,
  CONSTRAINT fk_kunjungan_dokter FOREIGN KEY (id_dokter_dpjp) REFERENCES tb_dokter (id_dokter)
    ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE tb_rawatinap (
  id_rawat VARCHAR(32) NOT NULL,
  id_kunjungan VARCHAR(32) NOT NULL,
  id_dokter VARCHAR(64) NOT NULL,
  nama_dokter VARCHAR(120) NOT NULL,
  jabatan VARCHAR(120) NOT NULL,
  biaya_pokok INT NOT NULL,
  diskon INT NOT NULL DEFAULT 0,
  total_biaya INT NOT NULL,
  PRIMARY KEY (id_rawat),
  KEY idx_rawatinap_kunjungan (id_kunjungan),
  CONSTRAINT fk_rawatinap_kunjungan FOREIGN KEY (id_kunjungan) REFERENCES tb_kunjungan (id_kunjungan)
    ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_rawatinap_dokter FOREIGN KEY (id_dokter) REFERENCES tb_dokter (id_dokter)
    ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE tb_pemeriksaan (
  id_pemeriksaan VARCHAR(32) NOT NULL,
  id_kunjungan VARCHAR(32) NOT NULL,
  id_perawat VARCHAR(64) NOT NULL,
  nama_perawat VARCHAR(120) NOT NULL,
  kode_obat VARCHAR(64) NOT NULL,
  nama_obat VARCHAR(200) NOT NULL,
  jenis_obat VARCHAR(60) NOT NULL,
  harga INT NOT NULL,
  jumlah INT NOT NULL,
  total INT NOT NULL,
  PRIMARY KEY (id_pemeriksaan),
  KEY idx_pemeriksaan_kunjungan (id_kunjungan),
  CONSTRAINT fk_pemeriksaan_kunjungan FOREIGN KEY (id_kunjungan) REFERENCES tb_kunjungan (id_kunjungan)
    ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_pemeriksaan_perawat FOREIGN KEY (id_perawat) REFERENCES tb_perawat (id_perawat)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT fk_pemeriksaan_obat FOREIGN KEY (kode_obat) REFERENCES tb_obat (kode_obat)
    ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE tb_pembayaran (
  id_pembayaran VARCHAR(32) NOT NULL,
  id_kunjungan VARCHAR(32) NOT NULL,
  id_pasien VARCHAR(64) NOT NULL,
  kode_obat VARCHAR(64) NOT NULL,
  nama_obat VARCHAR(200) NOT NULL,
  jenis_obat VARCHAR(60) NOT NULL,
  harga INT NOT NULL,
  jumlah INT NOT NULL,
  total INT NOT NULL,
  PRIMARY KEY (id_pembayaran),
  KEY idx_pembayaran_kunjungan (id_kunjungan),
  CONSTRAINT fk_pembayaran_kunjungan FOREIGN KEY (id_kunjungan) REFERENCES tb_kunjungan (id_kunjungan)
    ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_pembayaran_pasien FOREIGN KEY (id_pasien) REFERENCES tb_pasien (id_pasien)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT fk_pembayaran_obat FOREIGN KEY (kode_obat) REFERENCES tb_obat (kode_obat)
    ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Seed kamar contoh
INSERT INTO tb_kamar (id_kamar, nama_ruang, kelas, tarif_harian, aktif) VALUES
  ('KMR000001', 'Melati I', 'Kelas I', 850000, 1),
  ('KMR000002', 'Melati II', 'Kelas II', 550000, 1),
  ('KMR000003', 'ICU A', 'ICU', 2500000, 1),
  ('KMR000004', 'VIP 1', 'VIP', 1800000, 1);
