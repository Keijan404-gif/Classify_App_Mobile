# Prompt Pengembangan Aplikasi Classify

Saya ingin mengembangkan dan menyempurnakan aplikasi **Classify**.
Tolong tinjau struktur dan fitur aplikasi yang sudah ada terlebih
dahulu, lalu implementasikan perubahan di bawah ini dengan tetap
mempertahankan fitur lama yang masih relevan. Jangan menghapus atau
mengubah fungsi yang sudah berjalan tanpa alasan dan tanpa memastikan
dampaknya.

## 1. Desain antarmuka dan sistem tema

-   Rapikan tampilan seluruh aplikasi agar modern, nyaman digunakan,
    konsisten, dan memiliki identitas visual Classify.
-   Gunakan palet warna pastel sebagai inspirasi dari gambar referensi
    yang saya lampirkan. Gambar tersebut hanya contoh arah warna, bukan
    palet yang harus disalin persis.
-   Sediakan **4 pilihan tema**:
    -   2 tema terang (*light themes*).
    -   2 tema gelap (*dark themes*).
-   Hindari penggunaan warna hitam murni (`#000000`) dan putih murni
    (`#FFFFFF`). Gunakan warna gelap dan terang yang lebih lembut agar
    nyaman dilihat.
-   Terapkan *smooth gradient* secara halus dan secukupnya, tanpa
    mengurangi keterbacaan.
-   Pastikan setiap tema memiliki palet yang konsisten. Ketika pengguna
    memilih satu tema, seluruh komponen aplikasi---latar belakang,
    kartu, tombol, teks, ikon, garis, navigasi, dialog, dan komponen
    lainnya---harus menyesuaikan palet tema tersebut. Ketika tema
    diganti, seluruh tampilan harus ikut berubah secara konsisten.
-   Simpan pilihan tema pengguna agar tetap digunakan ketika aplikasi
    dibuka kembali.
-   Gunakan tipografi bawaan aplikasi Classify. Hilangkan penggunaan
    tulisan atau branding "EducAlm" yang masih tersisa apabila tidak
    memang menjadi bagian dari identitas Classify.

## 2. Navigasi dan komponen antarmuka

-   Gunakan **floating pill navigation** untuk navigasi utama, dengan
    tampilan yang menyatu dengan tema aktif.
-   Tambahkan komponen **combo box** pada bagian yang membutuhkan
    pemilihan data atau opsi.
-   Tambahkan indikator **progress loading berbentuk lingkaran** ketika
    aplikasi sedang memuat data atau menjalankan proses. Tampilkan
    secara proporsional dan hindari indikator yang muncul tanpa
    kebutuhan.
-   Tambahkan fitur **sticky note** yang dapat dibuat, diedit,
    dipindahkan atau diatur, serta dihapus oleh pengguna. Perubahan isi
    catatan harus dapat disimpan.
-   Tinjau dan sesuaikan tampilan **tabel periodik** yang ada agar lebih
    rapi, mudah dibaca, dan dapat diubah atau disesuaikan sesuai
    kebutuhan aplikasi. Pertahankan fungsi utamanya dan pastikan
    perubahan tidak merusak data atau interaksi yang sudah tersedia.

## 3. Bahasa aplikasi

-   Sediakan pengaturan untuk memilih bahasa **Indonesia** atau
    **Inggris**.
-   Pastikan seluruh teks antarmuka menggunakan bahasa yang konsisten
    sesuai bahasa yang dipilih, termasuk menu, tombol, notifikasi, pesan
    kesalahan, dialog, halaman login, dan status proses.
-   Perubahan bahasa harus diterapkan ke seluruh aplikasi, bukan hanya
    halaman pengaturan.
-   Simpan pilihan bahasa agar tetap digunakan saat aplikasi dibuka
    kembali.
-   Hindari mencampur bahasa Indonesia dan Inggris dalam satu tampilan,
    kecuali untuk istilah teknis atau nama produk yang memang perlu
    dipertahankan.

