# Reservasi Hotel

Deskripsi singkat:

Aplikasi desktop sederhana untuk manajemen reservasi hotel (pemesanan, cek-in/cek-out, housekeeping, status kamar) yang dibuat dengan Java dan JDBC.

Fitur utama:

- Menambahkan dan mengelola data tamu
- Reservasi kamar
- Proses check-in dan check-out
- Manajemen housekeeping dan status kamar

Teknologi dan dependensi:

- Java (SE) - kode sumber di folder `src`
- JDBC (MySQL Connector/J) untuk koneksi database
- MySQL sebagai database (default: `db_hotel` pada localhost)

Struktur proyek (yang dikirim ke repository):

- `src/` : semua file sumber Java
- `.gitignore` : pengaturan file/direktori yang diabaikan
- `README.md` : dokumentasi ini

Prasyarat:

- Java JDK terinstal (versi 8 atau lebih baru)
- MySQL berjalan dan database `db_hotel` tersedia
- MySQL Connector/J harus tersedia di classpath saat menjalankan aplikasi

Konfigurasi cepat:

1. Buat database MySQL bernama `db_hotel` dan siapkan tabel sesuai skema aplikasi.
2. Perbarui kredensial di `src/KoneksiDB.java` jika diperlukan (user/password).
3. Compile dan jalankan aplikasi melalui IDE (IntelliJ/Eclipse) atau terminal:

   javac -d out src\*.java
   java -cp "out;path\to\mysql-connector-java.jar" Main

Catatan:

- File konfigurasi IDE (mis. .iml, .idea) dan hasil build tidak akan dimasukkan ke repo karena diabaikan oleh `.gitignore`.

Lisensi:
-- (Tambahkan lisensi jika diperlukan)

Kontak:

- Pemilik proyek / maintainer: (tambahkan info jika perlu)
