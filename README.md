# Aplikasi POS (Point of Sale) - Java Swing + MVC + MySQL

Aplikasi kasir sederhana dengan login berbasis role (admin & kasir), manajemen produk,
transaksi penjualan, laporan, dan manajemen user. Dibangun dengan Java Swing,
arsitektur MVC, dan database MySQL.

## Struktur Proyek (MVC)

```
pos-app/
├── database/
│   └── pos_db.sql              # Script SQL: buat database, tabel, dan data awal
├── pom.xml                     # Konfigurasi Maven
└── src/main/java/com/pos/
    ├── Main.java                # Entry point aplikasi
    ├── model/                   # Model: User, Product, Category, Transaction, TransactionDetail
    ├── database/                # DatabaseConnection (koneksi JDBC)
    ├── dao/                     # Data Access Object (query SQL): UserDAO, ProductDAO, dst.
    ├── controller/               # Controller: validasi & jembatan antara View dan DAO
    ├── view/                     # View (Swing UI): LoginView, MainView, TransactionView, dst.
    └── util/                     # PasswordUtil (hash SHA-256), SessionManager (sesi login)
```

## Fitur

1. **Login berbasis role** — admin dan kasir memiliki menu yang berbeda.
2. **Manajemen Produk** (admin) — tambah, edit, hapus, cari produk berikut kategori dan stok.
3. **Transaksi Penjualan** (kasir & admin) — input produk via kode, keranjang belanja,
   hitung kembalian, simpan transaksi secara atomik (stok otomatis berkurang).
4. **Laporan Penjualan** — filter berdasarkan rentang tanggal, total penjualan, dan produk terlaris.
5. **Manajemen User** (admin) — tambah, edit, hapus akun pengguna (admin/kasir).

## Persyaratan

- JDK 11 atau lebih baru
- Maven 3.6+
- MySQL Server 5.7+ / 8.x

## Langkah Instalasi & Menjalankan

### 1. Siapkan Database

Buat database dan tabel menggunakan script yang disediakan:

```bash
mysql -u root -p < database/pos_db.sql
```

Script ini akan membuat database `pos_db`, semua tabel yang diperlukan, dan data awal:

- **User default:**
  - Admin → username: `admin`, password: `admin123`
  - Kasir → username: `kasir1`, password: `kasir123`
- **Kategori contoh:** Makanan, Minuman, Lainnya
- **Produk contoh:** Nasi Goreng, Mie Ayam, Es Teh Manis, Kopi Hitam, Tisu

### 2. Konfigurasi Koneksi Database

Edit file `src/main/java/com/pos/database/DatabaseConnection.java` jika konfigurasi
MySQL Anda berbeda dari default (host `localhost`, port `3306`, user `root`, password kosong):

```java
private static final String URL = "jdbc:mysql://localhost:3306/pos_db?useSSL=false&serverTimezone=Asia/Jakarta";
private static final String USER = "root";
private static final String PASSWORD = ""; // sesuaikan dengan password MySQL Anda
```

### 3. Build Proyek dengan Maven

```bash
cd pos-app
mvn clean package
```

Perintah ini akan mengunduh dependency (MySQL Connector/J) dan menghasilkan file
runnable jar di `target/pos-app.jar` (sudah termasuk semua dependency, berkat maven-shade-plugin).

> **Catatan:** Proses ini memerlukan koneksi internet untuk mengunduh dependency dari Maven Central
> saat pertama kali dijalankan.

### 4. Jalankan Aplikasi

```bash
java -jar target/pos-app.jar
```

### 5. Login

Gunakan salah satu akun default:

| Role  | Username | Password  |
|-------|----------|-----------|
| Admin | admin    | admin123  |
| Kasir | kasir1   | kasir123  |

## Catatan Teknis

- Password disimpan dalam bentuk hash **SHA-256** (tidak plain text) di database.
- Proses simpan transaksi menggunakan **JDBC transaction** (commit/rollback) sehingga
  data header transaksi, detail item, dan pengurangan stok produk selalu konsisten —
  jika stok tidak cukup, seluruh transaksi dibatalkan (rollback).
- Kode telah diverifikasi dapat dikompilasi penuh menggunakan `javac` (JDK 21) tanpa error.

## Mengembangkan Lebih Lanjut

Beberapa ide pengembangan lanjutan yang bisa ditambahkan:

- Cetak struk transaksi (export ke PDF / print langsung).
- Export laporan penjualan ke Excel/CSV.
- Notifikasi stok produk menipis.
- Dashboard grafik penjualan harian/bulanan.
- Multi-cabang (multi-store) dengan data terpisah per cabang.
