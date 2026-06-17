# 🛒 GrosirKu - Aplikasi POS Toko Grosir

<div align="center">

[![Platform](https://img.shields.io/badge/Platform-Android-green.svg)](https://www.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-1.9.0-blue.svg)](https://kotlinlang.org/)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-21-orange.svg)](https://developer.android.com/about/versions/lollipop)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

Aplikasi Point of Sale (POS) modern untuk toko grosir dengan fitur lengkap manajemen transaksi, produk, stok, dan pelanggan.

[Fitur](#-fitur) • [Instalasi](#-instalasi) • [Teknologi](#-teknologi-yang-digunakan) • [Penggunaan](#-cara-penggunaan)

</div>

---

## 📱 Tentang Aplikasi

**GrosirKu** adalah aplikasi kasir digital yang dirancang khusus untuk memudahkan pengelolaan toko grosir. Dengan antarmuka yang intuitif dan fitur yang lengkap, aplikasi ini membantu pemilik toko mengelola transaksi, inventori, dan pelanggan dengan lebih efisien.

### ✨ Fitur Utama

#### 💰 Manajemen Transaksi
- ✅ Input transaksi dengan auto-complete produk
- ✅ **Sistem diskon fleksibel:**
  - Diskon promo 10% (toggle)
  - Diskon tambahan persentase (0-100%)
  - Diskon tambahan potongan harga (fixed amount)
  - Kombinasi multiple diskon
- ✅ Multiple metode pembayaran:
  - Cash (Tunai) dengan perhitungan kembalian otomatis
  - Transfer Bank
  - QRIS
  - E-Wallet (GoPay/OVO/Dana)
- ✅ Cetak dan kirim struk (PDF)
- ✅ Pilih pelanggan untuk transaksi
- ✅ Mode kasir untuk transaksi cepat

#### 📦 Manajemen Produk
- ✅ CRUD (Create, Read, Update, Delete) produk
- ✅ Kategori produk (Sembako, Minuman, Makanan, Lainnya)
- ✅ Manajemen stok real-time
- ✅ Stock alert (peringatan stok minimum)
- ✅ Import produk dari CSV
- ✅ Export data produk
- ✅ Riwayat perubahan stok

#### 👥 Manajemen Pelanggan
- ✅ Database pelanggan dengan detail kontak
- ✅ Riwayat transaksi per pelanggan
- ✅ Total pembelian pelanggan
- ✅ Status aktif/non-aktif pelanggan

#### 📊 Laporan & Analitik
- ✅ Dashboard real-time
- ✅ Laporan penjualan harian/bulanan/custom
- ✅ Top 5 produk terlaris
- ✅ Penjualan per kategori
- ✅ Total diskon yang diberikan
- ✅ Analisis metode pembayaran
- ✅ Rata-rata nilai transaksi

#### 🔧 Fitur Lainnya
- ✅ Backup & restore database
- ✅ Export laporan ke CSV
- ✅ Pengaturan informasi toko
- ✅ Pengaturan metode pembayaran (Bank, QRIS, E-Wallet)
- ✅ Dark mode support
- ✅ Offline-first (bekerja tanpa internet)

---

## 🚀 Instalasi

### Prasyarat
- Android Studio Arctic Fox atau lebih baru
- JDK 11 atau lebih tinggi
- Android SDK minimum API 21 (Lollipop)
- Gradle 8.0+

### Langkah Instalasi

1. **Clone repository**
   ```bash
   git clone https://github.com/fauzansyamil/GrosirKu.git
   cd GrosirKu
   ```

2. **Buka di Android Studio**
   - File → Open → Pilih folder project
   - Tunggu Gradle sync selesai

3. **Build project**
   ```bash
   ./gradlew build
   ```

4. **Run aplikasi**
   - Hubungkan device Android atau gunakan emulator
   - Klik tombol Run (▶️) di Android Studio
   - Atau jalankan: `./gradlew installDebug`

---

## 🛠️ Teknologi yang Digunakan

### Core Technologies
- **Language:** Kotlin 1.9.0
- **Min SDK:** 21 (Android 5.0 Lollipop)
- **Target SDK:** 34 (Android 14)

### Libraries & Frameworks
- **Architecture:** MVVM Pattern
- **Database:** Room 2.6.1 (SQLite)
- **Async:** Kotlin Coroutines + Flow
- **UI Components:**
  - Material Design 3
  - ViewBinding
  - RecyclerView dengan DiffUtil
- **PDF Generation:** iText 5.5.13.3
- **File Handling:** Apache POI, OpenCSV
- **Navigation:** Fragment Navigation

### Database Schema (Version 7)

#### Tabel: `transactions`
```sql
- id (PK, Auto-increment)
- itemName, quantity, price, category
- subtotal, discount (legacy), total
- discountType, discountValue, discountAmount, finalTotal (NEW)
- paymentMethod, amountPaid, change, paymentStatus
- customerId, customerName
- isPromo, cashierMode, printReceipt
- date, time, timestamp
```

#### Tabel: `products`
```sql
- id, name, price, category
- stock, minStock, unit
- isActive, createdAt
```

#### Tabel: `customers`
```sql
- id, name, phone, address, notes
- isActive, createdAt
```

---

## 📖 Cara Penggunaan

### 1️⃣ Membuat Transaksi Baru

1. Buka tab **Transaksi**
2. Pilih atau ketik nama produk (auto-complete)
3. Masukkan jumlah barang
4. Pilih kategori (jika perlu)
5. **Atur diskon (opsional):**
   - Centang "Barang Promo" untuk diskon 10%
   - Pilih jenis diskon tambahan:
     - **Diskon %**: Masukkan persentase (misal: 15 untuk 15%)
     - **Potongan Harga**: Masukkan nominal rupiah (misal: 5000)
   - Lihat preview hemat di bawah input
6. Pilih metode pembayaran
7. Masukkan jumlah dibayar (untuk Cash)
8. Klik **Proses**
9. Pilih **Kirim Struk** untuk share via WhatsApp/Email

### 2️⃣ Mengelola Produk

1. Buka tab **Master Data** → **Produk**
2. Klik tombol **+** untuk tambah produk baru
3. Isi informasi: nama, harga, kategori, stok, dll
4. Klik **Simpan**
5. Edit/hapus produk dengan klik item di list

### 3️⃣ Import Produk dari CSV

1. Siapkan file CSV dengan format:
   ```csv
   name,price,category,stock,minStock,unit
   Beras Premium,75000,Sembako,100,20,Kg
   ```
2. Gunakan template di `template_import_produk.csv`
3. Buka **Settings** → **Import Produk**
4. Pilih file CSV Anda
5. Klik **Import**

### 4️⃣ Melihat Laporan

1. Buka tab **Riwayat** → **Analitik**
2. Pilih periode: Hari Ini / 7 Hari / 30 Hari / Custom
3. Lihat:
   - Total penjualan
   - Total transaksi
   - Rata-rata transaksi
   - Total diskon diberikan
   - Top 5 produk
   - Penjualan per kategori
4. Export ke CSV jika perlu

---

## 🗄️ Database Migration

Aplikasi menggunakan Room Database dengan migration support:

- **Version 6 → 7**: Menambahkan fitur enhanced discount tracking
  - Field baru: `discountType`, `discountValue`, `discountAmount`, `finalTotal`
  - Migrasi otomatis data existing (promo 10% → percentage discount)

Jika terjadi error database, aplikasi akan otomatis reset database (development mode).

---

## 📁 Struktur Project

```
GrosirKu/
├── app/src/main/
│   ├── java/com/example/grosirku/
│   │   ├── Database/
│   │   │   ├── AppDatabase.kt          # Room Database
│   │   │   ├── Transaction.kt          # Entity Transaksi
│   │   │   ├── Product.kt              # Entity Produk
│   │   │   ├── Customer.kt             # Entity Pelanggan
│   │   │   ├── *Dao.kt                 # Data Access Objects
│   │   │   ├── *Repository.kt          # Repository Pattern
│   │   │   ├── ReceiptGenerator.kt     # Generate PDF Struk
│   │   │   ├── ExportManager.kt        # Export CSV
│   │   │   └── ImportManager.kt        # Import CSV
│   │   ├── DashboardFragment.kt        # Transaksi UI
│   │   ├── ProductsFragment.kt         # Produk UI
│   │   ├── CustomersFragment.kt        # Pelanggan UI
│   │   ├── AnalyticsFragment.kt        # Laporan UI
│   │   └── ...
│   └── res/
│       ├── layout/                     # XML Layouts
│       ├── values/                     # Strings, Colors, Styles
│       └── drawable/                   # Images & Icons
├── build.gradle                        # Build Configuration
└── README.md                           # This file
```

---

## 🔐 Keamanan & Login

- ✅ File keystore (.jks, .keystore) tidak di-upload ke Git
- ✅ local.properties di-ignore
- ✅ Login terhubung ke database: password disimpan sebagai hash SHA-256 dengan salt per-user (lihat `PasswordHasher`), bukan plaintext
- ✅ Database tersimpan di local storage perangkat

### Akun default
Saat pertama dijalankan, aplikasi membuat akun admin default:

| Username | Password |
|----------|----------|
| `admin`  | `admin123` |

> Ganti password setelah login pertama untuk keamanan.

---

## 🤝 Kontribusi

Kontribusi selalu welcome! Jika Anda ingin berkontribusi:

1. Fork repository ini
2. Buat branch fitur baru (`git checkout -b fitur-baru`)
3. Commit perubahan (`git commit -m 'Tambah fitur baru'`)
4. Push ke branch (`git push origin fitur-baru`)
5. Buat Pull Request

---

## 📝 TODO / Roadmap

- [ ] Add screenshot aplikasi
- [x] Implementasi user authentication (login berbasis database Room + password hashing)
- [ ] Sync data ke cloud (Firebase/Backend)
- [ ] Push notification untuk low stock
- [ ] Laporan grafik interaktif
- [ ] Multi-bahasa support
- [ ] Print langsung ke thermal printer
- [ ] Barcode scanner untuk input produk
- [ ] Integrasi payment gateway

---

## 📄 License

Project ini menggunakan [MIT License](LICENSE).

```
MIT License

Copyright (c) 2024 GrosirKu

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software.
```

---

## 👨‍💻 Author

**Fauzan Syamil**

- GitHub: [@fauzansyamil](https://github.com/fauzansyamil)
- Repository: [GrosirKu](https://github.com/fauzansyamil/GrosirKu)

---

## 🙏 Acknowledgments

- Icons dari [Material Design Icons](https://material.io/icons)
- PDF Library: [iText](https://github.com/itext/itextpdf)
- CSV Parser: [OpenCSV](http://opencsv.sourceforge.net/)

---

## 📞 Support

Jika ada pertanyaan atau issue, silakan:
- Buat [Issue](https://github.com/fauzansyamil/GrosirKu/issues) di GitHub
- Email: *[email Anda jika ingin ditambahkan]*

---

<div align="center">

**⭐ Jika project ini bermanfaat, jangan lupa kasih star! ⭐**

Made with ❤️ for Indonesian Small Business Owners

</div>
