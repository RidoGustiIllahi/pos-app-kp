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
