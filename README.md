# Racing Adventure — Proyek Mandiri PBO II

## 1. Deskripsi Proyek

Racing Adventure adalah game balapan sederhana berbasis Java Desktop menggunakan Swing dan Java2D. Pemain mengendalikan permainan dengan menghindari obstacle, mengumpulkan koin, dan menyelesaikan level untuk mendapatkan skor tertinggi.

Proyek ini dibuat untuk memenuhi tugas Proyek Mandiri mata kuliah Praktik Pemrograman Berorientasi Objek II (PBO II).

## 2. Fitur Aplikasi

- Permainan balapan dengan tampilan grafis menggunakan Java Swing dan Java2D.
- Sistem obstacle yang harus dihindari pemain.
- Sistem koin untuk menambah skor.
- Power-up dalam permainan.
- Terdapat beberapa level permainan.
- Sistem perhitungan skor menggunakan Strategy Pattern.
- Profil pemain yang tersimpan di database MySQL.
- Leaderboard untuk menampilkan 10 skor tertinggi.
- Penyimpanan dan pemuatan progres permainan menggunakan file.
- Validasi input dan penanganan exception.

## 3. Teknologi yang Digunakan

- Java JDK 17 atau lebih baru.
- Java Swing dan Java2D.
- Maven.
- MySQL.
- XAMPP dan phpMyAdmin.
- JDBC.
- JUnit 5.
- NetBeans IDE.

## 4. Cara Menjalankan Aplikasi

### A. Persiapan Database

1. Jalankan Apache dan MySQL melalui XAMPP.
2. Buka phpMyAdmin melalui browser.
3. Pilih menu SQL.
4. Buka file `db/schema.sql`.
5. Salin seluruh isi file tersebut.
6. Tempelkan ke kolom SQL di phpMyAdmin.
7. Klik Go untuk menjalankan SQL.

Database yang digunakan bernama `racing_adventure`.

Konfigurasi koneksi database secara default:

- URL: `jdbc:mysql://localhost:3306/racing_adventure`
- Username: `root`
- Password: kosong

Konfigurasi database juga dapat diatur menggunakan environment variable:

- `RACING_DB_URL`
- `RACING_DB_USER`
- `RACING_DB_PASSWORD`

### B. Menjalankan Melalui NetBeans

1. Buka NetBeans.
2. Pilih Open Project.
3. Pilih folder proyek Racing Adventure.
4. Tunggu sampai proses Maven selesai.
5. Klik kanan project.
6. Pilih Run.

### C. Menjalankan File JAR

1. Buka folder `target`.
2. Jalankan file `racing-adventure-1.0.0.jar`.
3. Pastikan MySQL XAMPP sudah berjalan apabila ingin menggunakan fitur database.

## 5. Kontrol Permainan

Kontrol permainan menggunakan keyboard sesuai tombol yang ditampilkan pada aplikasi.

## 6. Konsep PBO yang Diterapkan

### A. Abstract Class dan Inheritance

Menggunakan abstract class `GameObject` sebagai kelas induk untuk objek permainan.

Kelas turunannya meliputi:

- `Obstacle`
- `Coin`
- `PowerUp`

Setiap kelas turunan memiliki perilaku masing-masing.

### B. Interface

Interface `Collidable` digunakan untuk mendefinisikan perilaku objek yang dapat mengalami tabrakan.

Interface ini diimplementasikan oleh:

- `Obstacle`
- `Coin`
- `PowerUp`

### C. Polymorphism

Polymorphism diterapkan melalui objek permainan yang memiliki tipe induk `GameObject`, tetapi dapat menjalankan perilaku sesuai kelas turunannya.

### D. Encapsulation

Encapsulation diterapkan dengan mengatur akses terhadap atribut dan menyediakan method untuk mengelola data objek.

### E. Collection dan Generics

Menggunakan Collection dan Generics untuk menyimpan serta mengelola data objek permainan.

### F. Comparator dan Lambda

Digunakan untuk membantu proses pengurutan objek permainan berdasarkan posisi tertentu.

### G. Exception Handling

Menggunakan exception untuk menangani kondisi kesalahan, termasuk kesalahan penyimpanan data dan validasi.

