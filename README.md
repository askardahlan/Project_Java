# Sistem Inventaris F&B — Java Swing

Aplikasi desktop inventaris untuk mencatat barang masuk dan keluar, mengelola master barang/supplier, menjalankan stock opname, mengelola resep menu paket, mencatat order kasir, dan melihat laporan. UI dibuat dengan Java Swing; data disimpan di MariaDB memakai skema [inventory_db.sql](inventory_db.sql). Spring Boot dan JPA menjalankan layanan bisnis serta REST API opsional.

## Menyiapkan database

1. Jalankan MySQL/MariaDB, misalnya dari XAMPP.
2. Impor `inventory_db.sql` melalui phpMyAdmin atau jalankan:

   ```sh
   mysql -u root -p < inventory_db.sql
   ```

   Berkas SQL membuat database `inventory_db` beserta tabel, kategori, dan satuan dasar. Data barang dan supplier tidak dibuat otomatis; isi lewat aplikasi atau tambahkan data sendiri.
3. Pengaturan bawaan memakai `localhost:3306`, user `root`, dan password kosong. Jika berbeda, atur `DB_URL`, `DB_USERNAME`, dan `DB_PASSWORD` di `.env` atau environment.

Hibernate memvalidasi skema saat aplikasi dimulai. Flyway tidak dijalankan karena `inventory_db.sql` menjadi sumber skema aktif dan folder migrasi lama ditujukan untuk database sebelumnya.

## Menjalankan aplikasi

Jalankan dari PowerShell:

```powershell
.\run-local.ps1
```

Atau jalankan `mvn spring-boot:run`. Aplikasi membuka jendela login Swing setelah berhasil tersambung ke database. Jika database belum memiliki user, aplikasi meminta pembuatan akun administrator pertama. Akun dan role tersimpan pada tabel `users`, `roles`, dan `user_roles`.

Untuk membuat JAR:

```sh
mvn -DskipTests package
java -jar target/Prototype.FNB.jar
```

Java 21 atau lebih baru diperlukan. Atur `APP_DESKTOP_ENABLED=false` untuk menjalankan backend tanpa membuka jendela Swing, misalnya pada server tanpa desktop.

## Alur inventaris

- **Barang masuk** memilih barang dan supplier yang tersimpan, lalu mengisi batch, kuantitas, satuan, harga beli, tanggal kedaluwarsa, catatan, serta lokasi dokumen opsional. Sistem membuat `item_batches` dan mutasi `IN`.
- **Barang keluar** memilih barang dari daftar aktif, kuantitas dalam satuan yang kompatibel dengan satuan dasar, alasan dan referensi. Sistem mengurangi stok batch mengikuti FEFO dan menulis mutasi `OUT_MANUAL`.
- **Stock opname** mencatat jumlah fisik dan alasan. Persetujuan mengubah stok lewat adjustment dan mencatat hasil di `stock_opnames`.
- **Menu paket/kasir** menyimpan bahan resep di `package_components`. Pemrosesan order memakai stok bahan secara atomik.
- **Laporan** menyediakan barang masuk, pemakaian, batch kedaluwarsa, serta ekspor CSV/PDF.

Stok saat ini dihitung per barang dan batch, tanpa pemisahan gudang/lokasi. Gunakan jumlah dan satuan yang tercantum pada pilihan barang di form.

## REST API

API untuk integrasi yang sudah ada tetap tersedia pada `/api/v1` dan `/api` dengan HTTP Basic memakai akun aplikasi. Dokumentasi OpenAPI berada di `http://localhost:8080/swagger-ui.html`. UI operasional utama adalah aplikasi Swing.

## Docker

`docker compose up --build` menjalankan backend dalam mode tanpa layar dan menghubungkannya ke MariaDB host melalui `host.docker.internal`. Atur `DOCKER_DB_URL` jika alamat database berbeda. Untuk memakai antarmuka Swing, jalankan aplikasi secara lokal dengan `run-local.ps1`.
