# Mobile App — Student Application (Student Companion)

## Gambaran Umum
Sistem **Integrated School Management & Learning Ecosystem** merupakan ekosistem manajemen sekolah dan pembelajaran terintegrasi menggunakan satu backend dan database terpusat. Pada ekosistem ini, **Mobile App (Student Companion)** ditujukan khusus bagi **Siswa** agar dapat mengelola aktivitas sekolah, kegiatan belajar, tugas, jadwal, dan keuangan pribadi secara praktis melalui ponsel.

---

## Detail Fitur & Fungsionalitas

### A. Dashboard Siswa
* Jadwal pelajaran hari ini dan besok.
* Informasi seragam dan jadwal piket besok.
* Informasi jam masuk dan jam istirahat.
* Tenggat tugas minggu ini dan daftar tugas yang belum selesai.
* Pengingat ujian dan jadwal ekstrakurikuler.
* Ringkasan kehadiran dan informasi pembayaran uang kas.

### B. Akademik
* Melihat jadwal pelajaran, termasuk jadwal ganjil dan genap.
* Melihat daftar mata pelajaran dan nilai UH, UTS, serta UAS.
* Melihat kalender akademik, jadwal ujian, dan hari libur nasional.

### C. Tugas dan Kegiatan
* Melihat tugas individu dan tugas kelompok.
* Mengumpulkan tugas dan melihat status pengumpulan.
* Melihat tenggat waktu dan jadwal ekstrakurikuler.

### D. Keuangan Pribadi
* Melakukan pembayaran uang kas dan melihat riwayat pembayaran.
* Mencatat uang jajan, pemasukan, dan pengeluaran.
* Membuat serta memantau target tabungan.

### E. Ruang Belajar
* Menggunakan timer Pomodoro untuk fokus belajar.
* Membaca dan mengelola e-book melalui rak buku digital.
* Membuat catatan digital dan menyimpan foto papan tulis.
* Mengakses kalkulator dan tabel periodik.

### F. Pengingat dan Personalisasi
* Menerima pengingat tugas, ujian, dan pembayaran kas.
* Mengatur pengingat malam untuk persiapan sekolah besok.
* Mengatur nama panggilan, widget HP, tema, warna, dan mode tampilan.
* Mengatur hari sekolah, menggunakan format waktu 24 jam, serta mencadangkan data.

---

## Contoh Use Case
Siswa membuka aplikasi pada malam hari untuk memeriksa jadwal pelajaran besok, mengetahui seragam dan jadwal piket, memastikan tugas sudah selesai, lalu menerima pengingat untuk menyiapkan perlengkapan sekolah.

---

## Hak Akses Siswa (Role-Based Access Control)

| Aktivitas | Hak Akses Siswa (Mobile) |
| :--- | :--- |
| Melihat jadwal | Ya |
| Mengatur jadwal sekolah | Tidak |
| Melihat nilai | Ya |
| Input dan mengubah nilai | Tidak |
| Membuat dan memeriksa tugas | Kumpulkan tugas |
| Menginput kehadiran | Tidak |
| Melihat kehadiran | Ya |
| Mengelola akun pengguna | Profil sendiri |
| Mengelola kelas dan guru | Tidak |
| Pembayaran uang kas | Membayar dan melihat riwayat |

---

## Alur Kerja & Integrasi Sistem
1. **Menerima Tugas:** Siswa menerima notifikasi tugas baru yang dibuat oleh Guru (Desktop), membaca instruksi, dan mengumpulkan tugas melalui Mobile App.
2. **Melihat Penilaian:** Setelah Guru memeriksa pekerjaan dan memberikan nilai, siswa dapat langsung melihat hasil penilaian dan umpan balik di aplikasi.
3. **Sinkronisasi Terpusat:** Seluruh data jadwal, tugas, nilai, dan kehadiran tersinkronisasi secara konsisten melalui API dari backend dan database terpusat.
