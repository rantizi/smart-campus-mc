"""Nomor halaman Daftar Isi dari PDF (disalin dari output/minggu-03/scripts/toc.py).

Perubahan: memakai PyMuPDF karena pdfinfo tidak tersedia di semua mesin, dan nama skrip
laporan serta file keluaran diberikan sebagai argumen.

    python toc.py laporan.pdf laporanakhir_v2.js toc.json
"""
import json
import re
import sys

import pymupdf

pdf, script, out = sys.argv[1], sys.argv[2], sys.argv[3]
items = re.findall(r"\['([^']+)', [01]\]", open(script, encoding='utf-8').read())
doc = pymupdf.open(pdf)
toc = {}
for pg in range(3, doc.page_count + 1):  # halaman 1 judul, 2 daftar isi
    for line in doc[pg - 1].get_text().splitlines():
        for it in items:
            if it not in toc and line.strip() == it:
                toc[it] = pg
json.dump(toc, open(out, 'w', encoding='utf-8'), ensure_ascii=False)
print(doc.page_count, 'halaman; hilang:', [i for i in items if i not in toc])
print(toc)
