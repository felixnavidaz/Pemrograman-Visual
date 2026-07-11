================================================================================
PANDUAN LANGKAH DEMI LANGKAH — Hospital SIMRS (jalankan & .exe)
================================================================================
Lokasi proyek contoh: C:\projek apotik\projek_aplikasi
Sesuaikan path jika folder Anda berbeda.

--------------------------------------------------------------------------------
BAGIAN A — Yang harus ada di PC Anda
--------------------------------------------------------------------------------
1. Java (JDK atau JRE) versi 8 atau lebih baru, dan perintah "java" bisa dipakai
   dari Command Prompt / PowerShell (biasanya PATH sudah diset saat instal JDK).

2. Apache Ant (opsional tapi berguna) — untuk perintah "ant run", "ant run-dist",
   "ant build-exe". Cek dengan: ant -version

3. NetBeans (disarankan) — untuk menu Clean and Build yang mengisi folder dist\.

4. Launch4j — HANYA jika Anda ingin membuat file .exe (Bagian D / E).
   Unduh dari: https://launch4j.sourceforge.net/


--------------------------------------------------------------------------------
BAGIAN B — Jalankan aplikasi mode PENGEMBANGAN (dari kode / build\classes)
--------------------------------------------------------------------------------
Ini memakai classpath seperti saat Run di NetBeans (lib + Jasper eksternal).

Langkah:
  1. Buka terminal (PowerShell atau CMD) di folder proyek:
       cd "C:\projek apotik\projek_aplikasi"

  2a. Jika Ant terpasang di PATH:
         ant run

  2b. Atau pakai skrip PowerShell (akan memanggil "ant run" jika Ant ada):
         powershell -NoProfile -ExecutionPolicy Bypass -File scripts\Run-Dev.ps1

  3. Jendela Login aplikasi seharusnya terbuka.

Catatan: Pastikan file JasperReports ada di path yang tertulis di
nbproject\project.properties (baris file.reference.jasperreports-...).


--------------------------------------------------------------------------------
BAGIAN C — Siapkan folder DIST (untuk run-dist, .exe, atau kirim ke user)
--------------------------------------------------------------------------------
Folder dist\ berisi Hospital_Management.jar + semua library di dist\lib\.

Langkah:
  1. Buka proyek ini di NetBeans.

  2. Menu: Run → Clean and Build Project  (atau klik kanan proyek → Clean and Build).

  3. Tunggu sampai sukses. Periksa folder:
       dist\Hospital_Management.jar
       dist\lib\   (berisi banyak file .jar)

  4. Salin JAR JasperReports BESAR ke dist\lib\ dengan nama pasti ini:
       dist\lib\jasperreports-6.21.5.jar
     Asal file: path di project.properties, misalnya:
       C:\projek apotik\jasperreports-6.21.5-.jar
     (Cukup copy-paste / duplikat file, lalu rename jadi jasperreports-6.21.5.jar)

  5. Buka isi dist\lib\ dan bandingkan nama JAR dengan file:
       launch4j\Hospital_SIMRS.l4j.xml
     Bagian akhir classpath memakai nama contoh:
       mysql-connector-j.jar, AbsoluteLayout.jar, jcalendar-1.4.jar, beansbinding-1.2.1.jar
     Jika nama di folder Anda beda (mis. mysql-connector-j-8.2.0.jar), pilih salah satu:
       • Buka Hospital_SIMRS.l4j.xml di Launch4j → tab Classpath → hapus baris yang
         salah → Add → pilih file .jar yang benar dari dist\lib\
       • ATAU duplikat/rename file di dist\lib\ agar cocok dengan nama di XML.


--------------------------------------------------------------------------------
BAGIAN D — Jalankan aplikasi dari folder DIST (tanpa .exe)
--------------------------------------------------------------------------------
Setelah Bagian C selesai.

Langkah:
  1. Di terminal, pindah ke folder proyek:
       cd "C:\projek apotik\projek_aplikasi"

  2a. Dengan Ant:
         ant run-dist

  2b. Tanpa Ant (PowerShell):
         powershell -NoProfile -ExecutionPolicy Bypass -File scripts\Run-FromDist.ps1

  3. Aplikasi harusnya jalan seperti dari NetBeans.


