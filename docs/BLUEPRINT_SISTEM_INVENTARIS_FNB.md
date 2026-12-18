# Blueprint Sistem Inventaris F&B — Aplikasi Desktop

Versi 2.0 | 15 Desember 2026

## 1. Tujuan

Sistem ini adalah aplikasi desktop untuk membantu operasional inventaris F&B. Pengguna mencatat barang masuk dan keluar, memeriksa jumlah stok, mengelola supplier dan resep menu, mengajukan stock opname, memproses order menu, serta membuat laporan. Antarmuka utama menggunakan Java Swing dengan pola navigasi sidebar dan halaman kerja seperti rancangan UI sebelumnya.

Database aktif bernama `inventory_db` dan struktur tabel mengikuti berkas [inventory_db.sql](../inventory_db.sql). Aplikasi tidak membuat ulang skema melalui migrasi lama. Spring Boot dan Spring Data JPA menyediakan layanan transaksi dan koneksi MariaDB di balik UI Swing.

`inventory_db.sql` adalah skrip inisialisasi, bukan migrasi baris data dari database lama: skrip membuat ulang tabel dan hanya mengisi kategori serta satuan. Data operasional lama perlu dicadangkan dan dipetakan secara terpisah sebelum database target diinisialisasi.

## 2. Ruang lingkup aplikasi

- Master barang dengan SKU, kategori, satuan dasar, satuan konversi, faktor konversi, stok minimum, status perishable, gambar opsional, dan status aktif.
- Master supplier dengan kontak, telepon, email, lead time, dan status aktif.
- Penerimaan membuat batch dan mutasi stok masuk.
- Pengeluaran manual memilih barang, jumlah, alasan, dan catatan. Sistem mengalokasikan batch dengan FEFO.
- Stock opname menyimpan jumlah tercatat, jumlah fisik, selisih, alasan, pengaju, dan keputusan.
- Menu paket menyimpan komposisi barang; proses kasir memotong seluruh komponen dalam transaksi yang sama.
- Dashboard menampilkan ringkasan stok dan alert aktif.
- Laporan barang masuk, pemakaian barang, dan batch yang mendekati atau melewati tanggal kedaluwarsa. Laporan dapat diekspor ke CSV atau PDF.
- Pengelolaan akun dan role melalui Swing. Password disimpan sebagai BCrypt hash.
- REST API yang sudah tersedia dipertahankan untuk integrasi; UI operasional sehari-hari berjalan sebagai aplikasi desktop.

Sistem beroperasi pada satu saldo inventaris tanpa gudang/bin. Database tidak memiliki tabel transaksi penerimaan/pengeluaran terpisah; detail mutasi dicatat di `stock_movements` dan batch di `item_batches`.

## 3. Teknologi dan alur aplikasi

| Bagian | Implementasi |
|---|---|
| Bahasa/runtime | Java 21 atau lebih baru |
| Antarmuka | Java Swing |
| Layanan aplikasi | Spring Boot 3, Spring Data JPA |
| Database | MariaDB, database `inventory_db` |
| Skema sumber | `inventory_db.sql`; Hibernate hanya memvalidasi skema |
| Login desktop | Pemeriksaan username/password BCrypt terhadap `users` |
| API integrasi | REST API dengan HTTP Basic dan role dari `user_roles` |

Urutan startup: koneksi database → isi lookup kategori/satuan yang belum ada → pastikan role dasar tersedia → tampilkan setup administrator pertama jika tabel user kosong → tampilkan login Swing. Aplikasi tidak mereset password user yang sudah ada.

## 4. Peran pengguna

Role disimpan pada tabel `roles`, kemudian diberikan kepada akun melalui `user_roles`.

| Role | Akses UI utama |
|---|---|
| `ROLE_SUPER_ADMIN` | Semua modul, termasuk akun dan role |
| `ROLE_OPERATIONAL_MANAGER` | Master, transaksi stok, opname, menu, kasir, dan laporan |
| `ROLE_HEAD_WAREHOUSE` | Master barang, supplier, penerimaan/pengeluaran, opname, menu, dan laporan |
| `ROLE_PURCHASING` | Barang, supplier, penerimaan, dan laporan penerimaan |
| `ROLE_CASHIER` | Dashboard dan pemrosesan order kasir |
| `ROLE_USER` | Dashboard dasar |

