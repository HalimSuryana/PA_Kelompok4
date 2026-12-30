# Refleksi Individu — Proyek Akhir Praktikum Pemrograman 2

* **Nama:** Halim Suryana
* **NPM:** 243040051
* **Program Studi:** S1 Teknik Informatika, Universitas Pasundan
* **Kelompok:** Kelompok 4
* **Peran:** Ketua Kelompok (*Project Lead*), Audit Teknis, & Pengujian
* **Proyek:** Aplikasi Desktop Rental Kendaraan "Roda Prima" (`TugasBesarPP2_RentalKendaraan`)

---

## 1. Peran dan Kontribusi Saya
Dalam pengembangan aplikasi desktop **Roda Prima** berbasis **Java Swing** dan **MySQL** ini, saya berperan sebagai ketua kelompok sekaligus penanggung jawab audit teknis dan pengujian awal. Kontribusi utama saya meliputi:
* **Manajemen Repositori & Alur Kerja Tim:** Mengelola repositori GitHub (`main` dan branch fitur), membagi tugas dan *milestone* per minggu untuk anggota tim (Fadli pada modul Kendaraan & Servis, Ega pada modul Pelanggan & Penyewaan, dan Zildan pada modul Laporan & Cetak), serta memastikan seluruh perubahan fitur siap digabungkan ke branch `main`.
* **Audit Teknis (Issue #42 / No. 39):** Memverifikasi kepatuhan kode terhadap standar proyek, yaitu memastikan tidak ada kueri SQL langsung di layer *view*, seluruh kueri database menggunakan `PreparedStatement`, file kredensial `db.properties` sudah diabaikan oleh `.gitignore`, serta mengecek penerapan `SwingWorker` untuk akses data (terverifikasi pada `LoginFrame.java`).
* **Pengujian & Dokumentasi:** Melaksanakan skenario pengujian awal (**UJ-01 sampai UJ-04** untuk modul login), menyiapkan bukti *screenshot*, serta menyusun kesiapan dokumen dan paket pengumpulan akhir agar sesuai antara demo video dan kode di branch `main`.

## 2. Kendala yang Dihadapi dan Cara Mengatasinya
Selama proses pengerjaan, ada beberapa kendala teknis dan kolaborasi yang sempat muncul:
* **Error *Cache* Java di VS Code:** Setelah melakukan `git pull` dari GitHub, muncul error merah `cannot be resolved to a type` pada `MainFrame.java` meskipun file `PanelLaporan.java` dan `PanelServis.java` sebenarnya sudah ada di folder `src/view/`. Masalah ini berhasil diatasi dengan menjalankan perintah **`Clean Java Language Server Workspace`** untuk menyegarkan kembali indeks ekstensi Java di VS Code.
* **Sinkronisasi Branch & Kontribusi Git:** Sempat terjadi perbedaan tampilan antara laptop saya dan anggota tim (fitur cetak laporan belum muncul di branch `main` karena belum di-*push*) serta ketidakcocokan email *commit* salah satu anggota sehingga belum tampil di daftar *Contributors* GitHub. Kami mengatasinya dengan mengecek `git log`, memastikan email Git terhubung ke akun GitHub yang benar, dan menyepakati agar seluruh fitur final di-*push* serta digabungkan (*merge*) ke branch `main` sebelum perekaman video dan pengujian asisten laboratorium.

## 3. Pembelajaran yang Didapat
Melalui proyek ini, saya mendapatkan banyak pengalaman praktis yang tidak hanya terbatas pada penulisan kode Java, antara lain:
* Memahami pentingnya arsitektur berlapis (**Model, DAO, Service, dan View**) pada aplikasi desktop Java Swing + MySQL agar kode lebih rapi, aman dari *SQL Injection* (`PreparedStatement`), dan mudah dikerjakan bersama.
* Memahami alur kolaborasi Git/GitHub secara nyata, termasuk cara melakukan `git pull`, menangani perbedaan branch, dan memastikan konsistensi kode antar laptop anggota tim.
* Menyadari pentingnya **audit teknis, pengujian terstruktur, dan dokumentasi** sejak awal agar aplikasi siap didemonstrasikan dan diuji dari nol tanpa kendala.

## 4. Rencana Perbaikan ke Depan
Jika mengerjakan proyek serupa di masa mendatang, saya ingin lebih disiplin dalam menerapkan `SwingWorker` secara merata di seluruh panel yang mengakses database, melakukan *merge* ke branch `main` lebih awal secara berkala agar integrasi lebih cepat diuji, serta membuat catatan pengujian yang lebih lengkap sejak fitur pertama selesai dibuat.
