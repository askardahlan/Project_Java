# Sistem Inventaris F&B — Java Swing

Aplikasi desktop inventaris untuk mencatat barang masuk dan keluar, mengelola master barang/supplier, menjalankan stock opname, mengelola resep menu paket, mencatat order kasir, dan melihat laporan. UI dibuat dengan Java Swing; data disimpan di MariaDB memakai skema [inventory_db.sql](inventory_db.sql). Spring Boot dan JPA menjalankan layanan bisnis sebagai aplikasi desktop non-web.

## Menyiapkan database

1. Jalankan MySQL/MariaDB, misalnya dari XAMPP.
2. Impor `inventory_db.sql` melalui phpMyAdmin atau jalankan:

   ```sh
   mysql -u root -p < inventory_db.sql
   ```

   Berkas SQL membuat database `inventory_db` beserta tabel, kategori, dan satuan dasar. Ini skrip inisialisasi yang menghapus lalu membuat ulang tabelnya; cadangkan database lama sebelum mengimpor. Skrip ini tidak menyalin transaksi/master lama dan tidak mengisi barang atau supplier. Tambahkan master barang dan supplier lewat aplikasi setelah database siap.
3. Pengaturan bawaan memakai `localhost:3306`, user `root`, dan password kosong. Jika berbeda, atur `DB_URL`, `DB_USERNAME`, dan `DB_PASSWORD` di `.env` atau environment.

Hibernate memvalidasi skema saat aplikasi dimulai. Flyway tidak dijalankan karena `inventory_db.sql` menjadi sumber skema aktif dan folder migrasi lama ditujukan untuk database sebelumnya.

## Menjalankan aplikasi

Jalankan dari NetBeans dengan membuka project sebagai Maven project, lalu jalankan `com.inventori.fnb.Application`. Pastikan JDK 21 dan MariaDB sudah aktif. Aplikasi langsung membuka jendela login Swing setelah koneksi dan validasi skema database berhasil; tampilan tidak dibuka melalui browser.

Alternatifnya, jalankan dari PowerShell:

```powershell
.\run-local.ps1
```

Atau jalankan `mvn spring-boot:run`. Aplikasi membuka jendela login Swing setelah berhasil tersambung ke database. Jika database belum memiliki user, aplikasi meminta pembuatan akun administrator pertama. Akun dan role tersimpan pada tabel `users`, `roles`, dan `user_roles`.

Untuk membuat JAR:

```sh
mvn -DskipTests package
java -jar target/Prototype.FNB.jar
```

Java 21 atau lebih baru diperlukan. Atur `APP_DESKTOP_ENABLED=false` untuk menjalankan proses tanpa membuka jendela Swing, misalnya pada server tanpa desktop.

## Alur inventaris

- **Barang masuk** memilih barang, dengan supplier opsional, lalu mengisi batch, kuantitas, satuan dasar atau satuan konversi barang, harga beli, tanggal kedaluwarsa, catatan, serta lokasi dokumen opsional. Konversi mengikuti `conversion_factor` barang sebelum sistem membuat `item_batches` dan mutasi `IN`.
- **Barang keluar** memilih barang dari daftar aktif. Pilihan satuan dan faktor konversinya mengikuti master barang; sistem mengurangi stok batch mengikuti FEFO dan menulis mutasi `OUT_MANUAL`.
- **Stock opname** mencatat jumlah fisik dan alasan. Persetujuan mengubah stok lewat adjustment dan mencatat hasil di `stock_opnames`.
- **Menu paket/kasir** menyimpan bahan resep di `package_components`. Pemrosesan order memakai stok bahan secara atomik.
- **Laporan** menyediakan barang masuk, pemakaian, batch kedaluwarsa, serta ekspor CSV/PDF.

Stock opname memakai aturan konversi satuan barang yang sama. Stok saat ini dihitung per barang dan batch, tanpa pemisahan gudang/lokasi. Form transaksi menampilkan satuan yang tersimpan pada master barang.

## Docker

`docker compose up --build` menjalankan proses tanpa antarmuka grafis dan menghubungkannya ke MariaDB host melalui `host.docker.internal`. Proses ini tidak membuka website atau port HTTP. Untuk memakai antarmuka Swing, jalankan aplikasi secara lokal dari NetBeans atau `run-local.ps1`.
