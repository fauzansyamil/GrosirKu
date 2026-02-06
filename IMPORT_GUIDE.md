# Panduan Import Produk

## Format File yang Didukung

### 1. CSV (Recommended)
- Format: `.csv`
- Paling mudah dan kompatibel
- Bisa dibuat dengan Excel atau Google Sheets

### 2. Excel (.xls)
- Format: `.xls` (Excel 97-2003)
- **PENTING**: File `.xlsx` (Excel modern) TIDAK didukung
- Untuk convert: Buka file di Excel → "Save As" → Pilih "Excel 97-2003 Workbook (.xls)"

## Format Kolom

File harus memiliki 3 kolom dengan header berikut:

```
Nama Produk | Kategori | Harga
```

### Aturan Validasi:

1. **Nama Produk**: Tidak boleh kosong
2. **Kategori**: Harus salah satu dari:
   - Sembako
   - Minuman
   - Makanan
   - Lainnya
3. **Harga**: Angka positif (lebih dari 0)

## Contoh File CSV

```csv
Nama Produk,Kategori,Harga
Indomie Goreng,Makanan,3000
Aqua 600ml,Minuman,3500
Minyak Goreng 2L,Sembako,32000
Sabun Mandi,Lainnya,5000
```

## Cara Menggunakan

1. **Persiapkan file**
   - Buat file Excel atau CSV
   - Pastikan format kolom sesuai
   - Save sebagai `.xls` atau `.csv`

2. **Import di aplikasi**
   - Buka menu "Produk"
   - Klik tombol "Import"
   - Pilih file yang sudah disiapkan
   - Review konfirmasi import
   - Klik "Lanjutkan"

3. **Hasil Import**
   - Produk valid akan diimport
   - Baris dengan error akan dilewati
   - Muncul notifikasi: "X produk berhasil diimport, Y gagal"
   - Bisa klik "Lihat Error" untuk detail kesalahan

## Tips

- **Gunakan template**: Lihat file `template_import_produk.csv` sebagai contoh
- **Validasi data**: Pastikan kategori sesuai dengan pilihan yang tersedia
- **Backup**: Selalu backup data sebelum import dalam jumlah besar
- **Test dulu**: Coba import dengan 2-3 produk dulu untuk memastikan format benar

## Troubleshooting

### File .xlsx tidak bisa diimport
**Solusi**: Save As ke format .xls (Excel 97-2003) atau CSV

### Error: "Kategori tidak valid"
**Solusi**: Pastikan kategori persis seperti: Sembako, Minuman, Makanan, atau Lainnya (case-sensitive)

### Error: "Harga harus lebih dari 0"
**Solusi**: Pastikan kolom harga berisi angka positif, tanpa simbol Rp atau titik pemisah ribuan

### Beberapa produk tidak masuk
**Solusi**: Klik "Lihat Error" di dialog konfirmasi untuk melihat baris mana yang gagal dan alasannya
