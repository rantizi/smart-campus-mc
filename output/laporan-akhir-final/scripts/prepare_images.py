"""Menyiapkan gambar laporan akhir v2 dan presentasi v2 di ../img (file sumber hanya dibaca).

- Diagram use case, ERD, alur navigasi, dan diagram sinkron diambil dari
  output/minggu-03/laporan/LaporanAkhir_PaduKampus.docx (urutan gambar di dokumen), sehingga
  sama persis dengan laporan sebelumnya.
- Wireframe dari output/minggu-01/wireframe/wireframe_semua.png.
- Screenshot APK 1.0.0 dari output/final/screenshot/ dipotong sama seperti laporan sebelumnya:
  buang 83 px atas (status bar) dan 132 px bawah (bilah navigasi), lalu 420 x 803 px.
- Jadwal, Tugas, Peta, Profil diambil dari ../screenshot-baru/{jadwal,tugas,peta,profil}.(png|jpg)
  bila ada; bila belum ada dibuat gambar PLACEHOLDER yang jelas.

Jalankan dari folder mana saja: python prepare_images.py
"""
from pathlib import Path
import io
import re
import sys
import zipfile

from PIL import Image, ImageDraw, ImageFont

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[2]
OUT = HERE.parent / 'img'
NEW = HERE.parent / 'screenshot-baru'
OUT.mkdir(exist_ok=True)

W, H = 420, 803          # ukuran screenshot di laporan/slide sebelumnya
SRC_TOP, SRC_H = 83, 2065  # potongan dari tangkapan 1080 x 2280


def save_jpg(im, name, q=85):
    im.convert('RGB').save(OUT / name, 'JPEG', quality=q, optimize=True)


def diagrams():
    docx = ROOT / 'output/minggu-03/laporan/LaporanAkhir_PaduKampus.docx'
    z = zipfile.ZipFile(docx)
    doc = z.read('word/document.xml').decode()
    rels = z.read('word/_rels/document.xml.rels').decode()
    rmap = {}
    for m in re.finditer(r'<Relationship [^>]*>', rels):
        tag = m.group(0)
        rid = re.search(r'Id="([^"]+)"', tag).group(1)
        rmap[rid] = re.search(r'Target="([^"]+)"', tag).group(1)
    order = [rmap[r] for r in re.findall(r'r:embed="([^"]+)"', doc)]
    for name, target in zip(['use_case.jpg', 'erd.jpg', 'nav_flow.jpg', 'diagram-sinkron.png'], order[:4]):
        (OUT / name).write_bytes(z.read('word/' + target))
        print('diagram', name, Image.open(OUT / name).size)


def wireframe():
    im = Image.open(ROOT / 'output/minggu-01/wireframe/wireframe_semua.png')
    w = 1400
    im = im.resize((w, round(im.height * w / im.width)), Image.LANCZOS)
    save_jpg(im, 'wireframe.jpg', 88)
    print('wireframe', im.size)


def phone_crop(src):
    """Potong tangkapan layar ke rasio 420:803 tanpa status bar dan bilah navigasi."""
    im = Image.open(src).convert('RGB')
    if im.size == (1080, 2280):
        im = im.crop((0, SRC_TOP, 1080, SRC_TOP + SRC_H))
    else:
        # Rasio lain (HP anggota): buang status bar dan bilah navigasi secara proporsional,
        # lalu potong tengah ke rasio 420:803.
        s = im.width / 1080
        im = im.crop((0, round(SRC_TOP * s), im.width, im.height - round(132 * s)))
        want_h = round(im.width * H / W)
        if im.height > want_h:
            top = (im.height - want_h) // 2
            im = im.crop((0, top, im.width, top + want_h))
        else:
            want_w = round(im.height * W / H)
            left = (im.width - want_w) // 2
            im = im.crop((left, 0, left + want_w, im.height))
    return im.resize((W, H), Image.LANCZOS)


# Bila ada beberapa versi, file yang dipakai (tugas-1 = filter kosong, tugas-2 = Form Tugas,
# tugas-3 = daftar tugas berisi satu tugas).
PILIHAN = {'tugas': 'tugas-3.jpg'}


def fit_phone(src):
    """Screenshot HP anggota sudah dipotong dari bilah aplikasi sampai menu bawah aplikasi, seperti
    hasil phone_crop, tetapi layarnya lebih tinggi. Gambar diskalakan ke tinggi 803 px lalu diberi
    tepi putih kiri-kanan hingga 420 x 803 px, tanpa memotong atau menyambung isi layar."""
    im = Image.open(src).convert('RGB')
    w = round(im.width * H / im.height)
    if w > W:  # lebih lebar dari 420:803: potong tengah secara horizontal
        im = im.resize((w, H), Image.LANCZOS)
        left = (w - W) // 2
        return im.crop((left, 0, left + W, H))
    im = im.resize((w, H), Image.LANCZOS)
    out = Image.new('RGB', (W, H), (255, 255, 255))
    out.paste(im, ((W - w) // 2, 0))
    return out


def placeholder(label, fname):
    im = Image.new('RGB', (W, H), (236, 236, 236))
    d = ImageDraw.Draw(im)
    d.rectangle((6, 6, W - 7, H - 7), outline=(179, 38, 30), width=6)
    try:
        big = ImageFont.truetype('arialbd.ttf', 44)
        small = ImageFont.truetype('arial.ttf', 26)
    except OSError:
        big = small = ImageFont.load_default()
    lines = [('PLACEHOLDER', big, (179, 38, 30)), ('', small, 0), (f'Screenshot {label}', small, (40, 40, 40)),
             ('APK 1.0.0 belum ada', small, (40, 40, 40)), ('', small, 0),
             ('Simpan sebagai', small, (90, 90, 90)), (f'screenshot-baru/{fname}.png', small, (90, 90, 90))]
    y = 260
    for text, font, color in lines:
        if text:
            w = d.textlength(text, font=font)
            d.text(((W - w) / 2, y), text, font=font, fill=color)
        y += 50
    return im


def screenshots():
    final = ROOT / 'output/final/screenshot'
    for src, name in [('01-login.png', 'v1-login.jpg'), ('02-beranda.png', 'v1-beranda.jpg'),
                      ('03-kelola-mata-kuliah.png', 'v1-kelola-mk.jpg'),
                      ('04-konfirmasi-hapus.png', 'v1-konfirmasi-hapus.jpg'),
                      ('05-pengingat-kelas.png', 'v1-pengingat-kelas.jpg')]:
        save_jpg(phone_crop(final / src), name)
        print('screenshot 1.0.0', name)
    missing = []
    for key, label in [('jadwal', 'Jadwal'), ('tugas', 'Tugas'), ('peta', 'Peta'), ('profil', 'Profil')]:
        found = [p for ext in ('png', 'jpg', 'jpeg', 'PNG', 'JPG') for p in NEW.glob(f'{key}.{ext}')]
        if not found and (NEW / PILIHAN.get(key, '-')).exists():
            found = [NEW / PILIHAN[key]]
        if found:
            save_jpg(fit_phone(found[0]), f'v1-{key}.jpg')
            print('screenshot baru', found[0].name, '->', f'v1-{key}.jpg')
        else:
            save_jpg(placeholder(label, key), f'v1-{key}.jpg', 92)
            missing.append(key)
            print('PLACEHOLDER', f'v1-{key}.jpg')
    (OUT / 'placeholders.txt').write_text('\n'.join(missing))
    return missing


if __name__ == '__main__':
    diagrams()
    wireframe()
    missing = screenshots()
    print('placeholder tersisa:', missing or 'tidak ada')
    sys.exit(0)
