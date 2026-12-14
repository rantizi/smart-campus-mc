"""Ekspor .docx atau .pptx ke PDF dengan Microsoft Word/PowerPoint (sumber dibuka read-only).

    python export_pdf.py input.docx output.pdf
    python export_pdf.py input.pptx output.pdf
"""
from pathlib import Path
import sys

import win32com.client

src, dst = (str(Path(a).resolve()) for a in sys.argv[1:3])
if src.lower().endswith('.docx'):
    app = win32com.client.DispatchEx('Word.Application')
    app.Visible = False
    app.DisplayAlerts = 0
    try:
        doc = app.Documents.Open(src, ReadOnly=True, AddToRecentFiles=False)
        doc.Repaginate()
        doc.ExportAsFixedFormat(dst, 17)  # wdExportFormatPDF
        doc.Close(False)
    finally:
        app.Quit()
else:
    app = win32com.client.DispatchEx('PowerPoint.Application')
    try:
        pres = app.Presentations.Open(src, ReadOnly=True, Untitled=False, WithWindow=False)
        pres.SaveAs(dst, 32)  # ppSaveAsPDF
        pres.Close()
    finally:
        app.Quit()
print('PDF', dst)
