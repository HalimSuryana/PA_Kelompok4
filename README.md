# Roda Prima – Aplikasi Desktop Rental Kendaraan

**Proyek Akhir IF21W0508 Praktikum Pemrograman II – Kelompok 4**

## 1. Informasi Proyek

Roda Prima merupakan aplikasi desktop berbasis Java Swing yang dikembangkan untuk membantu pengelolaan operasional rental kendaraan.

Aplikasi ini menyediakan dua jenis hak akses pengguna, yaitu Admin dan Petugas. Sistem mendukung pengelolaan kendaraan, pelanggan, penyewaan, pengembalian, servis, serta laporan transaksi.

## 2. Anggota Kelompok

| Nama | NIM | GitHub |
|---|---|---|
| Halim Suryana | 243040051 | [halimsuryana](https://github.com/halimsuryana) |
| Fadli | 243040042 | [Fadlimnata](https://github.com/Fadlimnata) |
| Ega | 243040057 | [egamahendra123](https://github.com/egamahendra123) |
| Zildan | 243040065 | [zildanmajidaminuddin](https://github.com/zildanmajidaminuddin) |

## 3. Deskripsi Aplikasi

Roda Prima dirancang untuk membantu proses administrasi rental kendaraan dalam satu aplikasi desktop.

Empat proses utama yang saling berkaitan adalah:

1. Pendaftaran dan pengelolaan pelanggan.
2. Penyewaan kendaraan.
3. Pengembalian kendaraan.
4. Pengelolaan servis kendaraan.

Aplikasi menggunakan database MySQL untuk menyimpan data sehingga informasi dapat dikelola secara terstruktur.

## 4. Fitur Aplikasi

Fitur yang tersedia meliputi:

- Login dan autentikasi pengguna.
- Dashboard dan informasi statistik.
- Manajemen data kendaraan.
- Manajemen data pelanggan.
- Manajemen penyewaan kendaraan.
- Pengelolaan pengembalian kendaraan.
- Pengelolaan servis kendaraan.
- Manajemen akun pengguna dan petugas.
- Pembuatan dan pratinjau laporan.

Hak akses menu dibedakan berdasarkan peran Admin dan Petugas.

## 5. Teknologi dan Lingkungan Pengembangan

| Komponen | Versi |
|---|---|
| Java Development Kit (JDK) | 25.0.5 |
| IDE | Visual Studio Code |
| Laragon | 6.0 |
| MySQL | 8.0.30 |
| MySQL Connector/J | 26.10.0 |
| GUI | Java Swing |
| Database | MySQL |

## 6. Persyaratan Instalasi

Sebelum menjalankan aplikasi, siapkan:

1. JDK 25.0.5.
2. Visual Studio Code.
3. Extension Pack for Java pada VS Code.
4. Laragon 6.0 atau lingkungan MySQL yang kompatibel.
5. MySQL Server.
6. MySQL Connector/J yang tersedia pada folder `lib`.
7. Git untuk melakukan clone repository.

## 7. Instalasi dan Konfigurasi Database

### 7.1 Clone Repository

Buka terminal PowerShell atau terminal VS Code, kemudian jalankan:

```powershell
git clone https://github.com/halimsuryana/TugasBesarPP2_RentalKendaraan.git
cd TugasBesarPP2_RentalKendaraan
```

### 7.2 Menjalankan Laragon

1. Buka aplikasi Laragon.
2. Klik tombol **Start All**.
3. Pastikan MySQL berhasil berjalan.
4. Pastikan MySQL menggunakan port `3306`.

### 7.3 Membuat Database

1. Buka HeidiSQL atau phpMyAdmin.
2. Buat database dengan nama:

```sql
CREATE DATABASE roda_prima;
```

3. Pilih database `roda_prima`.
4. Import file:

`database/schema.sql`

5. Pastikan tabel database berhasil dibuat.

### 7.4 Konfigurasi db.properties

Pada direktori utama proyek terdapat file `db.properties.example`.

Salin file tersebut dan ubah namanya menjadi:

`db.properties`

Isi konfigurasi:

```properties
db.url=jdbc:mysql://localhost:3306/roda_prima?useSSL=false&serverTimezone=Asia/Jakarta
db.user=root
db.password=
```

Sesuaikan username dan password dengan konfigurasi MySQL pada komputer masing-masing.

**Catatan:** Jika MySQL menggunakan password, isi bagian `db.password` sesuai password MySQL lokal.

File `db.properties` digunakan untuk konfigurasi koneksi database lokal dan tidak boleh diunggah ke repository publik.

## 8. Cara Menjalankan Aplikasi di Visual Studio Code

### 8.1 Persiapan

1. Buka Visual Studio Code.
2. Pilih **File → Open Folder**.
3. Pilih folder `TugasBesarPP2_RentalKendaraan`.
4. Pastikan Extension Pack for Java sudah terpasang.
5. Pastikan Laragon dan MySQL sudah berjalan.
6. Pastikan file `db.properties` sudah tersedia.

### 8.2 Menjalankan melalui Main.java

1. Buka folder `src`.
2. Buka file `Main.java`.
3. Cari method `main`.
4. Klik tombol **Run** yang tersedia di atas method `main`.
5. Tunggu hingga halaman login Roda Prima muncul.

### 8.3 Menjalankan melalui Terminal

Pastikan terminal berada di direktori utama proyek.

Kompilasi:

```powershell
javac -cp "lib/mysql-connector-j-26.10.0.jar" -d out -sourcepath src src/Main.java
```

Jalankan aplikasi:

```powershell
java -cp "out;lib/mysql-connector-j-26.10.0.jar" Main
```

Jika berhasil, halaman login aplikasi Roda Prima akan ditampilkan.

## 9. Akun Pengujian

Berikut akun dummy yang digunakan untuk keperluan pengujian aplikasi:

| Role | Username | Password |
|---|---|---|
| Admin | admin | admin123 |
| Petugas | petugas_1 | petugas123 |

**Catatan:**

- Akun tersebut digunakan untuk pengujian aplikasi.
- Pastikan kedua akun tersedia dan aktif pada database yang digunakan.
- Password akun Petugas telah disesuaikan dengan akun yang berhasil diuji.
- Akun pengujian bukan akun untuk penggunaan produksi.

## 10. Struktur Folder Proyek

Struktur utama repository:

```text
TugasBesarPP2_RentalKendaraan/
│
├── database/
│   ├── laporan_transaksi.sql
│   ├── roda_prima.sql
│   └── schema.sql
│
├── dokumen/
│   ├── bukti_uji/
│   ├── laporan/
│   ├── presentasi/
│   ├── proposal/
│   ├── refleksi/
│   ├── backlog.md
│   └── log_kontribusi.md
│
├── lib/
│   └── mysql-connector-j-26.10.0.jar
│
├── src/
│   ├── dao/
│   ├── model/
│   ├── service/
│   ├── util/
│   ├── view/
│   └── Main.java
│
├── .gitignore
├── db.properties.example
├── README.md
├── link_video.txt
└── riwayat_repo.txt
```

Folder `out` digunakan untuk menyimpan hasil kompilasi Java dan dapat dibuat kembali ketika aplikasi dijalankan.

## 11. Panduan Integrasi Panel Anggota

Setiap anggota kelompok yang membuat modul atau halaman baru wajib mendaftarkan panel melalui `MainFrame.java`.

Tujuannya agar halaman dapat ditampilkan melalui sistem navigasi aplikasi menggunakan `CardLayout`.

### 11.1 Membuat Panel

Buat file Java sesuai modul di dalam folder `src/view`.

Contoh:

- `PanelKendaraan.java`
- `PanelPelanggan.java`

### 11.2 Mendaftarkan Panel

Gunakan method `daftarPanel()`:

```java
daftarPanel("kendaraan", new PanelKendaraan());
daftarPanel("pelanggan", new PanelPelanggan());
```

### 11.3 Menampilkan Panel

Gunakan method `tampilkanPanel()`:

```java
tampilkanPanel("kendaraan");
```

### 11.4 Ketentuan Integrasi

1. Setiap anggota bertanggung jawab terhadap modulnya.
2. Semua panel diletakkan di package `view`.
3. Nama identitas panel harus unik.
4. Panel harus didaftarkan sebelum ditampilkan.
5. Integrasi navigasi dilakukan melalui `MainFrame.java`.

## 12. Dokumentasi Pengujian

Dokumentasi kasus uji dan bukti pengujian tersedia di:

`dokumen/bukti_uji/daftar_kasus_uji.md`

Screenshot pengujian disimpan dalam folder yang sama.

Dokumentasi mencakup pengujian login Admin, login Petugas, validasi password salah, dan validasi kolom login kosong.

## 13. Keamanan dan Pengumpulan

Untuk menjaga keamanan konfigurasi dan mempermudah proses instalasi:

- Jangan menyertakan `db.properties` yang berisi kredensial database lokal.
- Sertakan `db.properties.example` sebagai template konfigurasi.
- Sertakan source code Java.
- Sertakan file SQL database yang diperlukan.
- Sertakan MySQL Connector/J pada folder `lib`.
- Sertakan dokumentasi proyek dan bukti pengujian.
- Folder hasil kompilasi `out` dapat dibuat ulang dari source code.

