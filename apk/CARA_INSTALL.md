# Cara install PaduKampus di HP Android

Butuh HP Android 8.0 atau lebih baru, koneksi internet, dan sekitar 10 MB ruang kosong. Waktu yang dibutuhkan sekitar 3 menit.

## Langkah 1: Unduh APK ke HP

Pilih salah satu cara.

**Cara A, langsung dari HP (paling mudah)**

1. Buka browser di HP (Chrome).
2. Buka alamat: https://github.com/rantizi/smart-campus-mc/blob/feat/firebase-auth-sync/apk/PaduKampus-1.0.0.apk
3. Tekan tombol unduh (ikon panah ke bawah, atau "Download raw file") di kanan atas kotak file.
4. Jika Chrome bertanya "File ini mungkin berbahaya", pilih **Tetap unduh**.

**Cara B, dari laptop lewat Git**

1. Di folder repo, jalankan:
   ```
   git fetch origin
   git checkout feat/firebase-auth-sync
   git pull
   ```
2. File ada di `apk/PaduKampus-1.0.0.apk`.
3. Kirim ke HP lewat WhatsApp (sebagai **Dokumen**, bukan foto), Google Drive, atau kabel USB.

## Langkah 2: Izinkan pemasangan dari luar Play Store

1. Buka file APK dari notifikasi unduhan, aplikasi **Files/File Manager**, atau WhatsApp.
2. Jika muncul pesan "Untuk keamanan, HP Anda tidak diizinkan memasang aplikasi tidak dikenal dari sumber ini", tekan **Setelan**.
3. Aktifkan **Izinkan dari sumber ini** (nama menunya bisa "Instal aplikasi tidak dikenal" tergantung merek HP).
4. Tekan tombol kembali. Layar pemasangan muncul lagi.

## Langkah 3: Pasang

1. Tekan **Instal**.
2. Jika Google Play Protect menampilkan peringatan "Aplikasi tidak dikenal", tekan **Detail lainnya** lalu **Tetap instal**. Ini wajar karena aplikasi tidak berasal dari Play Store.
3. Tunggu sampai muncul "Aplikasi terinstal", lalu tekan **Buka**.

Sudah pernah memasang versi 0.1.0? Tidak perlu uninstall; versi 1.0.0 langsung menimpa dan data tetap ada.

## Langkah 4: Login dan izin notifikasi

1. Masuk dengan akun yang sudah ada, atau tekan **Belum punya akun? Daftar** untuk membuat akun dengan email apa saja (kata sandi minimal 6 karakter).
2. Untuk demo, akun bersama kelompok adalah `uji2@padukampus.test` (kata sandi ada di grup kelompok).
3. Saat menyimpan jadwal atau tugas pertama kali, Android 13 ke atas meminta izin notifikasi. Pilih **Izinkan** agar pengingat tugas dan kelas muncul.

## Langkah 5: Atur HP agar pengingat tepat waktu (disarankan)

Beberapa merek HP (Xiaomi, Oppo, Vivo, Realme, Samsung) menunda aplikasi di latar belakang untuk menghemat baterai.

1. Tekan lama ikon PaduKampus, pilih **Info aplikasi**.
2. Buka **Baterai**, pilih **Tidak dibatasi** (atau matikan "Optimalkan baterai").
3. Di Xiaomi, aktifkan juga **Mulai otomatis (Autostart)**.

## Jika ada masalah

| Masalah | Solusi |
|---|---|
| "Aplikasi tidak terinstal" | Hapus versi lama yang dipasang dari sumber lain, lalu ulangi. Pastikan file terunduh penuh (sekitar 3,6 MB). |
| "Paket tampaknya rusak" | Unduh ulang; jangan kirim lewat WhatsApp sebagai foto atau dalam bentuk terkompresi. |
| Tidak bisa login | Pastikan internet aktif dan email ditulis lengkap. |
| Notifikasi tidak muncul | Cek izin notifikasi di Info aplikasi dan atur baterai ke "Tidak dibatasi" (Langkah 5). |
| Cuaca kosong | Tekan **Perbarui cuaca** di Beranda saat online. |