### H. JDBC dan DAO Pattern

Menggunakan JDBC untuk menghubungkan aplikasi dengan database MySQL.

DAO Pattern digunakan untuk memisahkan proses akses database dari logika utama aplikasi.

Implementasinya meliputi:

- `PlayerDAO`
- `ScoreDAO`
- `MySQLPlayerDAO`
- `MySQLScoreDAO`

### I. Strategy Pattern

Strategy Pattern digunakan untuk memisahkan aturan perhitungan skor ke dalam beberapa strategi yang dapat dipilih tanpa mengubah kode utama permainan.

Pada proyek ini terdapat dua strategi perhitungan skor:

1. **ClassicScoreStrategy**: menghitung skor berdasarkan skor permainan dan bonus koin. Setiap koin bernilai 10 poin.
2. **ChampionScoreStrategy**: menghitung skor berdasarkan skor permainan, bonus koin, dan bonus level. Setiap koin bernilai 10 poin dan setiap level memberikan bonus 100 poin.

**Alasan penggunaan Strategy Pattern:**

Pola ini membuat aturan perhitungan skor lebih fleksibel, mudah dikembangkan, dan tidak perlu mengubah kode utama ketika ingin menambahkan strategi baru.

**Dua situasi penggunaan:**

1. Ketika menggunakan strategi klasik, sistem menghitung skor berdasarkan skor permainan dan jumlah koin.
2. Ketika menggunakan strategi tantangan, sistem menghitung skor dengan tambahan bonus berdasarkan level yang dicapai.

### J. File Handling

Menggunakan serialisasi Java untuk menyimpan dan memuat progres permainan melalui `GameSaveService`.

### K. Multithreading

Menggunakan thread untuk menjalankan proses permainan secara terpisah dari proses utama antarmuka agar permainan tetap responsif.

## 7. Pengujian

Pengujian dilakukan menggunakan JUnit 5 untuk memastikan logika permainan berjalan sesuai kebutuhan.

Terdapat 7 pengujian yang dilakukan:

1. **Obstacle Movement**: menguji pergerakan obstacle.
2. **Coin Score Value**: menguji nilai skor dari koin.
3. **Coin Collision**: menguji deteksi tabrakan dengan koin.
4. **Level 1 Time Boundary**: menguji batas waktu pada level 1.
5. **Out-of-Range Level**: menguji penanganan level yang berada di luar rentang yang tersedia.
6. **Save and Load**: menguji proses penyimpanan dan pemuatan permainan.
7. **Save Data Validation**: menguji validasi data penyimpanan.

### Hasil Pengujian Aktual

Pengujian terakhir menggunakan Maven menghasilkan:

- Tests run: 7
- Failures: 0
- Errors: 0
- Skipped: 0
- Build: SUCCESS

Seluruh pengujian berhasil dijalankan tanpa kegagalan.

## 8. Struktur Proyek

```text
Racing-Adventure/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/racingadventure/
│   │   └── resources/
│   └── test/
├── db/
│   └── schema.sql
├── docs/
│   └── class-diagram.mmd
├── pom.xml
├── README.md
└── .gitignore
```

## 9. Dokumentasi dan Berkas Pendukung

Berkas pendukung proyek:

- `README.md`: dokumentasi proyek.
- `docs/class-diagram.mmd`: diagram kelas proyek.
- `db/schema.sql`: struktur database dan data contoh.
- `src/test/`: kumpulan pengujian menggunakan JUnit.
- `pom.xml`: konfigurasi Maven.

## 10. Atribusi Penggunaan AI

Dalam proses pengembangan proyek ini, AI digunakan sebagai alat bantu untuk menyusun struktur kode, memberikan saran implementasi konsep PBO, membantu proses debugging, dan menyusun dokumentasi.

Seluruh kode dan fitur tetap diperiksa serta diuji kembali agar sesuai dengan kebutuhan proyek.

## 11. Checklist Pengumpulan

- [x] Source code Java.
- [x] Database MySQL.
- [x] File SQL.
- [x] Class diagram.
- [x] README.md.
- [x] Pengujian JUnit.
- [x] File JAR yang dapat dijalankan.
- [x] Pengujian aplikasi melalui file JAR.