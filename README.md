# AntreYuk

Aplikasi antrean klinik **Poli Umum** berbasis JavaFX, FXML, dan MySQL. Proyek ini terdiri dari **dua entry point** (`PasienMain` dan `AdminMain`) dalam **satu proyek Maven** dan menggunakan **satu database MySQL** bernama `antreyuk`.

---

## 1. Struktur Proyek

```text
AntreYuk/
├── src/main/
│   ├── java/
│   │   ├── model/
│   │   │   ├── Pengguna.java              # Superclass abstract untuk user (Admin & Pasien)
│   │   │   ├── Pasien.java                # Subclass Pengguna untuk pasien
│   │   │   ├── Admin.java                 # Subclass Pengguna untuk petugas klinik
│   │   │   └── Antrean.java               # Model data antrean Poli Umum
│   │   ├── database/
│   │   │   └── KoneksiDatabase.java       # Koneksi JDBC ke MySQL (database antreyuk)
│   │   ├── service/
│   │   │   ├── AuthService.java           # Logika login & registrasi
│   │   │   └── AntreanService.java        # Logika ambil, panggil, konfirmasi, dan ubah status
│   │   ├── controller/
│   │   │   ├── LoginController.java
│   │   │   ├── RegisterController.java
│   │   │   ├── DashboardPasienController.java
│   │   │   └── DashboardAdminController.java
│   │   ├── AdminMain.java                 # Entry point aplikasi Admin (Petugas Klinik)
│   │   └── PasienMain.java                # Entry point aplikasi Pasien
│   └── resources/
│       ├── fxml/
│       │   ├── login.fxml
│       │   ├── register.fxml
│       │   ├── dashboard-admin.fxml
│       │   ├── dashboard-pasien.fxml
│       │   ├── data-antrean.fxml
│       │   └── riwayat-antrean.fxml
│       └── css/
│           └── style.css
├── database/
│   └── antreyuk.sql                       # Skrip pembuatan tabel & akun bawaan
├── pom.xml
├── nbactions.xml
└── README.md
```

---

## 2. Pengaturan Database MySQL

1. Jalankan layanan **MySQL** (misalnya melalui Laragon atau XAMPP).
2. Impor file `database/antreyuk.sql` lewat phpMyAdmin / HeidiSQL, atau jalankan lewat terminal:
   ```bash
   mysql -u root < database/antreyuk.sql
   ```
3. Konfigurasi bawaan: `localhost:3306/antreyuk`, user `root`, password kosong. Jika berbeda, atur properti JVM `antreyuk.db.url`, `antreyuk.db.user`, dan `antreyuk.db.password` saat menjalankan aplikasi. Class koneksi menggunakan nilai properti tersebut jika tersedia.
4. Skrip SQL menggunakan `CREATE DATABASE/TABLE IF NOT EXISTS`; skrip tidak lagi menghapus database lama ketika dijalankan ulang.

### Akun Bawaan

| Role | Username | Password | Aplikasi |
|---|---|---|---|
| Admin (Petugas Klinik) | `admin` | `admin123` | `AdminMain` |
| Pasien | `budi` | `budi123` | `PasienMain` |

> Pasien baru juga dapat membuat akun langsung melalui halaman **Daftar sekarang** pada aplikasi Pasien.

> **Catatan keamanan:** untuk menjaga kompatibilitas dengan akun demo bawaan pada proyek ini, password saat ini masih disimpan dalam bentuk teks biasa. Pola ini hanya layak untuk demonstrasi lokal; aplikasi produksi harus menggunakan password hashing (misalnya BCrypt) dan konfigurasi kredensial database melalui environment/secret yang aman.

---

## 3. Cara Menjalankan Aplikasi

Kedua aplikasi dapat dijalankan secara **terpisah maupun bersamaan** untuk mendemonstrasikan pembaruan antrean secara berkala (auto-refresh setiap 3 detik).

### Melalui Apache NetBeans
- **Run File (Shift + F6):** Klik kanan `AdminMain.java` -> *Run File* untuk membuka aplikasi Admin, dan klik kanan `PasienMain.java` -> *Run File* untuk membuka aplikasi Pasien.
- **Run Maven:** Klik kanan project `AntreYuk` -> *Run Maven* -> pilih **Run Admin** atau **Run Pasien**.
- **Tombol Run (F6):** Menjalankan aplikasi Pasien (`PasienMain`).