## 4. Welcome screen dan alur login

### Welcome screen

-   Saat aplikasi pertama kali dibuka, tampilkan **welcome screen**
    dengan logo Classify yang saya lampirkan.
-   Buat tampilannya terinspirasi dari contoh layar *welcome* yang saya
    kirim: sederhana, menarik, modern, dan berfokus pada logo serta
    identitas aplikasi.
-   Sesuaikan warna, latar belakang, ilustrasi, tombol, dan elemen
    visual dengan tema Classify yang sedang aktif.
-   Tambahkan tombol **"Lanjutkan"** untuk menuju ke halaman login.
-   Pastikan welcome screen tetap terlihat baik pada semua pilihan tema
    terang maupun gelap.

### Login screen

-   Rapikan halaman login agar mengikuti referensi desain login yang
    saya lampirkan, tetapi jangan menyalin warna pink atau gaya warnanya
    secara mentah. Gunakan warna dari tema Classify yang sedang aktif.
-   Tambahkan fitur login menggunakan **email dan kata sandi**.
-   Buat tampilan form yang jelas, mudah digunakan, dan konsisten dengan
    komponen aplikasi lainnya.
-   Berikan validasi input dan pesan kesalahan yang informatif.
-   Jika aplikasi sudah memiliki metode autentikasi lain, pertahankan
    metode tersebut selama masih relevan dan tidak bertentangan dengan
    alur login yang baru.
-   Pastikan proses autentikasi dilakukan secara aman. Jangan menyimpan
    kata sandi dalam bentuk teks biasa atau menanamkan kredensial
    rahasia di dalam aplikasi.

## 5. Pengaturan dan penghapusan akun

-   Tambahkan fitur **hapus akun** pada bagian pengaturan akun.
-   Berikan penjelasan dan konfirmasi sebelum akun benar-benar dihapus
    agar pengguna tidak menghapus akun secara tidak sengaja.
-   Jika penghapusan akun memengaruhi data pengguna, jelaskan
    konsekuensinya sebelum konfirmasi akhir.
-   Pastikan proses penghapusan mengikuti mekanisme autentikasi dan
    keamanan yang digunakan aplikasi. Jangan hanya menghapus tampilan
    akun tanpa menangani data akun pada layanan terkait.

## 6. Fitur pengumpulan tugas kelompok

-   Tambahkan fitur untuk **pengumpulan tugas kelompok**.
-   Pengguna harus dapat membuat atau mengelola pengumpulan tugas
    berdasarkan mata pelajaran.
-   Pengaturan kelompok dan tugas harus fleksibel karena anggota,
    kelompok, atau kebutuhan pengumpulan dapat berubah ketika mata
    pelajaran berganti.
-   Sediakan informasi yang jelas, seperti nama mata pelajaran, nama
    atau deskripsi tugas, kelompok terkait, anggota kelompok bila
    diperlukan, tenggat waktu bila digunakan, serta status pengumpulan.
-   Pengguna harus dapat memperbarui informasi kelompok atau tugas
    ketika terjadi perubahan.
-   Pastikan data dari satu mata pelajaran tidak tercampur dengan data
    mata pelajaran lain.
-   Buat alur penambahan, pengubahan, penghapusan, dan pemantauan status
    pengumpulan yang mudah dipahami.

## 7. Evaluasi dan integrasi API

Tinjau dua repositori berikut untuk mencari API yang berpotensi
mendukung fitur Classify:

1.  Daftar API Lokal Indonesia:
    https://github.com/farizdotid/DAFTAR-API-LOKAL-INDONESIA
2.  Public APIs:
    https://github.com/public-apis/public-apis/blob/master/README.md

Ketentuan pemilihan dan integrasi:

-   Pelajari daftar API dari kedua repositori tersebut, lalu pilih hanya
    API yang benar-benar relevan dan bermanfaat untuk kebutuhan
    Classify.
-   Jangan menambahkan API hanya karena tersedia di daftar. Jika tidak
    ada manfaat yang jelas bagi fitur aplikasi, jangan integrasikan.