UI menyembunyikan menu dan aksi yang tidak sesuai role. API tetap menerapkan otorisasi Spring Security pada endpoint.

## 5. Alur operasional dan kolom database

### 5.1 Barang masuk

1. Pengguna memilih barang aktif dari `items.sku`; supplier aktif dari `suppliers.id` dapat dipilih atau dibiarkan kosong sesuai kolom nullable `item_batches.supplier_id`.
2. Form memuat nomor batch, jumlah, satuan dasar atau satuan konversi milik barang, harga beli, tanggal kedaluwarsa, catatan, dan referensi dokumen opsional. Pilihan barang dan supplier dibaca dari data aktif di database.
3. Barang perishable wajib mempunyai tanggal kedaluwarsa.
4. Jumlah dikonversi ke `items.base_unit`; penerimaan membuat baris `item_batches` dan `stock_movements` bertipe `IN`, lalu memperbarui `items.current_stock`.

| Input Swing | Kolom penyimpanan |
|---|---|
| Barang | `items.sku` / `item_batches.item_sku` |
| Supplier (opsional) | `item_batches.supplier_id` |
| Nomor batch | `item_batches.batch_number` |
| Jumlah dan satuan | `items.base_unit`, `items.conversion_unit`, `items.conversion_factor`; hasil konversi disimpan ke `item_batches.initial_qty`, `remaining_qty`, `stock_movements.quantity` |
| Harga beli | `item_batches.purchase_price` |
| Tanggal kedaluwarsa | `item_batches.expired_date` |
| Catatan/reference | `stock_movements.reference_note` |
| Referensi dokumen | `item_batches.Referensi_dokumen` |

### 5.2 Barang keluar

1. Pengguna memilih barang aktif; daftar satuan mengikuti `items.base_unit`, `items.conversion_unit`, dan `items.conversion_factor` pada barang tersebut.
2. Form meminta jumlah, alasan, dan referensi/pemakaian.
3. Sistem memeriksa saldo batch, mengalokasikan kuantitas dengan tanggal kedaluwarsa paling dekat terlebih dahulu, memperbarui `item_batches.remaining_qty` serta `items.current_stock`, lalu membuat mutasi bertipe `OUT_MANUAL` dengan kuantitas negatif.
4. Jika stok kurang atau validasi gagal, transaksi dibatalkan tanpa pengurangan sebagian.

### 5.3 Satuan input

Satuan dasar dipilih dari tabel `units`. Satuan transaksi ditampilkan dari data barang aktif: satuan dasar memakai faktor 1, sedangkan satuan konversi memakai `items.conversion_factor` sebagai jumlah satuan dasar per satu satuan konversi. Contoh: jika satuan dasar `KG`, satuan konversi `karung`, dan faktor `25`, maka `2 karung` disimpan sebagai `50 KG`.

Aturan yang sama berlaku untuk jumlah barang masuk, barang keluar, dan jumlah fisik stock opname. Kuantitas yang dikirim ke layanan selalu dikonversi ke `items.base_unit` dan disimpan maksimal tiga angka desimal. Nama satuan konversi bebas sesuai kolom `items.conversion_unit`; satuan ini tidak mempunyai foreign key ke tabel `units`.

### 5.4 Stock opname

Pengajuan menyimpan stok sistem dan jumlah fisik pada saat pencatatan di `stock_opnames`. Status dimulai sebagai `pending`; role yang berwenang dapat menyetujui atau menolak. Persetujuan menulis mutasi `ADJUSTMENT` dan mengubah saldo. Pengajuan memiliki alasan `DAMAGED`, `EXPIRED`, `LOST`, atau `INPUT_ERROR`.

### 5.5 Menu paket dan kasir

Nama menu disimpan di `menu_packages`; komposisi barang per porsi di `package_components`. Saat order diproses, kebutuhan barang dijumlahkan dan seluruh batch dikurangi dalam satu transaksi. Jika stok komponen tidak cukup, seluruh order gagal.

