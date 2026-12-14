# Laporan akhir dan presentasi final (APK 1.0.0)

- `LaporanAkhir_PaduKampus_v2.docx` / `.pdf`: laporan akhir 15 halaman sesuai template.
- `Presentasi_PaduKampus_v2.pptx` / `.pdf`: presentasi 10 slide.
- `scripts/`: salinan `laporanakhir.js`, `lib.js`, `toc.py`, `slides.js` dari `output/minggu-03/scripts/`
  yang diperbarui (`laporanakhir_v2.js`, `slides_v2.js`), ditambah `prepare_images.py`,
  `export_pdf.py`, dan `build.py`. File di `output/minggu-03/` tidak diubah.
- `img/`: gambar hasil `prepare_images.py`.
- `screenshot-baru/`: tempat screenshot 1.0.0 Jadwal, Tugas, Peta, Profil (lihat README di dalamnya).

## Build ulang (Windows, butuh Microsoft Word dan PowerPoint)

```bash
npm install --prefix <folder> docx@9 pptxgenjs jszip
pip install pillow pymupdf pywin32
cd output/laporan-akhir-final/scripts
NODE_PATH=<folder>/node_modules python build.py
NODE_PATH=<folder>/node_modules python build.py --slides --apply-theme <skill pptx>/scripts/apply_theme.js
```

`build.py` membangun laporan dua tahap: nomor halaman Daftar Isi diambil dari PDF tahap pertama lalu
diperiksa ulang setelah tahap kedua.