-   Untuk setiap API yang direkomendasikan, jelaskan secara singkat:
    -   Nama API dan sumber repositorinya.
    -   Kegunaan API di dalam Classify.
    -   Fitur aplikasi yang akan menggunakannya.
    -   Persyaratan penggunaan, seperti API key, autentikasi, batas
        penggunaan, atau ketentuan layanan, jika ada.
-   Periksa dokumentasi, status ketersediaan, dan cara penggunaan API
    sebelum mengintegrasikannya. Jangan menganggap API masih aktif hanya
    berdasarkan keberadaannya di daftar.
-   Utamakan API yang stabil, aman, terdokumentasi, dan sesuai
    kebutuhan.
-   Hindari integrasi yang tidak diperlukan, duplikasi fungsi, atau
    penambahan dependensi yang justru memperberat aplikasi.
-   Simpan API key dan kredensial rahasia dengan aman. Jangan menanamkan
    rahasia yang seharusnya privat langsung ke kode aplikasi.
-   Jika API yang sesuai tidak ditemukan atau tidak dapat diverifikasi,
    jelaskan hal tersebut dan jangan membuat integrasi palsu.

## 8. Konsistensi, kualitas, dan kriteria implementasi

-   Terapkan seluruh perubahan secara konsisten pada semua halaman dan
    komponen aplikasi.
-   Pastikan tema, bahasa, navigasi, tipografi, tombol, form,
    notifikasi, dan komponen lainnya mengikuti sistem desain yang sama.
-   Pastikan pilihan tema dan bahasa tersimpan dan diterapkan kembali
    ketika aplikasi dibuka.
-   Buat tampilan responsif dan pastikan komponen tetap nyaman digunakan
    pada berbagai ukuran layar.
-   Perhatikan kondisi *loading*, data kosong (*empty state*), berhasil,
    dan gagal agar pengguna selalu mendapat informasi yang jelas.
-   Pastikan fitur sticky note, tabel periodik, pengumpulan tugas
    kelompok, autentikasi, dan pengaturan akun berjalan sesuai
    fungsinya.
-   Uji perpindahan di antara keempat tema dan kedua bahasa pada
    berbagai halaman. Pastikan tidak ada teks yang tertinggal dalam
    bahasa yang salah atau komponen yang memakai warna tema lain.
-   Periksa kemungkinan bug, konflik antarkomponen, dan dampak perubahan
    terhadap fitur lama.
-   Jangan membuat fitur atau integrasi tambahan di luar kebutuhan yang
    dijelaskan tanpa alasan yang kuat.

## 9. Referensi yang saya lampirkan

Gunakan gambar yang saya kirim sebagai referensi visual dengan fungsi
berikut:

-   **Gambar palet warna:** inspirasi untuk empat pilihan tema Classify.
    Warna akhirnya boleh disesuaikan, tetapi setiap tema harus memiliki
    palet yang konsisten.
-   **Gambar logo buku:** gunakan sebagai logo Classify pada welcome
    screen dan bagian aplikasi yang membutuhkan identitas/logo.
-   **Gambar welcome dan login:** inspirasi tata letak welcome screen
    dan login screen. Pertahankan identitas dan warna tema Classify,
    bukan warna contoh pada gambar.

## Hasil yang diharapkan

Implementasikan perubahan di atas ke dalam aplikasi Classify yang sudah
ada. Utamakan kualitas, konsistensi, keamanan, kemudahan penggunaan, dan
kesesuaian dengan struktur proyek saat ini. Sebelum menyelesaikan
pekerjaan, periksa kembali setiap fitur yang diubah dan pastikan tidak
ada fungsi lama yang rusak.

Jika ada kebutuhan teknis yang belum jelas dari struktur proyek,
dokumentasi, atau sumber API, identifikasi terlebih dahulu dan jelaskan
asumsi yang digunakan. Jangan mengarang konfigurasi, kredensial,
endpoint, atau kemampuan API.
