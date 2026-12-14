# Naskah demo PaduKampus (sekitar 12 menit, 3 pembicara)

Naskah ini dibaca saat demo aplikasi langsung di HP yang ditayangkan ke proyektor. Pembicara: **Fadhli** (Dokumentasi dan QA), **Alfarisy** (frontend), **Rantizi** (backend). Satu orang memegang HP (disarankan Alfarisy), pembicara lain membaca naskah sambil menunjuk layar. Kolom "Tindakan di HP" dikerjakan oleh pemegang HP saat kalimat dibacakan.

Pembagian waktu:

| Bagian | Pembicara | Waktu | Durasi |
|---|---|---|---|
| 1. Pembuka dan masalah | Fadhli | 00:00 - 01:30 | 1,5 menit |
| 2. Login dan Beranda | Alfarisy | 01:30 - 03:30 | 2 menit |
| 3. Jadwal, perubahan jadwal, kelola mata kuliah | Alfarisy | 03:30 - 06:00 | 2,5 menit |
| 4. Tugas dan pengingat | Rantizi | 06:00 - 08:00 | 2 menit |
| 5. Peta kampus | Rantizi | 08:00 - 09:00 | 1 menit |
| 6. Luring dan sinkronisasi cloud | Rantizi | 09:00 - 10:30 | 1,5 menit |
| 7. Pengujian dan penutup | Fadhli | 10:30 - 12:00 | 1,5 menit |

## Persiapan (H-1 dan 15 menit sebelum demo)

1. Pasang `apk/PaduKampus-1.0.0.apk` di HP demo (lihat [apk/CARA_INSTALL.md](../apk/CARA_INSTALL.md)), login sekali dengan akun demo `uji2@padukampus.test`, izinkan notifikasi.
2. HP online, mode Jangan Ganggu mati, kecerahan penuh, rotasi layar dikunci tegak.
3. Siapkan screen mirroring HP ke proyektor (`scrcpy` di laptop atau fitur cast HP) dan uji sebelum giliran.
4. **15 menit sebelum demo**, buat dua data pancingan notifikasi:
   - Tugas "Demo pengingat tugas", mata kuliah Mobile Computing, deadline = jam mulai demo + 9 menit, menit pengingat 2. Notifikasi akan muncul sekitar menit ke-7 demo (bagian 4).
   - Jadwal "Demo pengingat kelas" pada hari itu, jam mulai = jam mulai demo + 9 menit, jam selesai satu jam setelahnya, menit pengingat 2. Notifikasi muncul sekitar menit ke-7 juga.
   - Setelah membuat keduanya, buka Profil dan pastikan tertulis "0 menunggu".
5. Logout sekali agar demo dimulai dari layar Login.
6. Cadangan bila HP atau jaringan bermasalah: screenshot di `output/minggu-03/screenshot/` atau emulator di laptop.

## 1. Pembuka dan masalah (Fadhli, 00:00 - 01:30)

| Tindakan di HP | Naskah |
|---|---|
| Layar Login tampil di proyektor | "Selamat pagi/siang, Bapak/Ibu dosen dan teman-teman. Kami kelompok PaduKampus: saya Fadhli di dokumentasi dan pengujian, Alfarisy di tampilan aplikasi, dan Rantizi di data dan cloud." |
| | "Masalah yang kami angkat sederhana tapi sering dialami mahasiswa: jadwal kuliah ada di portal akademik yang kurang nyaman dibuka di HP, sehingga banyak yang menyimpan jadwal sebagai screenshot. Kalau dosen memindahkan ruangan atau membatalkan kelas, screenshot itu tidak ikut berubah. Tugas tersebar di LMS, grup WhatsApp, dan catatan pribadi, dan ruangan di gedung PPBS sering membingungkan mahasiswa baru." |
| | "PaduKampus menyatukan jadwal, perubahan jadwal, tugas dengan pengingat, peta ruangan, dan cuaca kampus dalam satu aplikasi Android. Data tersimpan di HP sehingga tetap bisa dipakai tanpa sinyal, lalu dicadangkan ke cloud. Silakan Alfarisy." |

## 2. Login dan Beranda (Alfarisy, 01:30 - 03:30)

