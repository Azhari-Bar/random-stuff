# Sistem Pengadaan Barang (JavaFX)

Aplikasi desktop untuk mengelola sistem pengadaan barang menggunakan JavaFX.

## Persyaratan Sistem

- Java 17 atau lebih tinggi
- Apache Maven 3.6 atau lebih tinggi

## Cara Menjalankan Aplikasi

### 1. Kompilasi Proyek
```bash
mvn clean compile
```

### 2. Menjalankan Aplikasi
```bash
mvn javafx:run
```

### 3. Alternatif - Menjalankan dengan satu perintah
```bash
mvn clean compile javafx:run
```

## Fitur Aplikasi

- **Dashboard**: Tampilan ringkasan sistem
- **Master Data**: Pengelolaan data barang dan supplier
- **Purchase Order**: Pembuatan dan pengelolaan PO
- **Penerimaan Barang**: Proses penerimaan barang dari supplier
- **Pengeluaran Barang**: Proses pengeluaran barang ke unit
- **Laporan**: Laporan stok dan kartu barang

## Login

- Username: Admin (atau username apapun)
- Password: (password apapun)

## Catatan

- Aplikasi ini menggunakan JavaFX 22.0.1
- Warning yang muncul saat menjalankan aplikasi adalah normal dan tidak mempengaruhi fungsionalitas
- Aplikasi sudah dikonfigurasi dengan module system Java untuk kompatibilitas yang lebih baik

## Struktur Proyek

```
src/
├── main/
│   ├── java/
│   │   ├── module-info.java
│   │   └── com/mycompany/dindukcapil/
│   │       ├── App.java (Main class)
│   │       ├── components/ (UI Components)
│   │       ├── models/ (Data Models)
│   │       └── views/ (UI Views)
│   └── resources/
│       └── styles.css
└── pom.xml
```