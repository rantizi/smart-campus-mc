# Test case APK final 1.0.0

Screenshot di `output/final/screenshot/`. Metode: black box di emulator (Android 11, API 30) memakai APK release `apk/PaduKampus-1.0.0.apk` (R8, 3,6 MB) dan white box lewat unit test JVM. Tanggal: 14 Desember 2026. Akun uji: `uji2@padukampus.test` lalu `uji1@padukampus.test`.

## Yang berubah dibanding minggu 3

- FR-02 lengkap: layar Kelola Mata Kuliah (tombol "Mata kuliah" di layar Jadwal) dengan pencarian dan hapus lunak mata kuliah beserta jadwal, perubahan jadwal, dan tugasnya.
- FR-07: notifikasi sebelum kelas dimulai sesuai "Menit pengingat" di Form Jadwal.
- Tema kuning-putih (nuansa LIVE Unpad) menggantikan palet biru Laporan 1 Tabel 5. Teks berwarna di atas putih memakai emas tua `#8A5F00` (kontras 5,65:1); teks gelap di atas kuning `#E3A600` (7,63:1).
- Kode: `AppContainer` dipecah menjadi `ViewModelFactories.kt`, `SesiAplikasi.kt`, dan `worker/ClassReminder*` (300 menjadi 156 baris).
- APK yang dibagikan kini build release (R8), 3,6 MB, bukan debug 14 MB. Ditandatangani kunci yang sama sehingga bisa dipasang menimpa versi 0.1.0.

## Black box di emulator

| ID | Kebutuhan | Skenario | Hasil yang diharapkan | Hasil |
|---|---|---|---|---|
| F01 | Distribusi | Pasang APK 1.0.0 di atas 0.1.0 (debug) tanpa uninstall | Terpasang, data dan sesi login tetap | Lulus |
| F02 | FR-07 | Tambah jadwal hari ini mulai 14:40, pengingat 2 menit | Notifikasi "Kelas mulai pukul 14:40 WIB" beserta nama mata kuliah dan ruangan muncul sekitar 14:38 | Lulus (muncul 14:38:09) |
| F03 | FR-07 | Ketuk notifikasi pengingat kelas | Aplikasi terbuka di layar Jadwal | Lulus |
| F04 | FR-07, FR-04 | Tambah jadwal mulai 14:45, pengingat 3 menit, lalu Catat perubahan "Kelas batal" untuk hari itu | Tidak ada notifikasi sampai lewat jam mulai | Lulus (diperiksa 14:46) |
| F05 | NFR-03 (uji ulang C05) | Logout uji2, login uji1 | Tugas, jadwal, dan mata kuliah uji2 tidak terlihat | Lulus |
| F06 | FR-02 | Jadwal, Mata kuliah, cari "uji" | Daftar tersaring (3 mata kuliah), jumlah jadwal dan tugas tampil per baris | Lulus |
| F07 | FR-02 | Hapus mata kuliah yang punya 1 tugas | Dialog menyebut "0 jadwal dan 1 tugas"; mata kuliah dan tugasnya hilang dari daftar dan layar Tugas | Lulus |
| F08 | FR-02 | Hapus mata kuliah yang punya 1 jadwal | Dialog menyebut "1 jadwal dan 0 tugas"; kartu jadwal hilang dari layar Jadwal | Lulus |
| F09 | FR-02, FR-11 | Buka Profil setelah menghapus | "0 menunggu": tombstone terkirim ke Firestore | Lulus |
| F10 | Tampilan | Beranda, Jadwal, Kelola Mata Kuliah dengan tema baru | Pita kuning, kartu putih bergaris tipis, teks terbaca | Lulus; kotak peringatan hujan diganti ke kuning muda `#FFD873` (kontras 12:1) setelah percobaan pertama memakai oranye tua yang kurang terbaca |

## White box (unit test JVM)

`./gradlew :app:testDebugUnitTest`: **62 test, 0 gagal** (54 lama + 8 baru).

| Suite | Jumlah | Cakupan |
|---|---|---|
| ClassReminderPlannerTest | 8 | Pengingat N menit sebelum kelas, waktu pengingat yang sudah lewat dikirim segera selama kelas belum mulai, kelas yang sudah mulai pindah ke minggu depan, kelas batal dilewati, ganti jam memakai jam baru, pertemuan yang sudah diproses tidak diulang, jadwal/mata kuliah terhapus tanpa pengingat, pengingat sehari sebelumnya |

## Belum diuji

- HP fisik (performa, penghemat baterai, ketepatan waktu notifikasi). WorkManager tidak menjamin notifikasi tepat pada menitnya saat mode Doze.
- Dua perangkat aktif bersamaan dengan akun yang sama.
