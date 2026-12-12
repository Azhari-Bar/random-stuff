-- =============================================
-- Database: pengadaan_pu
-- Description: Database untuk Sistem Pengadaan Barang
-- Created: 2024
-- =============================================

-- Create database
CREATE DATABASE IF NOT EXISTS `pengadaan_pu` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `pengadaan_pu`;

-- =============================================
-- Table structure for table `users`
-- =============================================
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL,
  `password` varchar(255) NOT NULL,
  `nama_lengkap` varchar(100) NOT NULL,
  `email` varchar(100) DEFAULT NULL,
  `role` enum('admin','user','operator') NOT NULL DEFAULT 'user',
  `status` enum('aktif','nonaktif') NOT NULL DEFAULT 'aktif',
  `created_at` timestamp DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_users_username` (`username`),
  UNIQUE KEY `uk_users_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================
-- Table structure for table `supplier`
-- =============================================
DROP TABLE IF EXISTS `supplier`;
CREATE TABLE `supplier` (
  `kode` varchar(20) NOT NULL,
  `nama` varchar(100) NOT NULL,
  `kontak` varchar(50) DEFAULT NULL,
  `alamat` text DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `npwp` varchar(20) DEFAULT NULL,
  `created_at` timestamp DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`kode`),
  UNIQUE KEY `uk_supplier_nama` (`nama`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================
-- Table structure for table `barang`
-- =============================================
DROP TABLE IF EXISTS `barang`;
CREATE TABLE `barang` (
  `kode` varchar(20) NOT NULL,
  `nama` varchar(100) NOT NULL,
  `kategori` enum(
    'ALAT LISTRIK',
    'ALAT TULIS KANTOR',
    'KERTAS DAN COVER',
    'ALAT/BAHAN UNTUK KEG. KANTOR LAINNYA',
    'BAHAN BAKAR DAN PELUMAS',
    'BELANJA BAHAN BANGUNAN & KONTRUKSI',
    'BAHAN CETAK',
    'BAHAN KOMPUTER',
    'BAHAN LAINNYA',
    'BENDA POS',
    'ISI TABUNG GAS',
    'NATURA',
    'OBAT',
    'PERABOTAN KANTOR',
    'PERLENGKAPAN DINAS',
    'SUKU CADANG ALAT ANGKUT'
  ) NOT NULL,
  `stok` int(11) NOT NULL DEFAULT 0,
  `satuan` varchar(20) DEFAULT 'pcs',
  `harga_satuan` decimal(15,2) DEFAULT 0.00,
  `alamat_tujuan` varchar(200) DEFAULT NULL,
  `spesifikasi` text DEFAULT NULL,
  `created_at` timestamp DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`kode`),
  KEY `idx_barang_kategori` (`kategori`),
  KEY `idx_barang_stok` (`stok`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================
-- Table structure for table `po`
-- =============================================
DROP TABLE IF EXISTS `po`;
CREATE TABLE `po` (
  `no` varchar(20) NOT NULL,
  `tanggal` date NOT NULL,
  `supplier` varchar(100) NOT NULL,
  `kategori` varchar(50) NOT NULL,
  `total` varchar(50) NOT NULL,
  `status` enum('Pending','Approved','Completed','Cancelled') NOT NULL DEFAULT 'Pending',
  `alamat_pengiriman` text DEFAULT NULL,
  `keterangan` text,
  `created_by` int(11) DEFAULT NULL,
  `approved_by` int(11) DEFAULT NULL,
  `approved_at` timestamp NULL DEFAULT NULL,
  `created_at` timestamp DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`no`),
  KEY `idx_po_tanggal` (`tanggal`),
  KEY `idx_po_status` (`status`),
  KEY `idx_po_supplier` (`supplier`),
  KEY `fk_po_created_by` (`created_by`),
  KEY `fk_po_approved_by` (`approved_by`),
  CONSTRAINT `fk_po_created_by` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`) ON DELETE SET NULL,
  CONSTRAINT `fk_po_approved_by` FOREIGN KEY (`approved_by`) REFERENCES `users` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================
-- Table structure for table `po_detail`
-- =============================================
DROP TABLE IF EXISTS `po_detail`;
CREATE TABLE `po_detail` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `po_no` varchar(20) NOT NULL,
  `kode_barang` varchar(20) NOT NULL,
  `nama_barang` varchar(100) NOT NULL,
  `jumlah` int(11) NOT NULL,
  `harga_satuan` decimal(15,2) NOT NULL,
  `subtotal` decimal(15,2) NOT NULL,
  `created_at` timestamp DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `fk_po_detail_po` (`po_no`),
  KEY `fk_po_detail_barang` (`kode_barang`),
  CONSTRAINT `fk_po_detail_po` FOREIGN KEY (`po_no`) REFERENCES `po` (`no`) ON DELETE CASCADE,
  CONSTRAINT `fk_po_detail_barang` FOREIGN KEY (`kode_barang`) REFERENCES `barang` (`kode`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================
-- Table structure for table `stok`
-- =============================================
DROP TABLE IF EXISTS `stok`;
CREATE TABLE `stok` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `kode` varchar(20) NOT NULL,
  `nama` varchar(100) NOT NULL,
  `stok` varchar(20) NOT NULL,
  `status` enum('Aman','Menipis','Kritis') NOT NULL DEFAULT 'Aman',
  `min_stok` int(11) DEFAULT 10,
  `created_at` timestamp DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_stok_kode` (`kode`),
  KEY `idx_stok_status` (`status`),
  CONSTRAINT `fk_stok_barang` FOREIGN KEY (`kode`) REFERENCES `barang` (`kode`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================
-- Table structure for table `kartu`
-- =============================================
DROP TABLE IF EXISTS `kartu`;
CREATE TABLE `kartu` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `kode_barang` varchar(20) DEFAULT NULL,
  `tanggal` date NOT NULL,
  `masuk` varchar(20) DEFAULT '-',
  `keluar` varchar(20) DEFAULT '-',
  `saldo` varchar(20) NOT NULL,
  `keterangan` varchar(200) DEFAULT NULL,
  `created_by` int(11) DEFAULT NULL,
  `created_at` timestamp DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_kartu_tanggal` (`tanggal`),
  KEY `idx_kartu_kode_barang` (`kode_barang`),
  KEY `fk_kartu_created_by` (`created_by`),
  CONSTRAINT `fk_kartu_barang` FOREIGN KEY (`kode_barang`) REFERENCES `barang` (`kode`) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT `fk_kartu_created_by` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================
-- Table structure for table `laporan`
-- =============================================
DROP TABLE IF EXISTS `laporan`;
CREATE TABLE `laporan` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `jenis_laporan` enum('stok','pembelian','mutasi','supplier') NOT NULL,
  `periode_dari` date NOT NULL,
  `periode_sampai` date NOT NULL,
  `parameter` json DEFAULT NULL,
  `hasil` longtext DEFAULT NULL,
  `created_by` int(11) DEFAULT NULL,
  `created_at` timestamp DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_laporan_jenis` (`jenis_laporan`),
  KEY `idx_laporan_periode` (`periode_dari`, `periode_sampai`),
  KEY `fk_laporan_created_by` (`created_by`),
  CONSTRAINT `fk_laporan_created_by` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================
-- Table structure for table `histori_aktivitas`
-- =============================================
DROP TABLE IF EXISTS `histori_aktivitas`;
CREATE TABLE `histori_aktivitas` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) DEFAULT NULL,
  `aktivitas` varchar(100) NOT NULL,
  `deskripsi` text DEFAULT NULL,
  `tabel_terkait` varchar(50) DEFAULT NULL,
  `id_record` varchar(50) DEFAULT NULL,
  `data_lama` json DEFAULT NULL,
  `data_baru` json DEFAULT NULL,
  `ip_address` varchar(45) DEFAULT NULL,
  `user_agent` varchar(255) DEFAULT NULL,
  `created_at` timestamp DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_histori_user` (`user_id`),
  KEY `idx_histori_aktivitas` (`aktivitas`),
  KEY `idx_histori_tanggal` (`created_at`),
  CONSTRAINT `fk_histori_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================
-- Table structure for table `kode_counter`
-- =============================================
DROP TABLE IF EXISTS `kode_counter`;
CREATE TABLE `kode_counter` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `prefix` varchar(10) NOT NULL,
  `counter` int(11) NOT NULL DEFAULT 1,
  `format` varchar(20) NOT NULL,
  `deskripsi` varchar(100) DEFAULT NULL,
  `updated_at` timestamp DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_kode_prefix` (`prefix`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================
-- Insert default admin user
-- =============================================
INSERT INTO `users` (`username`, `password`, `nama_lengkap`, `email`, `role`, `status`) VALUES
('admin', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Administrator', 'admin@pengadaan.com', 'admin', 'aktif'),
('user', 'user123', 'User Biasa', 'user@pengadaan.com', 'user', 'aktif'),
('test', 'test', 'Test User', 'test@pengadaan.com', 'admin', 'aktif'),
('admin1', 'admin1', 'Admin Satu', 'admin1@pengadaan.com', 'admin', 'aktif');
-- Password admin: password (hashed with bcrypt)
-- Password user: user123 (plain text)
-- Password test: test (plain text)

-- =============================================
-- Insert kode counter defaults
-- =============================================
INSERT INTO `kode_counter` (`prefix`, `counter`, `format`, `deskripsi`) VALUES
('BRG', 1, 'BRG{YYYY}{MM}{###}', 'Kode Barang Otomatis'),
('SUP', 1, 'SUP{###}', 'Kode Supplier Otomatis'),
('PO', 1, 'PO{YYYY}{MM}{###}', 'Nomor Purchase Order Otomatis');

-- =============================================
-- Create Views for reporting
-- =============================================

-- View untuk laporan stok rendah
CREATE OR REPLACE VIEW `v_stok_rendah` AS
SELECT 
    b.kode,
    b.nama,
    b.kategori,
    b.stok,
    s.min_stok,
    s.status,
    b.alamat_tujuan,
    CASE 
        WHEN b.stok <= (s.min_stok * 0.5) THEN 'Kritis'
        WHEN b.stok <= s.min_stok THEN 'Menipis'
        ELSE 'Aman'
    END AS status_calculated
FROM barang b
LEFT JOIN stok s ON b.kode = s.kode
WHERE b.stok <= COALESCE(s.min_stok, 10)
ORDER BY b.stok ASC;

-- View untuk laporan PO per supplier
CREATE OR REPLACE VIEW `v_po_supplier` AS
SELECT 
    p.supplier,
    COUNT(*) as total_po,
    SUM(CASE WHEN p.status = 'Pending' THEN 1 ELSE 0 END) as po_pending,
    SUM(CASE WHEN p.status = 'Approved' THEN 1 ELSE 0 END) as po_approved,
    SUM(CASE WHEN p.status = 'Completed' THEN 1 ELSE 0 END) as po_completed,
    SUM(CASE WHEN p.status = 'Cancelled' THEN 1 ELSE 0 END) as po_cancelled
FROM po p
GROUP BY p.supplier
ORDER BY total_po DESC;

-- View untuk laporan mutasi barang
CREATE OR REPLACE VIEW `v_mutasi_barang` AS
SELECT 
    k.kode_barang,
    b.nama as nama_barang,
    b.kategori,
    DATE_FORMAT(k.tanggal, '%Y-%m') as periode,
    SUM(CASE WHEN k.masuk != '-' THEN CAST(k.masuk AS UNSIGNED) ELSE 0 END) as total_masuk,
    SUM(CASE WHEN k.keluar != '-' THEN CAST(k.keluar AS UNSIGNED) ELSE 0 END) as total_keluar,
    COUNT(*) as total_transaksi
FROM kartu k
LEFT JOIN barang b ON k.kode_barang = b.kode
GROUP BY k.kode_barang, b.nama, b.kategori, DATE_FORMAT(k.tanggal, '%Y-%m')
ORDER BY periode DESC, k.kode_barang;

-- View untuk histori aktivitas dengan detail user
CREATE OR REPLACE VIEW `v_histori_aktivitas` AS
SELECT 
    h.id,
    h.aktivitas,
    h.deskripsi,
    h.tabel_terkait,
    h.id_record,
    u.username,
    u.nama_lengkap,
    h.created_at
FROM histori_aktivitas h
LEFT JOIN users u ON h.user_id = u.id
ORDER BY h.created_at DESC;

-- =============================================
-- Create Functions
-- =============================================

DELIMITER //

-- Function untuk generate kode otomatis
CREATE FUNCTION GenerateKode(p_prefix VARCHAR(10)) 
RETURNS VARCHAR(20)
READS SQL DATA
DETERMINISTIC
BEGIN
    DECLARE v_counter INT DEFAULT 1;
    DECLARE v_format VARCHAR(20);
    DECLARE v_result VARCHAR(20);
    DECLARE v_year VARCHAR(4);
    DECLARE v_month VARCHAR(2);
    
    -- Get current counter and format
    SELECT counter, format INTO v_counter, v_format
    FROM kode_counter 
    WHERE prefix = p_prefix;
    
    -- Get current year and month
    SET v_year = YEAR(CURDATE());
    SET v_month = LPAD(MONTH(CURDATE()), 2, '0');
    
    -- Generate code based on format
    SET v_result = REPLACE(v_format, '{YYYY}', v_year);
    SET v_result = REPLACE(v_result, '{MM}', v_month);
    SET v_result = REPLACE(v_result, '{###}', LPAD(v_counter, 3, '0'));
    
    -- Update counter
    UPDATE kode_counter 
    SET counter = counter + 1 
    WHERE prefix = p_prefix;
    
    RETURN v_result;
END//

DELIMITER ;

-- =============================================
-- Create Stored Procedures
-- =============================================

DELIMITER //

-- Procedure untuk update stok barang dengan histori
CREATE PROCEDURE UpdateStokBarang(
    IN p_kode VARCHAR(20),
    IN p_jumlah INT,
    IN p_tipe ENUM('masuk', 'keluar'),
    IN p_keterangan VARCHAR(200),
    IN p_user_id INT
)
BEGIN
    DECLARE current_stok INT DEFAULT 0;
    DECLARE new_saldo INT DEFAULT 0;
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;
    
    START TRANSACTION;
    
    -- Get current stock
    SELECT stok INTO current_stok FROM barang WHERE kode = p_kode;
    
    -- Calculate new stock
    IF p_tipe = 'masuk' THEN
        SET new_saldo = current_stok + p_jumlah;
        -- Update barang stock
        UPDATE barang SET stok = new_saldo WHERE kode = p_kode;
        -- Insert kartu record
        INSERT INTO kartu (kode_barang, tanggal, masuk, keluar, saldo, keterangan, created_by)
        VALUES (p_kode, CURDATE(), p_jumlah, '-', new_saldo, p_keterangan, p_user_id);
    ELSE
        IF current_stok >= p_jumlah THEN
            SET new_saldo = current_stok - p_jumlah;
            -- Update barang stock
            UPDATE barang SET stok = new_saldo WHERE kode = p_kode;
            -- Insert kartu record
            INSERT INTO kartu (kode_barang, tanggal, masuk, keluar, saldo, keterangan, created_by)
            VALUES (p_kode, CURDATE(), '-', p_jumlah, new_saldo, p_keterangan, p_user_id);
        ELSE
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Stok tidak mencukupi';
        END IF;
    END IF;
    
    -- Update stok table
    INSERT INTO stok (kode, nama, stok, status, min_stok) 
    SELECT kode, nama, new_saldo, 
           CASE 
               WHEN new_saldo <= 5 THEN 'Kritis'
               WHEN new_saldo <= 10 THEN 'Menipis'
               ELSE 'Aman'
           END,
           10
    FROM barang WHERE kode = p_kode
    ON DUPLICATE KEY UPDATE 
        stok = new_saldo,
        status = CASE 
            WHEN new_saldo <= 5 THEN 'Kritis'
            WHEN new_saldo <= 10 THEN 'Menipis'
            ELSE 'Aman'
        END;
    
    -- Insert histori aktivitas
    INSERT INTO histori_aktivitas (user_id, aktivitas, deskripsi, tabel_terkait, id_record)
    VALUES (p_user_id, CONCAT('Update Stok ', UPPER(p_tipe)), 
            CONCAT('Barang: ', p_kode, ', Jumlah: ', p_jumlah, ', Keterangan: ', p_keterangan),
            'barang', p_kode);
    
    COMMIT;
END//

-- Procedure untuk log aktivitas
CREATE PROCEDURE LogAktivitas(
    IN p_user_id INT,
    IN p_aktivitas VARCHAR(100),
    IN p_deskripsi TEXT,
    IN p_tabel_terkait VARCHAR(50),
    IN p_id_record VARCHAR(50),
    IN p_data_lama JSON,
    IN p_data_baru JSON
)
BEGIN
    INSERT INTO histori_aktivitas (
        user_id, aktivitas, deskripsi, tabel_terkait, id_record, 
        data_lama, data_baru, ip_address, user_agent
    ) VALUES (
        p_user_id, p_aktivitas, p_deskripsi, p_tabel_terkait, p_id_record,
        p_data_lama, p_data_baru, NULL, NULL
    );
END//

DELIMITER ;

-- =============================================
-- Create Indexes for better performance
-- =============================================
CREATE INDEX idx_barang_nama ON barang(nama);
CREATE INDEX idx_po_tanggal_status ON po(tanggal, status);
CREATE INDEX idx_kartu_tanggal_kode ON kartu(tanggal, kode_barang);
CREATE INDEX idx_stok_status_kode ON stok(status, kode);
CREATE INDEX idx_users_role ON users(role);
CREATE INDEX idx_users_status ON users(status);

-- =============================================
-- End of SQL Script
-- =============================================

-- Show summary
SELECT 'Database pengadaan_pu berhasil dibuat!' as status;
SELECT COUNT(*) as total_users FROM users;
SELECT COUNT(*) as total_kode_counter FROM kode_counter;