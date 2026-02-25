# 📄 Document Conversion Guide

## Convert POC.md to Word Document (.docx)

### Method 1: Using the Script (Recommended)

1. **Install Pandoc** (one-time setup):
   - Download: https://github.com/jgm/pandoc/releases/latest
   - Run the installer (pandoc-3.x-windows-x86_64.msi)
   - Restart your terminal

2. **Run the conversion script**:
   ```bash
   convert-to-docx.bat
   ```

3. **Open POC.docx** in Microsoft Word

---

### Method 2: Online Converter (No Installation)

1. Go to: https://www.markdowntoword.com/
2. Upload `POC.md`
3. Download `POC.docx`

---

### Method 3: Using VS Code Extension

1. Install "Markdown to Word" extension
2. Open `POC.md`
3. Right-click → "Convert to Word"

---

### Method 4: Manual Pandoc Command

```bash
pandoc POC.md -o POC.docx --toc
```

---

## Convert to PDF

Run:
```bash
convert-to-pdf.bat
```

Or use online: https://www.markdowntopdf.com/

---

## Troubleshooting

**Error: "pandoc is not recognized"**
- Solution: Install Pandoc from https://pandoc.org/installing.html
- Restart terminal after installation

**Error: "Failed to create DOCX"**
- Solution: Make sure Pandoc is properly installed
- Try running: `pandoc --version`

---

## Output Files

After conversion, you'll have:
- `POC.docx` - Word document format
- `POC.pdf` - PDF format (if using PDF script)

Both files will open automatically after successful conversion.