## 6. Peta tabel skema `inventory_db.sql`

| Tabel/view | Fungsi di aplikasi |
|---|---|
| `categories` | Pilihan kategori barang; kodenya menjadi nilai `items.category` |
| `units` | Pilihan satuan dasar barang |
| `items` | Identitas barang, kategori, satuan dasar dan konversi, faktor konversi, saldo agregat, minimum, perishable, aktif |
| `suppliers` | Master supplier dan lead time |
| `item_batches` | Batch penerimaan, saldo batch, harga, kedaluwarsa, supplier, referensi dokumen |
| `stock_movements` | Riwayat IN, OUT manual/order, dan adjustment; quantity keluar bernilai negatif |
| `inventory_logs` | View atas `stock_movements` untuk membaca riwayat inventaris |
| `stock_opnames` | Pengajuan hitung fisik dan keputusan |
| `menu_packages` | Master menu/resep |
| `package_components` | Barang dan jumlah komponen resep |
| `alert_notifications` | Alert stok minimum dan kedaluwarsa |
| `users`, `roles`, `user_roles` | Akun aplikasi dan role |

Kunci barang adalah `items.sku`. Relasi batch, pergerakan, komponen resep, opname, dan alert menggunakan SKU melalui `item_sku`. Tabel `categories` dan `units` harus tersedia sebelum item ditambahkan karena menjadi referensi foreign key. Aplikasi menambahkan pilihan kategori/unit standar jika belum ditemukan.

## 7. Aturan validasi

- SKU unik dan maksimal 40 karakter; nama barang unik dan maksimal 80 karakter.
- Kategori dan satuan dasar harus berasal dari lookup database; satuan konversi disimpan per barang.
- `conversion_factor` harus positif; stok minimum dan kuantitas stok tidak boleh negatif.
- Jumlah masuk/keluar harus positif, dan maksimal memiliki tiga angka desimal setelah konversi.
- Batch perishable memerlukan tanggal kedaluwarsa.
- Harga beli tidak boleh negatif.
- Stok tidak boleh menjadi negatif; pengurangan batch mengikuti saldo batch yang tersedia.
- User baru harus memiliki username valid, password minimal delapan karakter, dan role yang ada.
- Transaksi stok dijalankan melalui layanan bertransaksi; catatan mutasi lama tidak dihapus untuk koreksi rutin.

## 8. Batasan sesuai struktur database saat ini

- Tidak ada pemisahan stok per gudang, outlet, lokasi/bin, atau perusahaan.
- Tidak ada header/detail dokumen penerimaan dan pengeluaran; `stock_movements` adalah catatan mutasi tunggal.
- Tidak ada idempotency key, status draft dokumen penerimaan/pengeluaran, reservation order, atau transfer antar gudang.
- Stock opname disetujui per pengajuan barang, bukan melalui sesi/cut-off multi-item.
- Tidak ada audit actor umum di seluruh transaksi, selain kolom pengaju/penyetuju stock opname.
- Laporan pemakaian merefleksikan mutasi keluar yang tercatat; laporan penjualan POS penuh memerlukan tabel order/penjualan yang belum ada.
- Harga batch tersimpan, tetapi valuasi stok dan HPP akuntansi belum dihitung.

Perluasan ke multi-gudang, purchase order, penerimaan bertahap, approval dokumen, audit umum, atau laporan penjualan memerlukan perubahan skema yang terpisah dari target desktop ini.

## 9. Menyiapkan dan menjalankan

1. Impor `inventory_db.sql` ke MariaDB/XAMPP.
2. Atur kredensial `DB_URL`, `DB_USERNAME`, dan `DB_PASSWORD` jika tidak memakai konfigurasi bawaan.
3. Jalankan `run-local.ps1` dari Windows atau `mvn spring-boot:run`.
4. Buat administrator pertama pada dialog setup jika tabel `users` masih kosong.

Database default adalah `jdbc:mariadb://localhost:3306/inventory_db?serverTimezone=UTC`. Impor `inventory_db.sql` secara manual dan biarkan Hibernate memvalidasi skema (`ddl-auto=validate`).