| Tindakan di HP | Naskah |
|---|---|
| Ketik email `bukan-email` dan kata sandi `123`, tekan Masuk | "Pertama, login. Kalau format email salah atau kata sandi terlalu pendek, aplikasi langsung memberi tahu tanpa mengirim apa pun ke server." |
| Hapus isian, masukkan `uji2@padukampus.test` dan kata sandi akun demo, tekan Masuk | "Sekarang dengan akun yang benar. Login memakai Firebase Authentication. Setelah masuk, data milik akun ini ditarik dari cloud ke HP." |
| Beranda tampil | "Ini Beranda. Di bagian atas ada pita kuning dengan nuansa LIVE Unpad supaya terasa akrab bagi mahasiswa Unpad." |
| Tunjuk kartu Cuaca | "Kartu pertama adalah cuaca kampus Jatinangor dari Open-Meteo, lengkap dengan peluang hujan per jam. Kalau peluang hujan tinggi, kotaknya berwarna kuning sebagai peringatan, berguna untuk memutuskan bawa payung atau tidak sebelum berangkat. Data cuaca disimpan 30 menit agar hemat kuota." |
| Tunjuk Kelas berikutnya dan Jadwal hari ini | "Di bawahnya ada kelas berikutnya beserta ruangan dan lantainya, lalu jadwal hari ini." |
| Tunjuk Tugas terdekat | "Paling bawah, tugas dengan deadline terdekat. Jadi cukup buka satu layar ini di pagi hari untuk tahu apa yang perlu disiapkan." |

## 3. Jadwal, perubahan jadwal, kelola mata kuliah (Alfarisy, 03:30 - 06:00)

| Tindakan di HP | Naskah |
|---|---|
| Ketuk menu Jadwal, geser ke hari yang ada kelasnya | "Ini layar Jadwal. Jadwal disusun per hari, dan tombol Sebelumnya dan Berikutnya untuk pindah tanggal. Ruangannya memakai kode yang sama dengan portal akademik, misalnya PPBS B." |
| Menu titik tiga di satu kartu, Catat perubahan, pilih Pindah ruangan, pilih ruangan, Simpan | "Misalnya dosen mengumumkan kelas minggu ini pindah ruangan. Kita catat perubahannya hanya untuk tanggal itu. Kartunya langsung menampilkan label pindah ruangan, sedangkan jadwal minggu depan tetap di ruangan asli." |
| Buka lagi Catat perubahan, Hapus perubahan pada tanggal ini | "Perubahan ini juga bisa dihapus kalau ternyata tidak jadi." |
| Tombol +, ketik "Data" di Nama mata kuliah, pilih Data Mining | "Untuk menambah jadwal, tekan tombol plus. Daftar mata kuliah sudah berisi 69 mata kuliah dari kurikulum S-1 Teknik Informatika, sehingga kode dan SKS terisi otomatis. Ada juga isian menit pengingat sebelum kelas, nanti kita lihat notifikasinya." |
| Tekan Batal, lalu tombol Mata kuliah | "Mata kuliah dikelola di layar ini. Ada pencarian, dan setiap baris menunjukkan berapa jadwal dan tugas yang terkait." |
| Ketik nama satu mata kuliah kurikulum yang tidak diambil (misalnya "Grafika"), tekan ikon hapus | "Mata kuliah yang tidak diambil bisa dihapus. Aplikasi meminta konfirmasi dan menyebutkan berapa jadwal dan tugas yang ikut terhapus. Penghapusan ini ikut tersinkron ke cloud. Selanjutnya Rantizi untuk tugas dan data." |
| Tekan Hapus, lalu kembali ke Jadwal | |

## 4. Tugas dan pengingat (Rantizi, 06:00 - 08:00)

| Tindakan di HP | Naskah |
|---|---|
| Ketuk menu Tugas | "Ini daftar tugas, bisa difilter semua, belum selesai, atau selesai. Tugas yang lewat deadline diberi tanda terlambat." |
| Tambah tugas, isi mata kuliah, judul, deadline, sumber LMS, menit pengingat 60, Simpan | "Saat menambah tugas, kita isi mata kuliah, judul, deadline, sumber tugasnya, misalnya dari LMS atau grup kelas, dan berapa menit sebelum deadline ingin diingatkan." |
| Tandai satu tugas Selesai | "Tugas yang sudah dikumpulkan cukup ditandai selesai." |
| Tunggu notifikasi data pancingan (sekitar menit ke-7), tarik panel notifikasi | "Tadi sebelum demo kami membuat satu tugas dan satu jadwal pancingan. Ini notifikasinya muncul: pengingat tugas, dan pengingat kelas yang berisi jam mulai, nama mata kuliah, dan ruangannya. Pengingat kelas ini mengikuti perubahan jadwal: kalau kelas dibatalkan, notifikasinya tidak muncul, dan kalau jamnya diganti, notifikasinya ikut jam baru." |
| Ketuk notifikasi kelas | "Kalau notifikasi diketuk, aplikasi langsung membuka layar Jadwal." |

