CREATE DATABASE IF NOT EXISTS db_login;
USE db_login;

CREATE TABLE IF NOT EXISTS user (
    nama_panjang VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL PRIMARY KEY,
    password VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS tb_pasien (
    id_pasien VARCHAR(20) NOT NULL PRIMARY KEY,
    nama_pasien VARCHAR(100) NOT NULL,
    hp VARCHAR(20) NOT NULL,
    alamat VARCHAR(200) NOT NULL
);

CREATE TABLE IF NOT EXISTS tb_dokter (
    id_dokter VARCHAR(20) NOT NULL PRIMARY KEY,
    nama_dokter VARCHAR(100) NOT NULL,
    jabatan VARCHAR(100) NOT NULL,
    hp VARCHAR(20) NOT NULL,
    alamat VARCHAR(200) NOT NULL
);

CREATE TABLE IF NOT EXISTS tb_perawat (
    id_perawat VARCHAR(20) NOT NULL PRIMARY KEY,
    nama_perawat VARCHAR(100) NOT NULL,
    no_hp VARCHAR(20) NOT NULL,
    alamat VARCHAR(200) NOT NULL
);

CREATE TABLE IF NOT EXISTS tb_obat (
    kode_obat VARCHAR(20) NOT NULL PRIMARY KEY,
    nama_obat VARCHAR(100) NOT NULL,
    jenis_obat VARCHAR(100) NOT NULL,
    stok_obat INT NOT NULL,
    harga_obat INT NOT NULL
);

CREATE TABLE IF NOT EXISTS tb_pemeriksaan (
    notrans VARCHAR(20) NOT NULL PRIMARY KEY,
    id_perawat VARCHAR(20) NOT NULL,
    nama_perawat VARCHAR(100) NOT NULL,
    kode_obat VARCHAR(20) NOT NULL,
    nama_obat VARCHAR(100) NOT NULL,
    jenis_obat VARCHAR(100) NOT NULL,
    harga INT NOT NULL,
    jumlah INT NOT NULL,
    total INT NOT NULL
);

CREATE TABLE IF NOT EXISTS tb_pembayaran (
    notrans VARCHAR(20) NOT NULL PRIMARY KEY,
    id_pasien VARCHAR(20) NOT NULL,
    nama_pasien VARCHAR(100) NOT NULL,
    kode_obat VARCHAR(20) NOT NULL,
    nama_obat VARCHAR(100) NOT NULL,
    jenis_obat VARCHAR(100) NOT NULL,
    harga INT NOT NULL,
    jumlah INT NOT NULL,
    total INT NOT NULL
);

CREATE TABLE IF NOT EXISTS tb_rawatinap (
    notrans VARCHAR(20) NOT NULL PRIMARY KEY,
    id_dokter VARCHAR(20) NOT NULL,
    nama_dokter VARCHAR(100) NOT NULL,
    jabatan VARCHAR(100) NOT NULL,
    gajipokok INT NOT NULL,
    potongan INT NOT NULL,
    gaji INT NOT NULL
);
