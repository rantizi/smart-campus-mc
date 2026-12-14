"""Membangun laporan akhir v2 (dan presentasi v2 dengan --slides) di output/laporan-akhir-final/.

Butuh: Node.js dengan paket docx@9, pptxgenjs, jszip (NODE_PATH menunjuk node_modules-nya),
Python dengan Pillow, PyMuPDF, pywin32, serta Microsoft Word/PowerPoint untuk ekspor PDF.

    NODE_PATH=<node_modules> python build.py [--slides] [--apply-theme <apply_theme.js>]
"""
from pathlib import Path
import json
import os
import subprocess
import sys

HERE = Path(__file__).resolve().parent
OUT = HERE.parent
PY = sys.executable


def run(*cmd, **kw):
    print('>', ' '.join(str(c) for c in cmd))
    subprocess.run([str(c) for c in cmd], check=True, cwd=HERE, **kw)


def report(v):
    docx = OUT / f'LaporanAkhir_PaduKampus_{v}.docx'
    pdf = OUT / f'LaporanAkhir_PaduKampus_{v}.pdf'
    script = f'laporanakhir_{v}.js'
    toc = HERE / f'toc_{v}.json'
    if toc.exists():
        toc.unlink()
    run('node', script, docx)
    run(PY, 'export_pdf.py', docx, pdf)
    run(PY, 'toc.py', pdf, script, toc)
    first = json.loads(toc.read_text(encoding='utf-8'))
    run('node', script, docx, toc)  # tahap 2: nomor halaman di Daftar Isi
    run(PY, 'export_pdf.py', docx, pdf)
    run(PY, 'toc.py', pdf, script, toc)
    second = json.loads(toc.read_text(encoding='utf-8'))
    toc.unlink()
    if first != second:
        sys.exit('Nomor halaman berubah setelah Daftar Isi diisi; jalankan ulang build.')
    print('Daftar Isi stabil.')


def slides(apply_theme):
    pptx = OUT / 'Presentasi_PaduKampus_v2.pptx'
    env = dict(os.environ, APPLY_THEME=apply_theme)
    run('node', 'slides_v2.js', pptx, env=env)
    run(PY, 'export_pdf.py', pptx, OUT / 'Presentasi_PaduKampus_v2.pdf')


if __name__ == '__main__':
    run(PY, 'prepare_images.py')
    if '--slides' in sys.argv:
        slides(sys.argv[sys.argv.index('--apply-theme') + 1])
    else:
        report('v3' if '--v3' in sys.argv else 'v2')
