# Smoke Test Checklist Rumah Sakit Batavia

Dokumen ini dipakai untuk uji manual alur utama:
`login -> menu -> CRUD modul -> 4 laporan`.

## 0) Prasyarat

- [ ] MySQL aktif.
- [ ] Database `db_login` sudah di-replace pakai `db_login.sql` terbaru.
- [ ] User login tersedia di tabel `user`.
- [ ] Library MySQL Connector dan JasperReports sudah terpasang di project NetBeans.
- [ ] Project bisa dijalankan dari `desain.MainApp`.

## 1) Uji Login

### 1.1 Login sukses
- [ ] Buka aplikasi.
- [ ] Input email + password valid.
- [ ] Klik `LOGIN`.
- [ ] Verifikasi masuk ke form `Menu`.

### 1.2 Login gagal
- [ ] Input email valid + password salah.
- [ ] Klik `LOGIN`.
- [ ] Verifikasi muncul pesan error dan tetap di halaman login.

### 1.3 Navigasi ke daftar
- [ ] Di halaman login klik `Daftar`.
- [ ] Verifikasi form `Daftar` terbuka.
- [ ] Buat akun baru.
- [ ] Login ulang dengan akun baru dan pastikan berhasil.

## 2) Uji Menu Utama

- [ ] Semua tombol modul tampil: `Data Pasien`, `Data Dokter`, `Data Perawat`, `Data Obat`, `Pemeriksaan`, `Pembayaran`, `Rawat Inap`.
- [ ] Semua item menu `Master`, `Transaksi`, `Laporan` dapat diklik.
- [ ] Tombol kembali/back di setiap form mengarah ke `Menu`.
- [ ] Tema biru-putih-hijau konsisten pada panel, tombol, teks, dan tabel.

## 3) Uji CRUD Master

## 3.1 Data Pasien (`tb_pasien`)
- [ ] Tambah data pasien baru.
- [ ] Edit data pasien.
- [ ] Hapus data pasien.
- [ ] Verifikasi tabel menampilkan perubahan terbaru.

## 3.2 Data Dokter (`tb_dokter`)
- [ ] Tambah data dokter baru.
- [ ] Edit data dokter.
- [ ] Hapus data dokter.
- [ ] Verifikasi kolom `jabatan/spesialis` tersimpan dan tampil benar.

## 3.3 Data Perawat (`tb_perawat`)
- [ ] Tambah data perawat baru.
- [ ] Edit data perawat.
- [ ] Hapus data perawat.
- [ ] Verifikasi tabel sinkron setelah aksi CRUD.

## 3.4 Data Obat (`tb_obat`)
- [ ] Tambah data obat baru.
- [ ] Edit data obat.
- [ ] Hapus data obat.
- [ ] Verifikasi lookup kode obat bisa memunculkan data obat.

## 4) Uji CRUD Transaksi

## 4.1 Pemeriksaan (`tb_pemeriksaan`)
- [ ] Isi `No Transaksi`.
- [ ] Isi `ID Perawat`, pastikan `Nama Perawat` terisi otomatis.
- [ ] Isi `Kode Obat`, pastikan `Nama/Jenis/Harga` terisi otomatis.
- [ ] Isi jumlah, klik `Hitung`, verifikasi total.
- [ ] Simpan, edit, hapus data.
- [ ] Verifikasi tabel transaksi konsisten.

## 4.2 Pembayaran (`tb_pembayaran`)
- [ ] Isi `No Transaksi`.
- [ ] Isi `ID Pasien`, pastikan `Nama Pasien` terisi otomatis.
- [ ] Isi `Kode Obat`, pastikan `Nama/Jenis/Harga` terisi otomatis.
- [ ] Isi jumlah, klik `Hitung`, verifikasi total.
- [ ] Simpan, edit, hapus data.
- [ ] Verifikasi tabel transaksi konsisten.

## 4.3 Rawat Inap (`tb_rawatinap`)
- [ ] Isi `No Transaksi`.
- [ ] Isi `ID Dokter`, pastikan `Nama Dokter/Spesialis` terisi otomatis.
- [ ] Isi `Gaji Pokok` dan `Potongan`, klik `Hitung`.
- [ ] Verifikasi `Gaji` = `Gaji Pokok - Potongan`.
- [ ] Simpan, edit, hapus data.
- [ ] Verifikasi tabel transaksi konsisten.

## 5) Uji 4 Laporan

## 5.1 Laporan Pasien
- [ ] Dari menu `Laporan`, klik `Laporan Pasien`.
- [ ] Verifikasi preview tampil tanpa error.
- [ ] Verifikasi data sesuai isi `tb_pasien`.

## 5.2 Laporan Pemeriksaan
- [ ] Klik `Laporan Pemeriksaan`.
- [ ] Verifikasi preview tampil tanpa error.
- [ ] Verifikasi field sesuai `tb_pemeriksaan`.

## 5.3 Laporan Pembayaran
- [ ] Klik `Laporan Pembayaran`.
- [ ] Verifikasi preview tampil tanpa error.
- [ ] Verifikasi field sesuai `tb_pembayaran`.

## 5.4 Laporan Rawat Inap
- [ ] Klik `Laporan Rawat Inap`.
- [ ] Verifikasi preview tampil tanpa error.
- [ ] Verifikasi field sesuai `tb_rawatinap`.

## 6) Regression Ringkas

- [ ] Tidak ada error SQL (kolom/tabel tidak ditemukan).
- [ ] Tidak ada error classpath saat buka laporan.
- [ ] Seluruh tombol navigasi tidak dead-link.
- [ ] Tampilan UI tetap rapi pada resolusi laptop umum (1366x768 atau lebih).

## 7) Hasil Uji

- Tester: ____________________
- Tanggal: ___________________
- Environment: _______________
- Status akhir:
  - [ ] PASS
  - [ ] FAIL
- Catatan bug/perbaikan:
  - _____________________________________________
  - _____________________________________________
