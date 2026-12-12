package com.mycompany.dindukcapil.util;

import com.mycompany.dindukcapil.models.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class DatabaseInitializer {
    private DatabaseManager dbManager;
    private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    public DatabaseInitializer() {
        // Default constructor for standalone usage
    }
    
    public DatabaseInitializer(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }
    
    public void initializeDatabase() {
        try {
            // Check if data already exists
            if (!dbManager.getBarangDAO().findAll().isEmpty()) {
                System.out.println("Database already contains data. Skipping full initialization.");
                // But still check and create PO data if missing
                initializePOIfEmpty();
                return;
            }
            
            System.out.println("Initializing database with sample data...");
            
            // Initialize sample data
            initializeSuppliers();
            initializeBarang();
            initializePO();
            initializeStok();
            initializeKartu();
            
            System.out.println("Database initialization completed successfully!");
            
        } catch (Exception e) {
            System.err.println("Error initializing database: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Initialize PO data only if no PO data exists
     */
    public void initializePOIfEmpty() {
        try {
            if (dbManager.getPODAO().findAll().isEmpty()) {
                System.out.println("No PO data found. Creating sample PO data...");
                initializePO();
                System.out.println("Sample PO data created successfully!");
            } else {
                System.out.println("PO data already exists. Skipping PO initialization.");
            }
        } catch (Exception e) {
            System.err.println("Error initializing PO data: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void initializeSuppliers() {
        System.out.println("Creating sample suppliers...");
        
        Supplier supplier1 = new Supplier();
        supplier1.setKode("SUP001");
        supplier1.setNama("PT Sinar Jaya");
        supplier1.setKontak("021-1234567");
        dbManager.getSupplierDAO().save(supplier1);
        
        Supplier supplier2 = new Supplier();
        supplier2.setKode("SUP002");
        supplier2.setNama("CV Maju Bersama");
        supplier2.setKontak("021-7654321");
        dbManager.getSupplierDAO().save(supplier2);
        
        Supplier supplier3 = new Supplier();
        supplier3.setKode("SUP003");
        supplier3.setNama("PT Berkah Jaya");
        supplier3.setKontak("021-9876543");
        dbManager.getSupplierDAO().save(supplier3);
        
        Supplier supplier4 = new Supplier();
        supplier4.setKode("SUP004");
        supplier4.setNama("CV Elektronik Mandiri");
        supplier4.setKontak("021-5555666");
        dbManager.getSupplierDAO().save(supplier4);
    }
    
    private void initializeBarang() {
        System.out.println("Creating sample barang...");
        
        // Alat Tulis Kantor
        Barang barang1 = new Barang();
        barang1.setKode("BRG001");
        barang1.setNama("Kertas A4");
        barang1.setKategori(Barang.Kategori.ALAT_TULIS_KANTOR.getDisplayName());
        barang1.setStok(25);
        dbManager.getBarangDAO().save(barang1);
        
        Barang barang2 = new Barang();
        barang2.setKode("BRG002");
        barang2.setNama("Pulpen");
        barang2.setKategori(Barang.Kategori.ALAT_TULIS_KANTOR.getDisplayName());
        barang2.setStok(150);
        dbManager.getBarangDAO().save(barang2);
        
        Barang barang3 = new Barang();
        barang3.setKode("BRG003");
        barang3.setNama("Pensil");
        barang3.setKategori(Barang.Kategori.ALAT_TULIS_KANTOR.getDisplayName());
        barang3.setStok(75);
        dbManager.getBarangDAO().save(barang3);
        
        Barang barang4 = new Barang();
        barang4.setKode("BRG004");
        barang4.setNama("Stapler");
        barang4.setKategori(Barang.Kategori.ALAT_TULIS_KANTOR.getDisplayName());
        barang4.setStok(3);
        dbManager.getBarangDAO().save(barang4);
        
        // Elektronik
        Barang barang5 = new Barang();
        barang5.setKode("BRG005");
        barang5.setNama("Mouse");
        barang5.setKategori(Barang.Kategori.BAHAN_KOMPUTER.getDisplayName());
        barang5.setStok(12);
        dbManager.getBarangDAO().save(barang5);
        
        Barang barang6 = new Barang();
        barang6.setKode("BRG006");
        barang6.setNama("Keyboard");
        barang6.setKategori(Barang.Kategori.BAHAN_KOMPUTER.getDisplayName());
        barang6.setStok(8);
        dbManager.getBarangDAO().save(barang6);
        
        Barang barang7 = new Barang();
        barang7.setKode("BRG007");
        barang7.setNama("Tinta Printer");
        barang7.setKategori(Barang.Kategori.BAHAN_KOMPUTER.getDisplayName());
        barang7.setStok(5);
        dbManager.getBarangDAO().save(barang7);
        
        // Peralatan Kantor
        Barang barang8 = new Barang();
        barang8.setKode("BRG008");
        barang8.setNama("Meja Kerja");
        barang8.setKategori(Barang.Kategori.PERABOTAN_KANTOR.getDisplayName());
        barang8.setStok(15);
        dbManager.getBarangDAO().save(barang8);
        
        Barang barang9 = new Barang();
        barang9.setKode("BRG009");
        barang9.setNama("Kursi Kantor");
        barang9.setKategori(Barang.Kategori.PERABOTAN_KANTOR.getDisplayName());
        barang9.setStok(20);
        dbManager.getBarangDAO().save(barang9);
    }
    
    private void initializePO() {
        System.out.println("Creating sample purchase orders...");
        
        // PO001 with details
        PO po1 = new PO();
        po1.setNo("PO001");
        po1.setTanggal(LocalDate.parse("2024-01-15"));
        po1.setSupplier("PT Sinar Jaya");
        po1.setKategori("Alat Tulis Kantor");
        po1.setTotal(new java.math.BigDecimal("2500000"));
        po1.setStatus("Pending");
        dbManager.getPODAO().save(po1);
        
        // PO001 Details
        PODetail detail1_1 = new PODetail("PO001", "BRG001", "Kertas A4", 100, new java.math.BigDecimal("15000"), "Kertas A4 80gsm", "Rim");
        PODetail detail1_2 = new PODetail("PO001", "BRG002", "Pulpen", 50, new java.math.BigDecimal("5000"), "Pulpen biru", "Pcs");
        PODetail detail1_3 = new PODetail("PO001", "BRG003", "Pensil", 30, new java.math.BigDecimal("3000"), "Pensil 2B", "Pcs");
        dbManager.getPoDetailDAO().save(detail1_1);
        dbManager.getPoDetailDAO().save(detail1_2);
        dbManager.getPoDetailDAO().save(detail1_3);
        
        // PO002 with details
        PO po2 = new PO();
        po2.setNo("PO002");
        po2.setTanggal(LocalDate.parse("2024-01-16"));
        po2.setSupplier("CV Maju Bersama");
        po2.setKategori("Elektronik");
        po2.setTotal(new java.math.BigDecimal("5750000"));
        po2.setStatus("Approved");
        dbManager.getPODAO().save(po2);
        
        // PO002 Details
        PODetail detail2_1 = new PODetail("PO002", "BRG004", "Laptop", 2, new java.math.BigDecimal("2500000"), "Laptop Core i5", "Unit");
        PODetail detail2_2 = new PODetail("PO002", "BRG005", "Mouse", 5, new java.math.BigDecimal("150000"), "Mouse wireless", "Pcs");
        dbManager.getPoDetailDAO().save(detail2_1);
        dbManager.getPoDetailDAO().save(detail2_2);
        
        // PO003 with details
        PO po3 = new PO();
        po3.setNo("PO003");
        po3.setTanggal(LocalDate.parse("2024-01-17"));
        po3.setSupplier("PT Berkah Jaya");
        po3.setKategori("Peralatan Kantor");
        po3.setTotal(new java.math.BigDecimal("12000000"));
        po3.setStatus("Pending");
        dbManager.getPODAO().save(po3);
        
        // PO003 Details
        PODetail detail3_1 = new PODetail("PO003", "BRG006", "Meja Kantor", 10, new java.math.BigDecimal("800000"), "Meja kantor kayu", "Unit");
        PODetail detail3_2 = new PODetail("PO003", "BRG007", "Kursi Kantor", 10, new java.math.BigDecimal("400000"), "Kursi kantor putar", "Unit");
        dbManager.getPoDetailDAO().save(detail3_1);
        dbManager.getPoDetailDAO().save(detail3_2);
        
        // PO004 with details
        PO po4 = new PO();
        po4.setNo("PO004");
        po4.setTanggal(LocalDate.parse("2024-01-18"));
        po4.setSupplier("CV Elektronik Mandiri");
        po4.setKategori("Elektronik");
        po4.setTotal(new java.math.BigDecimal("3200000"));
        po4.setStatus("Completed");
        dbManager.getPODAO().save(po4);
        
        // PO004 Details
        PODetail detail4_1 = new PODetail("PO004", "BRG008", "Printer", 2, new java.math.BigDecimal("1200000"), "Printer laser", "Unit");
        PODetail detail4_2 = new PODetail("PO004", "BRG009", "Scanner", 1, new java.math.BigDecimal("800000"), "Scanner A4", "Unit");
        dbManager.getPoDetailDAO().save(detail4_1);
        dbManager.getPoDetailDAO().save(detail4_2);
        
        System.out.println("Sample PO and PODetail data created successfully!");
    }
    
    private void initializeStok() {
        System.out.println("Creating sample stok records...");
        
        Stok stok1 = new Stok();
        stok1.setKode("BRG001");
        stok1.setNama("Kertas A4");
        stok1.setStok(25);
        stok1.setStatus("Aman");
        dbManager.getStokDAO().save(stok1);
        
        Stok stok2 = new Stok();
        stok2.setKode("BRG002");
        stok2.setNama("Pulpen");
        stok2.setStok(150);
        stok2.setStatus("Aman");
        dbManager.getStokDAO().save(stok2);
        
        Stok stok3 = new Stok();
        stok3.setKode("BRG005");
        stok3.setNama("Mouse");
        stok3.setStok(5);
        stok3.setStatus("Menipis");
        dbManager.getStokDAO().save(stok3);
        
        Stok stok4 = new Stok();
        stok4.setKode("BRG007");
        stok4.setNama("Tinta Printer");
        stok4.setStok(5);
        stok4.setStatus("Menipis");
        dbManager.getStokDAO().save(stok4);
        
        Stok stok5 = new Stok();
        stok5.setKode("BRG004");
        stok5.setNama("Stapler");
        stok5.setStok(3);
        stok5.setStatus("Kritis");
        dbManager.getStokDAO().save(stok5);
    }
    
    private void initializeKartu() {
        System.out.println("Creating sample kartu records...");
        
        // Kartu untuk Kertas A4
        Kartu kartu1 = new Kartu();
        kartu1.setTanggal(LocalDate.parse("2024-01-15"));
        kartu1.setMasuk(50);
        kartu1.setKeluar(null);
        kartu1.setSaldo(50);
        dbManager.getKartuDAO().save(kartu1);
        
        Kartu kartu2 = new Kartu();
        kartu2.setTanggal(LocalDate.parse("2024-01-16"));
        kartu2.setMasuk(null);
        kartu2.setKeluar(25);
        kartu2.setSaldo(25);
        dbManager.getKartuDAO().save(kartu2);
        
        // Kartu untuk Pulpen
        Kartu kartu3 = new Kartu();
        kartu3.setTanggal(LocalDate.parse("2024-01-15"));
        kartu3.setMasuk(200);
        kartu3.setKeluar(null);
        kartu3.setSaldo(200);
        dbManager.getKartuDAO().save(kartu3);
        
        Kartu kartu4 = new Kartu();
        kartu4.setTanggal(LocalDate.parse("2024-01-17"));
        kartu4.setMasuk(null);
        kartu4.setKeluar(50);
        kartu4.setSaldo(150);
        dbManager.getKartuDAO().save(kartu4);
        
        // Kartu untuk Mouse
        Kartu kartu5 = new Kartu();
        kartu5.setTanggal(LocalDate.parse("2024-01-16"));
        kartu5.setMasuk(15);
        kartu5.setKeluar(null);
        kartu5.setSaldo(15);
        dbManager.getKartuDAO().save(kartu5);
        
        Kartu kartu6 = new Kartu();
        kartu6.setTanggal(LocalDate.parse("2024-01-18"));
        kartu6.setMasuk(null);
        kartu6.setKeluar(10);
        kartu6.setSaldo(5);
        dbManager.getKartuDAO().save(kartu6);
    }
    
    public static void main(String[] args) {
        DatabaseInitializer initializer = new DatabaseInitializer();
        initializer.dbManager = DatabaseManager.getInstance();
        initializer.initializeDatabase();
    }
}