Jika notifikasi belum muncul, lanjutkan ke bagian 5 dan tunjukkan notifikasi saat muncul.

## 5. Peta kampus (Rantizi, 08:00 - 09:00)

| Tindakan di HP | Naskah |
|---|---|
| Ketuk menu Peta | "Ini peta kampus memakai OpenStreetMap, tanpa biaya dan tanpa kunci API. Penanda menunjukkan gedung PPBS A sampai D." |
| Ketik "205" di pencarian, pilih salah satu hasil | "Kita bisa mencari ruangan, misalnya 205. Peta langsung berpindah ke gedungnya, dan kartu di bawah menunjukkan nama ruangan, gedung, dan lantainya. Ini membantu mahasiswa baru yang belum hafal gedung." |

## 6. Luring dan sinkronisasi cloud (Rantizi, 09:00 - 10:30)

| Tindakan di HP | Naskah |
|---|---|
| Nyalakan mode pesawat, buka Tugas, tandai satu tugas Selesai | "Sekarang HP kami matikan sinyalnya. Aplikasi tetap bisa dipakai karena semua data tersimpan di database Room di HP." |
| Buka Profil | "Di Profil terlihat ada satu perubahan yang menunggu dikirim." |
| Matikan mode pesawat, tekan Sinkronkan sekarang | "Begitu online lagi, perubahan dikirim ke Cloud Firestore dan angka menunggu kembali nol. Data setiap akun disimpan terpisah, dan aturan keamanan Firestore hanya mengizinkan pemilik akun membaca datanya sendiri. Kami sudah menguji: akun lain tidak bisa melihat jadwal dan tugas akun ini. Kembali ke Fadhli." |

## 7. Pengujian dan penutup (Fadhli, 10:30 - 12:00)

| Tindakan di HP | Naskah |
|---|---|
| Kembali ke Beranda | "Dari sisi pengujian, kami menjalankan 62 unit test dan seluruhnya lulus, serta 30 skenario uji di emulator ditambah 10 skenario untuk versi final, termasuk hapus mata kuliah, pengingat kelas, dan isolasi antarakun." |
| | "Untuk optimasi, versi release dikecilkan dengan R8 dari 14 MB menjadi 3,6 MB, dan kode dipecah per modul agar mudah dirawat: data, tampilan, dan pekerja latar belakang terpisah." |
| | "Keterbatasan yang masih ada: kami baru menguji di sedikit HP fisik, dan pengingat bisa sedikit terlambat bila HP dalam mode hemat baterai, karena Android mengatur waktu pekerjaan latar belakang." |
| | "Semua kebutuhan fungsional di Laporan 1, FR-01 sampai FR-11, sudah terpenuhi. Terima kasih, kami persilakan pertanyaan." |

## Pertanyaan yang mungkin muncul

| Pertanyaan | Penjawab | Jawaban singkat |
|---|---|---|
| Kenapa memakai Room dan Firestore sekaligus? | Rantizi | Room membuat aplikasi tetap berjalan tanpa sinyal; Firestore menjaga data tidak hilang saat ganti HP. Room menjadi sumber tampilan, Firestore cadangan. |
| Bagaimana kalau data diubah di dua HP? | Rantizi | Berlaku last-write-wins berdasarkan waktu perubahan terakhir. Sudah diuji lewat unit test, belum dengan dua HP sungguhan. |
| Apakah pengingat pasti tepat waktu? | Fadhli | Di emulator muncul tepat pada menitnya. Di HP dengan penghemat baterai, Android bisa menunda beberapa menit karena memakai WorkManager. |
| Kenapa warnanya kuning? | Alfarisy | Menyesuaikan nuansa LIVE Unpad. Teks berwarna tetap memenuhi kontras minimal 4,5:1 agar terbaca. |
| Bagaimana kalau mata kuliah terhapus tidak sengaja? | Alfarisy | Ada dialog konfirmasi yang menyebut jumlah jadwal dan tugas yang ikut terhapus. Penghapusan bersifat lunak di database, tetapi belum ada tombol pulihkan di aplikasi. |
| Apakah data pengguna lain bisa dibaca? | Rantizi | Tidak. Aturan Firestore hanya mengizinkan pemilik akun; akses lintas akun ditolak. |
