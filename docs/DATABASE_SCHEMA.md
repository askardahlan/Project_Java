# Database MariaDB

## Impor manual

1. Jalankan MariaDB dan impor `inventory_db.sql` dari direktori proyek, misalnya dengan `mysql -u root -p < inventory_db.sql`.
2. Pastikan hasil impor menggunakan database `inventory_db`. URL bawaan aplikasi adalah `jdbc:mariadb://localhost:3306/inventory_db?serverTimezone=UTC`.
3. Jika kredensial atau alamat database berbeda, atur `DB_URL`, `DB_USERNAME`, dan `DB_PASSWORD`.
4. Jalankan aplikasi. Hibernate memakai `ddl-auto=validate` untuk memeriksa skema dan tidak mengubah database saat startup.

Dump `inventory_db.sql` memuat perintah pembuatan/pemilihan database dan tabel. Tinjau isi dump dan buat backup sebelum mengimpornya ke server yang sudah menyimpan data karena impor dapat mengganti tabel.

## Database yang sudah berisi data

Jangan impor dump langsung ke database operasional tanpa meninjau dampaknya. Cadangkan database, bandingkan tabel dan kolom dengan `inventory_db.sql` serta entity JPA, lalu terapkan perubahan skema secara manual dan terkontrol. Startup akan gagal jika skema tidak sesuai dengan mapping entity.
