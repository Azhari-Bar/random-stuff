# Database Setup - Sistem Pengadaan Barang

## Cara Import Database MySQL

### 1. Persiapan
- Pastikan MySQL Server sudah terinstall dan berjalan
- Pastikan Anda memiliki akses sebagai user dengan privilege CREATE DATABASE

### 2. Import via MySQL Command Line
```bash
# Login ke MySQL
mysql -u root -p

# Atau langsung import file
mysql -u root -p < pengadaan_pu.sql
```

### 3. Import via phpMyAdmin
1. Buka phpMyAdmin di browser
2. Klik tab "Import"
3. Pilih file `pengadaan_pu.sql`
4. Klik "Go" untuk mengeksekusi

### 4. Import via MySQL Workbench
1. Buka MySQL Workbench
2. Connect ke MySQL Server
3. File → Run SQL Script
4. Pilih file `pengadaan_pu.sql`
5. Klik "Start" untuk mengeksekusi

### 5. Verifikasi Import
Setelah import berhasil, jalankan query berikut untuk memverifikasi:

```sql
USE pengadaan_pu;
SHOW TABLES;
SELECT COUNT(*) FROM supplier;
SELECT COUNT(*) FROM barang;
SELECT COUNT(*) FROM po;
SELECT COUNT(*) FROM stok;
SELECT COUNT(*) FROM kartu;
```

## Struktur Database

### Tabel Utama
1. **supplier** - Data supplier/vendor
2. **barang** - Master data barang
3. **po** - Purchase Order
4. **stok** - Monitoring stok barang
5. **kartu** - Kartu stok (mutasi barang)

### Views
1. **v_stok_rendah** - Laporan barang dengan stok rendah
2. **v_po_supplier** - Laporan PO per supplier
3. **v_mutasi_barang** - Laporan mutasi barang per periode

### Stored Procedures
1. **UpdateStokBarang** - Procedure untuk update stok dengan validasi

## Konfigurasi Aplikasi

Setelah database berhasil diimport, update file `persistence.xml` dengan konfigurasi MySQL:

```xml
<property name="javax.persistence.jdbc.driver" value="com.mysql.cj.jdbc.Driver"/>
<property name="javax.persistence.jdbc.url" value="jdbc:mysql://localhost:3306/pengadaan_pu?useSSL=false&amp;serverTimezone=UTC"/>
<property name="javax.persistence.jdbc.user" value="root"/>
<property name="javax.persistence.jdbc.password" value="your_password"/>
<property name="hibernate.dialect" value="org.hibernate.dialect.MySQL8Dialect"/>
```

## Sample Data

Database sudah terisi dengan sample data:
- 6 Supplier
- 15 Barang (berbagai kategori)
- 6 Purchase Order
- 15 Record Stok
- 18 Record Kartu Stok

## Troubleshooting

### Error: Access denied
- Pastikan user MySQL memiliki privilege yang cukup
- Gunakan user root atau buat user baru dengan privilege CREATE, INSERT, UPDATE, DELETE

### Error: Unknown database
- Database akan dibuat otomatis oleh script
- Pastikan user memiliki privilege CREATE DATABASE

### Error: Table already exists
- Script menggunakan `DROP TABLE IF EXISTS` untuk menghindari konflik
- Jika masih error, hapus database manual: `DROP DATABASE pengadaan_pu;`

## Kontak
Jika ada pertanyaan atau masalah, silakan hubungi tim development.