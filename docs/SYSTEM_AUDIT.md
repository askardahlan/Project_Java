# Audit sistem inventaris F&B

Audit kode/config dan pemeriksaan database dilakukan pada 16 Desember 2026. Database aktif diperiksa read-only sebelum satu migrasi aditif diterapkan.

## Ringkasan per requirement

| Area | Status | Temuan |
|---|---|---|
| Teknologi dan aplikasi | Sudah sesuai | Java 21, Spring Boot, Swing, JPA, MariaDB. UI aplikasi adalah desktop, bukan web. |
| Login dan akun demo | Sudah ada tetapi belum sempurna | Login memakai password hash. Akun demo configurable dibuat jika belum ada (`demo` / `Demo12345!` bawaan). Login Swing belum diuji interaktif. |
| Hak akses | Sudah ada tetapi belum sempurna | Sidebar/tombol UI dibatasi role. API memakai HTTP Basic dan aturan role per controller. Role di tabel UI/dropdown tampil sebagai nama tanpa ID. Belum ada uji semua role end-to-end. |
| Database dan relasi | Sudah ada tetapi belum sempurna | Database aktif MariaDB 10.4.32: 32 barang, 1 supplier, 0 orphan item/supplier pada batch. V12 aditif diterapkan: kolom harga default dan tabel supplier/SKU beserta foreign key. Hibernate `ddl-auto=update` tetap aktif, Flyway mati, dan file `inventory_db.sql` yang terhapus sejak awal tetap tidak dipulihkan. |
| Master barang | Sudah ada tetapi belum sempurna | SKU primary key, nama unik, stok minimum, kategori, satuan, gambar, status aktif, pencarian SKU/nama dan harga default. Form dan DTO API sudah tidak meminta faktor/satuan konversi; kolom legacy dipertahankan demi kompatibilitas data. |
| Supplier | Sudah ada tetapi belum sempurna | CRUD, Gmail, lead time integer, telepon angka maks. 15 digit. Harga tersimpan per pasangan supplier/SKU dan tidak menimpa harga master. UI punya pencarian SKU/nama dan input harga. |
| Barang masuk | Sudah ada tetapi belum sempurna | Memilih master barang/supplier; mutasi IN dan pembaruan stok. Harga otomatis memakai harga supplier lalu harga default master. Input/nomor batch dihilangkan dari form dan API; tabel penerimaan internal tetap dipakai untuk FEFO dan tanggal kedaluwarsa. |
| Barang keluar/kasir | Sudah ada tetapi belum sempurna | Resep mengurangi stok bahan dengan FEFO dan lock stok. Nomor struk otomatis dari ID transaksi database. Belum ada POS SKU bebas dengan subtotal/total dan harga jual master. |
| Resep | Sudah ada tetapi belum sempurna | Komposisi terhubung ke `items.sku`, dapat disimpan/diedit/dihapus dan dipakai transaksi. Produk resep belum dipetakan ke SKU produk master; nama tabel masih `menu_packages` dan `package_components`. |
| Stok opname | Sudah ada tetapi belum sempurna | Menyimpan stok sistem/fisik/selisih, butuh persetujuan, lalu membuat penyesuaian/mutasi. Form memakai combo barang; belum pencarian SKU bebas. |
| Notifikasi dan email | Sudah ada tetapi belum sempurna | Alert stok minimum/kedaluwarsa terjadwal dan disimpan; tidak berulang selama alert aktif. Pengiriman mencoba Resend lalu SMTP melalui konfigurasi environment; belum ada pengujian kirim email aktual. |
| Laporan dan PDF | Sudah ada tetapi belum sempurna | Barang masuk, pemakaian, kedaluwarsa, mutasi serta CSV/PDF. Date picker tanggal laporan sudah ditambahkan. Belum ada laporan opname/POS terpisah; PDF tabel lebar/panjang belum diuji. |
| Unggah gambar | Sudah ada tetapi belum sempurna | Gambar disalin ke `%USERPROFILE%/.inventory-fnb/item-images` dan path disimpan di DB. Penyimpanan terikat komputer/user. |
| Offline, font, ikon | Sudah ada tetapi belum sempurna | FlatLaf dan ikon berada lokal; tidak ditemukan CDN. Font bergantung pada OS; beberapa simbol di source tampak mojibake. |
| UI/UX dan responsivitas | Sudah ada tetapi belum sempurna | Sidebar, kartu barang, tabel, dialog dan form tersedia. UI belum diuji visual/responsif. |
| Validasi input | Sudah ada tetapi belum sempurna | Backend memvalidasi kuantitas, harga, lead time, Gmail, telepon. Form tanggal laporan memiliki date picker; pengujian UI dan keseragaman validasi semua alur masih perlu dilakukan. |
| Pengujian | Sudah ada tetapi belum sempurna | 8 unit test lulus. Aplikasi berhasil startup terhadap MariaDB aktif; `/api/items` tanpa kredensial menghasilkan 401. Belum ada uji UI, semua role, transaksi DB, laporan, atau restart. |

## Klasifikasi hasil audit

- **Sudah sesuai:** data barang dipakai lintas alur dengan SKU sebagai kunci; harga supplier terpisah dari harga master; validasi Gmail/telepon/lead time di backend; nomor struk berasal dari ID transaksi; endpoint API dilindungi autentikasi.
- **Sudah ada tetapi belum sempurna:** login dan akun demo, role, CRUD barang/supplier/resep, penerimaan stok, pengeluaran bahan berbasis resep, opname, alert, laporan dan ekspor. Cakupan uji UI dan alur database lengkap masih kurang.
- **Belum terintegrasi:** produk yang dijual belum memiliki relasi SKU produk master yang kuat dengan resep; layar transaksi belum menjadi POS satu halaman dengan harga, subtotal dan total; laporan belum menyatukan penjualan, opname dan supplier.
- **Belum tersedia:** laporan opname/penjualan khusus dan pengujian visual seluruh halaman lintas resolusi. Aplikasi yang ada adalah Swing desktop, jadi requirement Tailwind web tidak cocok diterapkan tanpa mengganti platform yang secara eksplisit diminta untuk dipertahankan.
- **Mengalami error:** tidak ada error kompilasi atau unit test yang terkonfirmasi pada pemeriksaan terakhir. `mvn clean test` tidak dapat membersihkan `target` karena Windows menolak penghapusan satu folder kelas; menjalankan kompilasi dan tes di workspace yang sama berhasil setelah itu.

## Pekerjaan berikutnya

1. Ganti ketergantungan `ddl-auto=update` dengan bootstrap/migrasi versioned yang cocok untuk fresh DB dan database lama.
2. Kaitkan produk resep ke SKU master dan lengkapi POS dengan harga/subtotal/total.
3. Tambah laporan opname/penjualan serta rentang tanggal yang konsisten.
4. Uji semua role, alur UI, pengiriman email, dan persistensi pada database demo.

## Catatan database

Migrasi V12 hanya menambah kolom/tabel/foreign key; tidak menghapus atau mengubah baris barang/supplier. Setelah migrasi, startup JPA berhasil. Hibernate masih dapat mengubah skema entity secara otomatis pada startup, sehingga migrasi lintas instalasi perlu dirapikan sebelum rilis.