--------------------------------------------------------------------------------
BAGIAN E — Buat file .EXE dengan Launch4j (GUI)
--------------------------------------------------------------------------------
Setelah Bagian C (dan classpath di XML sudah benar).

Langkah:
  1. Install Launch4j (jika belum).

  2. Buka aplikasi Launch4j.

  3. File → Open → pilih file:
       C:\projek apotik\projek_aplikasi\launch4j\Hospital_SIMRS.l4j.xml

  4. Periksa tab Classpath. Pastikan tidak ada baris merah / file yang tidak ketemu.
     Perbaiki seperti di Bagian C langkah 5 jika perlu.

  5. Klik ikon roket "Build wrapper" (Build).

  6. Hasil file:
       C:\projek apotik\projek_aplikasi\dist\Hospital_SIMRS.exe

  7. Uji: double-click Hospital_SIMRS.exe (folder dist\ harus lengkap: exe, jar, lib).


--------------------------------------------------------------------------------
BAGIAN F — Buat file .EXE dari terminal (tanpa buka GUI Launch4j)
--------------------------------------------------------------------------------
Setelah Bagian C selesai dan Launch4j sudah terinstal.

Langkah:
  1. Cari folder instal Launch4j (biasanya berisi launch4jc.exe), misalnya:
       C:\Program Files (x86)\Launch4j

  2. Buka PowerShell di folder proyek:
       cd "C:\projek apotik\projek_aplikasi"

  3. Set environment variable (sesuaikan path instal Anda):
       $env:LAUNCH4J_HOME = "C:\Program Files (x86)\Launch4j"

  4. Jalankan Ant:
       ant build-exe

  5. Cek hasil: dist\Hospital_SIMRS.exe

(Alternatif CMD: set LAUNCH4J_HOME=... lalu ant build-exe)


--------------------------------------------------------------------------------
BAGIAN G — Kirim aplikasi ke komputer lain
--------------------------------------------------------------------------------
1. Salin SELURUH isi folder dist\ (minimal: Hospital_SIMRS.exe jika pakai exe,
   Hospital_Management.jar, dan folder lib\ beserta semua .jar di dalamnya).

2. Di PC tujuan harus ada Java 8+ terinstal (kecuali Anda memakai opsi "bundled JRE"
   di Launch4j, yang tidak dibahas di file ini).

3. User menjalankan Hospital_SIMRS.exe atau:
     java -jar Hospital_Management.jar
   (hanya jika manifest JAR sudah benar dan lib lengkap — untuk proyek ini lebih
    aman pakai .exe Launch4j atau skrip run-dist yang set classpath lengkap.)


--------------------------------------------------------------------------------
Path relatif di Hospital_SIMRS.l4j.xml
--------------------------------------------------------------------------------
Path ../dist/ di dalam XML dihitung dari folder launch4j\ tempat file .l4j.xml
berada — jangan memindahkan file XML ke lokasi lain tanpa menyesuaikan path.


--------------------------------------------------------------------------------
Jika Launch4j error saat membuka Hospital_SIMRS.l4j.xml
--------------------------------------------------------------------------------
Pesan "No such field ... Msg.bundledJreErr" berarti versi Launch4j Anda (mis. 3.50)
lebih lama dari skema XML yang memakai blok <messages> tertentu. File XML di
repositori sudah disederhanakan (tanpa <messages>) agar cocok dengan Launch4j 3.50.
Buka ulang file XML di Launch4j. Alternatif: upgrade Launch4j ke versi terbaru.


--------------------------------------------------------------------------------
Perintah cepat (ringkasan)
--------------------------------------------------------------------------------
  ant run                              → jalankan mode dev
  ant run-dist                         → jalankan dari dist\
  ant build-exe                        → buat .exe (set LAUNCH4J_HOME dulu)
  scripts\Run-Dev.ps1                  → dev lewat PowerShell
  scripts\Run-FromDist.ps1             → dist lewat PowerShell

================================================================================
