# Sistem Inventaris F&B — Java Swing

Aplikasi desktop inventaris untuk mencatat barang masuk dan keluar, mengelola master barang/supplier, menjalankan stock opname, mengelola resep, mencatat order, dan melihat laporan. UI dibuat dengan Java Swing; data disimpan di MariaDB. Spring Boot dan JPA menjalankan layanan bisnis dan API lokal.

## Menyiapkan database

1. Jalankan MySQL/MariaDB, misalnya dari XAMPP. Aplikasi menggunakan database `inventory_db`.
2. Buat databasenya bila belum tersedia:

   ```sh
   mysql -u root -p -e "CREATE DATABASE inventory_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci"
   ```

   Untuk instalasi baru yang kosong, jalankan [baseline skema MariaDB/MySQL](src/main/resources/db/schema-mysql.sql) satu kali setelah membuat database. Aplikasi kemudian mengisi lookup kategori dan satuan yang belum ada.
3. Pengaturan bawaan memakai `localhost:3306`, user `root`, dan password kosong. Jika berbeda, atur `DB_URL`, `DB_USERNAME`, dan `DB_PASSWORD` di `.env` atau environment. Contoh konfigurasi tersedia di [.env.example](.env.example).

Hibernate hanya memvalidasi skema (`ddl-auto=validate`) dan tidak membuat atau mengubah tabel saat startup. Flyway tetap nonaktif karena migration historis bukan jalur upgrade aman untuk semua database. Untuk database lama, cadangkan dan tinjau skema/data dahulu; jangan jalankan baseline pada database berisi data atau migration historis secara otomatis. Lihat [panduan skema database](docs/DATABASE_SCHEMA.md) untuk prosedur database baru dan database lama.

## Menjalankan aplikasi

Jalankan dari NetBeans dengan membuka project sebagai Maven project, lalu jalankan `com.inventori.fnb.Application`. Pastikan JDK 21 dan MariaDB sudah aktif. Aplikasi langsung membuka jendela login Swing setelah koneksi dan validasi skema database berhasil; tampilan tidak dibuka melalui browser.

Alternatifnya, jalankan dari PowerShell:

```powershell
.\run-local.ps1
```

Atau jalankan `mvn spring-boot:run`. Jika belum ada akun demo yang dikonfigurasi, aplikasi membuat `demo` dengan password `Demo12345!` dan role Super Admin, lalu membuka login. Atur `DEMO_USERNAME` dan `DEMO_PASSWORD` sebelum startup untuk mengganti kredensial demo. Akun dan role tersimpan pada tabel `users`, `roles`, dan `user_roles`.

Untuk membuat JAR:

```sh
mvn -DskipTests package
java -jar target/Prototype.FNB.jar
```

Java 21 atau lebih baru diperlukan. Atur `APP_DESKTOP_ENABLED=false` untuk menjalankan proses tanpa membuka jendela Swing, misalnya pada server tanpa desktop.

Role akun baru yang tersedia untuk Superadmin adalah Superadmin, Manager, Purchasing, Cashier, dan Supplier. Akun Supplier harus ditautkan ke satu supplier aktif; setelah login, Supplier hanya melihat riwayat penerimaan miliknya. Status baca notifikasi disimpan per akun. Untuk database yang sudah digunakan, terapkan migration aditif V13, V14, dan V15 sesuai [panduan skema](docs/DATABASE_SCHEMA.md) sebelum menjalankan build terbaru.

Alert stok kritis diperiksa setiap 30 detik dan dikirim melalui Resend kepada akun aktif ber-role Superadmin, Manager, Kepala Gudang, atau Purchasing yang memiliki email. Atur `RESEND_API_KEY` dan `RESEND_FROM` di `.env`; Superadmin dapat mengatur email akun, mengirim email uji, dan meminta ringkasan stok kritis dari menu Pengguna & role. Akun dapat meminta kode reset password dari layar login; kode sekali pakai berlaku 20 menit. Database lama perlu migration V15 untuk email pengguna dan penyimpanan token reset.

## Alur inventaris

- **Barang masuk** memilih barang dan supplier, lalu mengisi kuantitas, harga beli, tanggal kedaluwarsa, catatan, serta lokasi dokumen opsional. Harga beli otomatis mengikuti harga SKU supplier bila tersedia, lalu harga default barang. Penerimaan memperbarui stok dan mutasi `IN`; data penerimaan internal tetap menyimpan tanggal kedaluwarsa untuk pengelolaan stok.
- **Barang keluar** memilih barang dari daftar aktif dan kuantitas dalam satuan master barang. Sistem mengalokasikan stok internal dengan FEFO dan menulis mutasi `OUT_MANUAL`.
- **Stock opname** mencatat jumlah fisik dan alasan. Persetujuan mengubah stok lewat adjustment dan mencatat hasil di `stock_opnames`.
- **Supplier dan harga** menyimpan harga pembelian per pasangan supplier/SKU di `supplier_item_prices`; harga tersebut tidak menimpa harga default barang.
- **Resep/order** menyimpan bahan resep di `package_components`. Pemrosesan order memakai stok bahan secara atomik dan membuat struk dari ID transaksi database.
- **Laporan** menyediakan barang masuk, pemakaian, barang mendekati kedaluwarsa, serta ekspor CSV/PDF.

Form master dan transaksi tidak meminta batch atau konversi satuan. Sistem masih menyimpan lapisan penerimaan internal untuk menghitung stok dengan FEFO dan melacak kedaluwarsa. Stok saat ini dihitung per barang tanpa pemisahan gudang/lokasi; kuantitas menggunakan satuan yang tersimpan pada master barang.

## Docker

`docker compose up --build` menjalankan proses tanpa antarmuka grafis dan menghubungkannya ke MariaDB host melalui `host.docker.internal`. API lokal dilindungi HTTP Basic dan hak akses mengikuti role akun database. Untuk memakai antarmuka Swing, jalankan aplikasi secara lokal dari NetBeans atau `run-local.ps1`.
