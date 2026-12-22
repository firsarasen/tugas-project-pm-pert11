# tugas_pert_11

Raden Mochammad R.F / 241080200066 / 5B1

Aplikasi Android sederhana untuk pengelolaan produk, pelanggan, dan pesanan/pre-order berbasis **Kotlin**, **Jetpack Compose**, dan **SQLite (`SQLiteOpenHelper`)** dengan **4 tabel berelasi**.

## Fitur Utama

* **Manajemen Produk (`ProductScreen`)** — Menampilkan daftar produk, menambah produk baru (ready stock maupun pre-order), dan menghapus produk dengan proteksi relasi (`RESTRICT` jika masih tercatat di pesanan).
* **Manajemen Pelanggan (`CostumerScreen`)** — Menampilkan, menambah, dan menghapus data pelanggan (nama, nomor HP, alamat).
* **Manajemen Pesanan & Pre-Order (`OrderScreen`)** — Membuat pesanan baru yang menghubungkan pelanggan dan produk dalam satu transaksi SQLite, menghitung total otomatis, mengurangi stok produk *ready stock*, menandai pesanan selesai, dan menghapus pesanan.
* **Navigasi Terpusat (`MainActivity`)** — `MainActivity.kt` difokuskan untuk inisialisasi database dan navigasi Bottom Navigation Bar antar halaman (`Produk`, `Pelanggan`, `Pesanan`).

## Skema Database SQLite

Nama database: **`tugas_pert_11.db`** (dengan `setForeignKeyConstraintsEnabled(true)`).

| Tabel | Kolom Utama | Keterangan |
| --- | --- | --- |
| `customers` | `id` (PK), `name`, `phone`, `address` | Data pelanggan |
| `products` | `id` (PK), `name`, `category`, `price`, `stock`, `is_preorder` | Katalog produk dan status stok / pre-order |
| `orders` | `id` (PK), `customer_id` (FK → `customers.id`), `order_date`, `status`, `total_amount` | Data transaksi / pre-order (`ON DELETE CASCADE`) |
| `order_items` | `id` (PK), `order_id` (FK → `orders.id`), `product_id` (FK → `products.id`), `quantity`, `subtotal` | Detail item per pesanan (`CASCADE` pada order, `RESTRICT` pada produk) |

## Struktur Project

```text
app/src/main/java/com/example/catatankuliah/tugas_pert_11/
├── MainActivity.kt              # Inisialisasi DB & navigasi utama
├── data/
│   └── DatabaseHelper.kt        # SQLiteOpenHelper (4 tabel & query CRUD/JOIN)
├── model/
│   └── model.kt                 # Data class (Customer, Product, OrderSummary)
├── ui/
│   ├── navigation/
│   │   └── Screen.kt            # Definisi route, judul, & ikon Bottom Navigation
│   └── screens/
│       ├── ProductScreen.kt     # Halaman & dialog tambah produk
│       ├── CostumerScreen.kt    # Halaman & dialog tambah pelanggan
│       └── OrderScreen.kt       # Halaman & dialog buat pesanan / PO
└── util/
    └── FormatUtils.kt           # Helper format mata uang Rupiah
```

## Teknologi yang Digunakan

* **Bahasa:** Kotlin
* **UI:** Jetpack Compose + Material 3
* **Database:** SQLite (`android.database.sqlite.SQLiteOpenHelper`)
* **IDE:** Android Studio

## Cara Menjalankan

1. Clone repositori:
   ```bash
   git clone [https://github.com/firsarasen/tugas-project-pm-pert11.git](https://github.com/firsarasen/tugas-project-pm-pert11.git)
   ```
2. Buka folder project di **Android Studio**.
3. Tunggu proses **Gradle Sync** selesai.
4. Jalankan aplikasi (**Run ▶**) pada Emulator atau perangkat Android fisik.

## Cara Memeriksa Database SQLite

1. Saat aplikasi berjalan, buka **View → Tool Windows → App Inspection → Database Inspector**.
2. Pilih proses **`com.example.catatankuliah.tugas_pert_11`**.
3. Buka **`tugas_pert_11.db`** untuk melihat ke-4 tabel (`customers`, `products`, `orders`, `order_items`).
4. Untuk menguji relasi antar tabel, buka **Open New Query Tab** dan jalankan:
   ```sql
   SELECT o.id AS order_id, c.name AS pelanggan, p.name AS produk, oi.quantity, o.total_amount, o.status
   FROM orders o
   JOIN customers c ON o.customer_id = c.id
   JOIN order_items oi ON o.id = oi.order_id
   JOIN products p ON oi.product_id = p.id;
   ```
