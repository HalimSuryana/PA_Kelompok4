# Refleksi Individu – Proyek Akhir Praktikum Pemrograman 2

**Nama:** Fadlimnata  
**NPM:** 243040042 
**Program Studi:** S1 Teknik Informatika, Universitas Pasundan  
**Kelompok:** Kelompok 4  
**Proyek:** Aplikasi Desktop Rental Kendaraan "Roda Prima" (TugasBesarPP2_RentalKendaraan)

---

## 1. Peran dan Kontribusi Saya

Dalam pengembangan aplikasi desktop **Roda Prima** berbasis **Java Swing** dan **MySQL**, saya berkontribusi pada bagian pengujian fitur kendaraan dan dokumentasi hasil pengujian. Tugas saya berfokus pada memastikan fitur kendaraan berjalan sesuai kebutuhan serta mencatat hasil pengujian sebagai bukti bahwa fitur telah berfungsi dengan baik.

Kontribusi utama yang saya lakukan meliputi:

- **Pengujian Fitur Kendaraan (UJ-05 sampai UJ-08):** Melakukan pengujian penambahan data kendaraan, validasi plat nomor duplikat, validasi harga sewa, serta pencarian kendaraan berdasarkan kata kunci.
- **Pengujian Validasi Data:** Memastikan sistem menolak input plat nomor yang sudah terdaftar serta harga sewa bernilai nol atau negatif.
- **Pengujian Fitur Pencarian:** Menguji pencarian kendaraan menggunakan kata kunci "Avanza" dan memastikan data Toyota Avanza dengan plat nomor D 1234 AB dapat ditampilkan pada tabel.
- **Dokumentasi Pengujian:** Mencatat hasil aktual setiap kasus pengujian ke dalam `dokumen/bukti_uji/daftar_kasus_uji.md` dan menyiapkan screenshot sebagai bukti pengujian.
- **Manajemen Repository:** Menggunakan Git dan GitHub untuk melakukan sinkronisasi branch, memperbarui kode dari branch `main`, membuat branch pekerjaan, serta mengelola perubahan agar pekerjaan tetap terpisah dari kontribusi anggota lain.

## 2. Kendala yang Dihadapi dan Cara Mengatasinya

Selama proses pengerjaan, terdapat beberapa kendala yang saya hadapi, antara lain:

- **Memastikan Hasil Pengujian Sesuai Harapan:** Saya perlu memeriksa setiap fitur berdasarkan skenario dan hasil yang diharapkan. Untuk mengatasinya, saya melakukan pengujian secara bertahap dan membandingkan hasil aktual dengan kriteria keberhasilan pada daftar kasus uji.
- **Pengujian Validasi Input:** Pengujian perlu memastikan bahwa data yang tidak sesuai aturan tidak diterima oleh sistem. Saya mengatasinya dengan mencoba input yang valid maupun tidak valid, seperti plat nomor yang sudah terdaftar dan harga sewa nol atau negatif.
- **Dokumentasi Bukti Pengujian:** Hasil pengujian harus dicatat secara jelas dan disertai screenshot. Saya mengatasinya dengan menyimpan bukti berdasarkan ID kasus pengujian agar mudah diperiksa kembali.
- **Pengelolaan Git dan Branch:** Saya perlu memastikan pekerjaan dilakukan pada branch yang tepat agar tidak mengganggu perubahan pada branch utama. Saya mengatasinya dengan melakukan `git checkout`, `git pull`, membuat branch pekerjaan sendiri, dan memeriksa status repository menggunakan `git status`.

## 3. Pembelajaran yang Didapat

Melalui pengerjaan proyek ini, saya memperoleh beberapa pengalaman dan pembelajaran, yaitu:

- Memahami pentingnya pengujian perangkat lunak untuk memastikan fitur aplikasi berjalan sesuai kebutuhan.
- Memahami penerapan validasi input untuk mencegah data yang tidak sesuai tersimpan ke dalam database.
- Mengetahui cara menguji fitur pencarian dan memeriksa kesesuaian hasil yang ditampilkan pada tabel aplikasi.
- Belajar menyusun dokumentasi pengujian yang sistematis, mulai dari skenario, input, hasil harapan, hasil aktual, hingga bukti screenshot.
- Memahami penggunaan Git dan GitHub untuk mengelola branch, melakukan sinkronisasi kode, serta menggabungkan hasil pekerjaan melalui Pull Request.
- Menyadari pentingnya komunikasi dan koordinasi antaranggota kelompok agar setiap fitur dapat diuji dan dikembangkan secara terstruktur.

## 4. Rencana Perbaikan ke Depan

Jika mengerjakan proyek serupa di masa mendatang, saya ingin meningkatkan ketelitian dalam melakukan pengujian, terutama dengan membuat skenario pengujian normal, masukan salah, dan pengujian batas sejak awal pengembangan. Saya juga ingin lebih konsisten dalam mencatat setiap hasil pengujian dan menyimpan bukti screenshot agar dokumentasi tidak tertinggal.

Selain itu, saya akan meningkatkan pemahaman terhadap kode program dan alur integrasi antara antarmuka, proses bisnis, dan database. Dalam penggunaan Git dan GitHub, saya ingin lebih disiplin melakukan sinkronisasi branch serta memastikan setiap perubahan telah diuji sebelum dibuat Pull Request.

Dengan pengalaman ini, saya menjadi lebih memahami bahwa kualitas aplikasi tidak hanya ditentukan oleh keberhasilan membuat fitur, tetapi juga oleh ketelitian dalam melakukan pengujian, dokumentasi, dan kerja sama tim.