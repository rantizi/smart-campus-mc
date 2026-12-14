# APK PaduKampus

File `PaduKampus-1.0.0.apk` siap dipasang langsung di HP Android untuk demo. Panduan lengkap langkah demi langkah ada di [CARA_INSTALL.md](CARA_INSTALL.md).

- Versi 1.0.0 (release, diperkecil R8), paket `com.unpad.padukampus`, ukuran sekitar 3,6 MB
- Minimal Android 8.0 (API 26)
- Semua kebutuhan fungsional FR-01 sampai FR-11, termasuk hapus mata kuliah (FR-02) dan pengingat sebelum kelas (FR-07)
- Bisa dipasang menimpa versi 0.1.0 tanpa uninstall; data dan login tetap
- SHA-256: `4ed4b8b029fb05cce9248f8b57d9c43e9aec684248bca124fd8987dcaa72e0bf`

## Cara pasang

1. Unduh APK ke HP (dari GitHub: buka file ini lalu tekan "Download raw file", atau kirim lewat WhatsApp/Drive setelah `git pull`).
2. Buka file APK. Jika diminta, izinkan "Instal aplikasi tidak dikenal" untuk browser atau aplikasi Files.
3. Jika Play Protect memberi peringatan, pilih "Tetap instal". Ini wajar untuk APK di luar Play Store.
4. Login dengan akun uji atau daftar akun baru. HP perlu koneksi internet untuk login dan sinkronisasi.
5. Izinkan notifikasi saat diminta (Android 13 ke atas) agar pengingat tugas dan kelas muncul.

Konfigurasi Firebase sudah tertanam di APK, jadi `google-services.json` tidak perlu disalin.