### Melalui Terminal (Maven)
```bash
# Menjalankan aplikasi Pasien
mvn compile javafx:run@pasien

# Menjalankan aplikasi Admin (buka di terminal lain)
mvn compile javafx:run@admin
```

---

## 4. Alur Fitur Utama

1. **Pasien:** Registrasi / Login -> Ambil Nomor Antrean (`A-001`, `A-002`, ...) -> Pantau nomor yang sedang dipanggil, sisa antrean sebelum dirinya, dan status pelayanan -> Lihat Riwayat Antrean.
2. **Admin:** Login -> Lihat ringkasan Dashboard -> Buka menu **Data Antrean** -> **Konfirmasi Hadir** -> **Panggil** (atau **Panggil Berikutnya**) -> **Mulai Layani** (`SEDANG_DILAYANI`) -> **Selesai** (`SELESAI`) -> Lihat **Riwayat Pelayanan**.

---

## 5. Arsitektur MVC

Proyek menerapkan pemisahan MVC dengan pembagian berikut:

- **Model** (`src/main/java/model/`): `Pengguna`, `Admin`, `Pasien`, dan `Antrean` menyimpan data serta aturan dasar objek.
- **View** (`src/main/resources/fxml/` dan `css/`): file FXML dan CSS hanya mengatur komponen serta tampilan JavaFX.
- **Controller** (`src/main/java/controller/`): menerima event dari View, memvalidasi interaksi pengguna, dan memanggil Service.
- **Service** (`src/main/java/service/`): menjalankan logika bisnis login, registrasi, dan pengelolaan antrean.
- **Database** (`src/main/java/database/`): menyediakan koneksi JDBC ke MySQL.

Service dipisahkan dari Controller agar aturan bisnis tidak ditulis langsung di dalam event handler GUI.

## 6. Menjalankan Unit Test JUnit 5

Pastikan Maven dan JDK 17 atau lebih baru sudah tersedia. Dari folder root proyek jalankan:

```bash
mvn clean test
```

Untuk menjalankan build dan pengujian:

```bash
mvn clean verify
```

Unit test tersedia di `src/test/java/`:
- `model/AntreanTest.java`: menguji format nomor, urutan transisi status, status batas `SELESAI`, dan penolakan data tidak valid.
- `service/AuthServiceValidationTest.java`: menguji validasi login dan registrasi tanpa memerlukan koneksi database.

Pengujian yang memerlukan database nyata perlu dijalankan setelah MySQL aktif dan database `antreyuk` tersedia.

## 7. Code Quality, Refactoring, dan Code Review

Perbaikan kualitas kode yang diterapkan:
- Menggunakan nama variabel dan konstanta yang menjelaskan maksudnya.
- Mengganti interval refresh dan format tanggal/jam dengan konstanta bernama.
- Memecah validasi registrasi menjadi pemeriksaan yang jelas dan terpusat.
- Menambahkan guard clause untuk input null, ID tidak valid, dan antrean yang belum dipilih.
- Memvalidasi status antrean agar hanya status yang dikenal yang dapat digunakan.
- Memisahkan tanggung jawab Model, View, Controller, Service, dan Database.
- Menghindari penghapusan database saat skrip SQL diimpor ulang.

Catatan code review:
- Sebelumnya, `AuthService` dapat mengalami `NullPointerException` ketika username/password bernilai null; validasi null sekarang dilakukan sebelum pemanggilan `isBlank()`.
- Sebelumnya, perubahan status dapat menerima antrean null atau status null; sekarang kondisi tersebut ditolak dengan pesan kesalahan.
- Tombol lanjutan status admin sekarang memeriksa apakah antrean aktif tersedia.
- Interval pembaruan otomatis tidak lagi ditulis sebagai angka literal pada controller.

## 8. Debugging dan Verifikasi Manual

