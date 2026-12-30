# Daftar Kasus Uji – Roda Prima

Lingkungan: JDK 25.0.5, VS Code, MySQL 8.0.30 (Laragon), Connector/J 26.10.0.
Versi kode: 0af97c5 (Trigger refresh grafik contributors)
Simpan screenshot tiap kasus di folder ini dengan nama sesuai ID (mis. `UJ-01.png`).

| ID | Fitur | Jenis | Skenario | Input | Hasil harapan | Hasil aktual | Status | Bukti |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| UJ-01 | F1 | Normal | Login Admin | admin / admin123 | Masuk, sidebar 8 menu | Login berhasil dan dashboard Admin terbuka dengan 8 menu sidebar. | Lulus | UJ-01.png |
| UJ-02 | F1 | Normal | Login Petugas | petugas_1 / petugas123 | Masuk, sidebar 5 menu | Login berhasil dan dashboard Petugas terbuka dengan 5 menu sidebar. | Lulus | UJ-02.png |
| UJ-03 | F1 | Masukan salah | Password salah | admin / salah123 | Ditolak, muncul pesan salah | Login ditolak dan muncul pesan "Username atau kata sandi salah." | Lulus | UJ-03.png |
| UJ-04 | F4 | Masukan salah | Kolom login kosong | Username kosong dan password kosong | Pesan "wajib diisi" | Login tidak diproses dan muncul pesan "Username dan kata sandi wajib diisi." | Lulus | UJ-04.png |
| UJ-05 | F3 | Normal | Data kendaraan Toyota Rush dengan plat D 2468 KL berhasil disimpan dan tampil pada tabel kendaraan. | Lulus | UJ-05.jpeg |
| UJ-06 | F4 | Masukan salah | Penambahan kendaraan dengan plat nomor yang sudah terdaftar ditolak oleh sistem. | Lulus | UJ-06.jpeg |
| UJ-07 | F4 | Batas | Input harga sewa 0 dan -1000 ditolak oleh sistem karena harga harus positif. | Lulus | UJ-07.jpeg |
| UJ-08 | F5 | Normal | Cari kendaraan | Kata kunci "Avanza" | Hanya data sesuai yang tampil | Pencarian Avanza berhasil menampilkan data kendaraan yang sesuai. | Lulus | UJI-08.jpeg |
| UJ-09 | F2 | Lintas modul | Sewa kendaraan (P2) | Pelanggan + kendaraan Tersedia | Penyewaan dan detail tercatat, status kendaraan jadi Disewa | | Belum | UJ-09.png |
| UJ-10 | F2 | Lintas modul | Kendaraan servis (P4) lalu coba disewa | Kendaraan berstatus Servis | Tidak muncul di pilihan sewa | | Belum | UJ-10.png |
| UJ-11 | F2 | Lintas modul | Pengembalian terlambat (P3) | Tanggal kembali lewat rencana | Denda terhitung, kendaraan jadi Tersedia | | Belum | UJ-11.png |
| UJ-12 | F6 | Normal | Laporan berparameter | Rentang tanggal + jenis | Pratinjau benar, total sesuai, bisa dicetak | | Belum | UJ-12.png |

### Catatan perbaikan

- UJ-02: Username akun Petugas pada database adalah `petugas_1`, bukan `petugas`. Password akun Petugas direset menjadi `petugas123` menggunakan mekanisme hash SHA-256 dengan salt. Setelah reset, login berhasil dan sidebar menampilkan 5 menu.
- UJ-01, UJ-02, UJ-03, dan UJ-04 berhasil dijalankan sesuai hasil yang diharapkan.
