# Siklus skema database

## Strategi aplikasi

- Database yang didukung adalah MariaDB/MySQL. Konfigurasi koneksi tetap dapat diberikan melalui `DB_URL`, `DB_USERNAME`, dan `DB_PASSWORD`.
- Hibernate menggunakan `spring.jpa.hibernate.ddl-auto=validate` pada konfigurasi default, `mysql`, dan `local`. Saat startup, aplikasi memeriksa kompatibilitas mapping entity; aplikasi tidak membuat, mengubah, atau menghapus kolom/tabel.
- Flyway tetap nonaktif. Direktori migration yang ada merekam beberapa generasi skema dan seed historis yang tidak aman untuk dijalankan berurutan pada sembarang database.
- `db/schema-mysql.sql` adalah baseline untuk database baru yang kosong. File itu membuat tabel yang dipetakan entity saat ini dan tidak mengisi data operasional. Bootstrap aplikasi mengisi lookup kategori dan satuan.

## Instalasi database baru

1. Buat database kosong dengan charset/collation yang didukung, misalnya `inventory_db` dengan `utf8mb4_unicode_ci`.
2. Jalankan `src/main/resources/db/schema-mysql.sql` satu kali terhadap database kosong.
3. Atur kredensial koneksi, lalu jalankan aplikasi. Startup akan memvalidasi schema dan mengisi kategori/satuan yang belum tersedia.
4. Jika validasi gagal, hentikan proses dan bandingkan struktur database dengan baseline/entity. Jangan mengganti mode ke `update` untuk melewati kegagalan.

## Database yang sudah berisi data

1. Buat backup yang dapat dipulihkan dan uji pemulihannya pada salinan database.
2. Inventarisasi tabel, kolom, constraint, foreign key, jumlah baris, serta saldo stok agregat dan batch sebelum perubahan.
3. Jangan jalankan baseline `schema-mysql.sql` pada database tersebut. Jangan menjalankan migration lama sebagai satu rangkaian upgrade.
4. Tinjau setiap perbedaan skema terhadap entity dan migration yang relevan. Buat/terapkan hanya perubahan aditif yang sudah dipastikan aman untuk skema dan data target, lalu bandingkan ulang baris serta saldo.
5. Jalankan aplikasi dalam mode `validate`. Jika validasi gagal, hentikan rollout dan perbaiki skema melalui prosedur perubahan yang ditinjau; jangan gunakan DDL otomatis.

Perubahan inbox notifikasi, akun Supplier, email akun, dan reset password memakai migration aditif V13, V14, dan `V15__add_user_email_and_password_reset_tokens.sql` di `db/migration-mysql`. Pada database yang berada sebelum V13, jalankan berurutan setelah memastikan tabel rujukan tersedia. V15 mengisi kolom email dengan NULL untuk akun lama dan menambahkan tabel token; Superadmin dapat melengkapi email setiap akun. Migration tidak menghapus atau mengubah baris operasional. Setelah penerapan, startup memvalidasi mapping menggunakan `ddl-auto=validate`.

## Migration historis

Migration di `db/migration` dan `db/migration-mysql` dipertahankan sebagai catatan evolusi skema. Beberapa migration MySQL mengasumsikan bentuk tabel lama. Secara khusus, `V7__replace_demo_fnb_seed_with_agb_catalog.sql` menghapus baris dari tabel operasional sebelum memasukkan katalog pengganti. Jangan menjalankan V7 pada database berisi data yang harus dipertahankan. V9 menyalin relasi ID ke SKU lalu menghapus kolom relasi lama; pemakaiannya juga memerlukan verifikasi struktur dan backup.

Perubahan skema mendatang harus memiliki jalur yang jelas untuk database kosong dan database yang sudah digunakan, disertai verifikasi sebelum/sesudah. Tidak ada migration historis yang dijalankan oleh perubahan ini.