Lakukan pemeriksaan berikut melalui NetBeans:
1. Pasang breakpoint pada `AuthService.login()` untuk memeriksa nilai username, role, dan hasil pencarian akun.
2. Pasang breakpoint pada `AntreanService.ambilAntrean()` untuk memeriksa ID pasien dan nomor antrean yang dihitung.
3. Pasang breakpoint pada `AntreanService.ubahStatusAntrean()` untuk memeriksa status lama dan status tujuan.
4. Gunakan Step Over dan Step Into untuk mengikuti alur Controller -> Service -> Database.
5. Jika terjadi exception, baca stack trace dan periksa file serta nomor baris pertama yang berasal dari source project.

Checklist code review:
- Input kosong/null dan nomor telepon tidak valid ditolak.
- Pasien tidak dapat mengambil antrean kedua pada hari yang sama.
- Status antrean bergerak sesuai urutan pelayanan.
- Pasien hanya dapat melihat riwayat antreannya sendiri.
- Controller memanggil Service dan tidak menjalankan query SQL secara langsung.

## 9. Dokumentasi Javadoc

Class dan method publik pada Model serta Service dilengkapi dokumentasi Javadoc. Dokumentasi tersebut menjelaskan tujuan method, parameter, nilai kembali, dan kondisi exception bila relevan. Dokumentasi dapat dibuat menjadi HTML melalui:

```bash
mvn javadoc:javadoc
```

## 10. Penerapan 9 Materi PBO Wajib (Panduan Presentasi)

| No | Materi | Lokasi Penerapan | Penjelasan Singkat |
|---|---|---|---|
| 1 | **Class** | `model/Pengguna.java`, `model/Pasien.java`, `model/Admin.java`, `model/Antrean.java`, `database/KoneksiDatabase.java`, `service/*`, `controller/*` | Setiap entitas dan layanan dipisahkan menjadi class dengan tanggung jawab yang jelas. |
| 2 | **Object** | `AuthService.login(...)`, `RegisterController.handleDaftar()`, `AntreanService.ambilDaftar(...)` | Objek `Pasien`, `Admin`, dan `Antrean` dibuat saat login, registrasi, dan membaca data dari MySQL. |
| 3 | **Attribute** | `Pengguna` (`idPengguna`, `nama`, `username`, `password`), `Pasien` (`noTelepon`), `Admin` (`jabatan`), `Antrean` (`nomorAntrean`, `tanggalAntrean`, `statusAntrean`, `hadir`, `waktuDaftar`) | Menyimpan data identitas pengguna dan detail antrean pada masing-masing objek. |
| 4 | **Method** | `Pengguna.cocokkanPassword()`, `AuthService.login()`, `AuthService.registrasi()`, `AntreanService.ambilAntrean()`, `panggilAntrean()`, `ubahStatusAntrean()` | Menjalankan perilaku objek dan logika utama aplikasi. |
| 5 | **Constructor** | `Pengguna(...)`, `Pasien(...)`, `Admin(...)`, `Antrean(...)` | Menginisialisasi nilai awal seluruh atribut saat objek dibuat dengan `new`. |
| 6 | **Encapsulation** | Seluruh atribut di `Pengguna`, `Pasien`, `Admin`, `Antrean` | Atribut dideklarasikan `private` dan hanya diakses melalui `getter` dan `setter`. |
| 7 | **Inheritance** | `Pasien extends Pengguna` dan `Admin extends Pengguna` | `Pasien` dan `Admin` mewarisi atribut serta method umum dari superclass `Pengguna`. |
| 8 | **Polymorphism** | `tampilkanProfil()` dan `getRole()` pada `Pasien` dan `Admin` (dipanggil di `DashboardPasienController` & `DashboardAdminController` melalui tipe `Pengguna`) | Method yang sama (`pengguna.tampilkanProfil()`) menghasilkan tampilan profil berbeda sesuai jenis objek aslinya (`Pasien` vs `Admin`). |
| 9 | **Abstraction** | `public abstract class Pengguna` dengan abstract method `getRole()` dan `tampilkanProfil()` | `Pengguna` menjadi kontrak umum bagi semua jenis pengguna; tidak dapat diinstansiasi langsung dan mewajibkan setiap subclass mengisi implementasi `getRole()` dan `tampilkanProfil()`. |
