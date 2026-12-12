package com.mycompany.dindukcapil.util;

import com.mycompany.dindukcapil.dao.*;
import com.mycompany.dindukcapil.models.*;
import com.mycompany.dindukcapil.service.KodeGeneratorService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class DatabaseManager {
    private static DatabaseManager instance;
    private EntityManagerFactory emf;
    
    // DAO instances
    private BarangDAO barangDAO;
    private SupplierDAO supplierDAO;
    private PODAO poDAO;
    private StokDAO stokDAO;
    private KartuDAO kartuDAO;
    private UserDAO userDAO;
    private PODetailDAO poDetailDAO;
    private LaporanDAO laporanDAO;
    private HistoriAktivitasDAO historiAktivitasDAO;
    private KodeCounterDAO kodeCounterDAO;
    private KategoriBarangDAO kategoriBarangDAO;
    
    private DatabaseManager() {
        try {
            System.out.println("Initializing EntityManagerFactory...");
            emf = Persistence.createEntityManagerFactory("pengadaan-pu");
            System.out.println("EntityManagerFactory created successfully");
            initializeDAOs();
            initializeDatabase();
        } catch (Exception e) {
            System.err.println("Failed to initialize DatabaseManager: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Database initialization failed", e);
        }
    }
    
    public static DatabaseManager getInstance() {
        if (instance == null) {
            synchronized (DatabaseManager.class) {
                if (instance == null) {
                    instance = new DatabaseManager();
                }
            }
        }
        return instance;
    }
    
    /**
     * Membersihkan semua data PODetail dari database
     */
    private void cleanAllPODetailData() {
        try {
            System.out.println("Cleaning all PODetail data from database...");
            
            // Ambil semua PODetail yang ada
            var allPODetails = poDetailDAO.findAll();
            System.out.println("Found " + allPODetails.size() + " PODetail records to clean");
            
            // Hapus semua PODetail
            for (var poDetail : allPODetails) {
                try {
                    poDetailDAO.delete(poDetail.getId());
                    System.out.println("Deleted PODetail: " + poDetail.getPoNo() + " - " + poDetail.getNamaBarang());
                } catch (Exception e) {
                    System.err.println("Error deleting PODetail: " + e.getMessage());
                }
            }
            
            System.out.println("All PODetail data cleanup completed");
            
        } catch (Exception e) {
            System.err.println("Error cleaning PODetail data: " + e.getMessage());
        }
    }
    
    /**
     * Menghapus data dummy yang mungkin sudah ada di database
     */
    private void cleanDummyData() {
        try {
            System.out.println("Checking for dummy data to clean...");
            
            // Hapus PO dummy berdasarkan nomor PO yang diketahui
            String[] dummyPONumbers = {"PO001", "PO002", "PO003", "PO004"};
            
            for (String poNo : dummyPONumbers) {
                 try {
                     PO po = poDAO.findById(poNo);
                     if (po != null) {
                         // Hapus PODetail terlebih dahulu
                         poDetailDAO.deleteByPoNo(poNo);
                         // Hapus PO
                         poDAO.delete(poNo);
                         System.out.println("Deleted dummy PO: " + poNo);
                     }
                 } catch (Exception e) {
                     // PO tidak ditemukan, skip
                 }
             }
            
            System.out.println("Dummy data cleanup completed");
            
        } catch (Exception e) {
            System.err.println("Error cleaning dummy data: " + e.getMessage());
        }
    }
    
    /**
     * Memastikan data barang tersedia untuk PODetail yang ada
     */
    private void ensureBarangDataForPODetails() {
        try {
            System.out.println("Ensuring barang data for existing PODetails...");
            
            // Ambil semua PODetail yang ada
            var allPODetails = poDetailDAO.findAll();
            System.out.println("Found " + allPODetails.size() + " PODetail records");
            
            int createdCount = 0;
            for (var poDetail : allPODetails) {
                String kodeBarang = poDetail.getKodeBarang();
                System.out.println("Checking barang: " + kodeBarang + " - " + poDetail.getNamaBarang());
                
                // Cek apakah barang sudah ada
                var existingBarang = barangDAO.findByKode(kodeBarang);
                if (existingBarang == null) {
                    System.out.println("Barang not found, creating: " + kodeBarang);
                    // Buat barang baru berdasarkan PODetail
                    var barang = new com.mycompany.dindukcapil.models.Barang();
                    barang.setKode(kodeBarang);
                    barang.setNama(poDetail.getNamaBarang());
                    barang.setKategori("Umum"); // Default kategori
                    barang.setStok(0); // Stok awal 0
                    barang.setSpesifikasi(poDetail.getSpesifikasi());
                    
                    barangDAO.save(barang);
                    createdCount++;
                    System.out.println("Created barang: " + kodeBarang + " - " + poDetail.getNamaBarang());
                } else {
                    System.out.println("Barang already exists: " + kodeBarang + " - " + existingBarang.getNama());
                }
            }
            
            System.out.println("Barang data ensured for PODetails. Created " + createdCount + " new barang records.");
            
        } catch (Exception e) {
            System.err.println("Error ensuring barang data: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void initializeDAOs() {
        // Set the static EMF in BaseDAO before creating DAOs
        com.mycompany.dindukcapil.dao.BaseDAO.setEntityManagerFactory(emf);
        
        // Create EntityManager for initialization only
        EntityManager initEm = emf.createEntityManager();
        
        try {
            // Initialize all DAOs with the same EntityManager to avoid circular dependency
            kodeCounterDAO = new KodeCounterDAO(initEm);
            barangDAO = new BarangDAO(initEm, kodeCounterDAO);
            supplierDAO = new SupplierDAO(initEm, kodeCounterDAO);
            poDAO = new PODAO(initEm, kodeCounterDAO);
            poDetailDAO = new PODetailDAO(initEm);
            stokDAO = new StokDAO(initEm);
            kartuDAO = new KartuDAO(initEm);
            userDAO = new UserDAO(initEm);
            laporanDAO = new LaporanDAO(initEm);
            historiAktivitasDAO = new HistoriAktivitasDAO(initEm);
            kategoriBarangDAO = new KategoriBarangDAO(initEm);
            
            // Initialize default counters
            kodeCounterDAO.initializeDefaultCounters();
            
        } finally {
            // Close the initialization EntityManager after setup
            if (initEm != null && initEm.isOpen()) {
                initEm.close();
            }
        }
    }
    
    private void initializeDatabase() {
        try {
            // Migrate kategori from enum to database after all DAOs are initialized
            initializeDefaultKategori();
            
            // Hapus data dummy jika ada
            cleanDummyData();
            
            // Hapus semua PODetail untuk memastikan tidak ada data dummy yang tersisa
            cleanAllPODetailData();
            
            // Note: ensureBarangDataForPODetails() removed to prevent automatic barang creation
            // This was causing unwanted barang entries when creating POs
            
            System.out.println("Database initialized successfully - no sample data created");
        } catch (Exception e) {
            System.err.println("Error initializing database: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void initializeDefaultKategori() {
        try {
            KategoriMigrator migrator = new KategoriMigrator(this);
            migrator.migrateKategoriFromEnum();
        } catch (Exception e) {
            System.err.println("Error initializing default kategori: " + e.getMessage());
        }
    }

    
    // Getter methods for DAOs
    public BarangDAO getBarangDAO() { return barangDAO; }
    public SupplierDAO getSupplierDAO() { return supplierDAO; }
    public PODAO getPODAO() { return poDAO; }
    public StokDAO getStokDAO() { return stokDAO; }
    public KartuDAO getKartuDAO() { return kartuDAO; }
    public UserDAO getUserDAO() {
        return userDAO;
    }
    
    public PODetailDAO getPoDetailDAO() {
        return poDetailDAO;
    }
    
    public LaporanDAO getLaporanDAO() {
        return laporanDAO;
    }
    
    public HistoriAktivitasDAO getHistoriAktivitasDAO() {
        return historiAktivitasDAO;
    }
    
    public KodeCounterDAO getKodeCounterDAO() {
        return kodeCounterDAO;
    }
    
    public KategoriBarangDAO getKategoriBarangDAO() {
        return kategoriBarangDAO;
    }
    
    public EntityManager getEntityManager() {
        if (emf == null) {
            throw new IllegalStateException("EntityManagerFactory is not initialized. Database connection failed.");
        }
        // Always create a new EntityManager to avoid "Session/EntityManager is closed" errors
        return emf.createEntityManager();
    }
    
    public jakarta.persistence.EntityManagerFactory getEntityManagerFactory() {
        if (emf == null) {
            throw new IllegalStateException("EntityManagerFactory is not initialized. Database connection failed.");
        }
        return emf;
    }
    

    
    /**
     * Membersihkan semua data PODetail dari database
     */
    public void cleanAllPODetails() {
        DatabaseCleaner cleaner = new DatabaseCleaner();
        cleaner.cleanAllPODetails();
    }
    
    /**
     * Method untuk menjalankan pembersihan PODetail dari command line
     */
    public static void main(String[] args) {
        if (args.length > 0) {
            if ("--clean-podetails".equals(args[0])) {
                try {
                    System.out.println("Starting PODetail cleanup...");
                    
                    DatabaseManager dbManager = DatabaseManager.getInstance();
                    
                    // Show current PODetail count
                    java.util.List<com.mycompany.dindukcapil.models.PODetail> allPODetails = dbManager.getPoDetailDAO().findAll();
                    System.out.println("Current PODetail records: " + allPODetails.size());
                    
                    if (allPODetails.size() > 0) {
                        System.out.println("\nCurrent PODetail records:");
                        for (com.mycompany.dindukcapil.models.PODetail detail : allPODetails) {
                            System.out.println("- PO: " + detail.getPoNo() + ", Item: " + detail.getNamaBarang() + ", Qty: " + detail.getJumlah());
                        }
                        
                        // Clean all PODetail data
                        dbManager.cleanAllPODetails();
                        
                        // Verify cleanup
                        java.util.List<com.mycompany.dindukcapil.models.PODetail> remainingPODetails = dbManager.getPoDetailDAO().findAll();
                        System.out.println("\nRemaining PODetail records after cleanup: " + remainingPODetails.size());
                        
                        if (remainingPODetails.size() == 0) {
                            System.out.println("✓ All PODetail data successfully cleaned!");
                        } else {
                            System.out.println("⚠ Some PODetail records still remain:");
                            for (com.mycompany.dindukcapil.models.PODetail detail : remainingPODetails) {
                                System.out.println("- PO: " + detail.getPoNo() + ", Item: " + detail.getNamaBarang());
                            }
                        }
                    } else {
                        System.out.println("No PODetail records found. Database is already clean.");
                    }
                    
                } catch (Exception e) {
                    System.err.println("Error during cleanup: " + e.getMessage());
                    e.printStackTrace();
                }
            } else if ("--check-podetails".equals(args[0])) {
                try {
                    System.out.println("Checking PODetail records...");
                    
                    DatabaseManager dbManager = DatabaseManager.getInstance();
                    
                    // Get all PODetail records
                    java.util.List<com.mycompany.dindukcapil.models.PODetail> allPODetails = dbManager.getPoDetailDAO().findAll();
                    System.out.println("Found " + allPODetails.size() + " PODetail records:");
                    
                    if (allPODetails.size() > 0) {
                        for (com.mycompany.dindukcapil.models.PODetail detail : allPODetails) {
                            System.out.println("- PO: " + detail.getPoNo() + ", Item: " + detail.getNamaBarang() + ", Qty: " + detail.getJumlah());
                        }
                    } else {
                        System.out.println("No PODetail records found in database.");
                    }
                    
                } catch (Exception e) {
                    System.err.println("Error checking PODetail records: " + e.getMessage());
                    e.printStackTrace();
                }
            } else if ("--clean-all-podetails".equals(args[0])) {
                try {
                    System.out.println("Cleaning all PODetail data...");
                    
                    DatabaseManager dbManager = DatabaseManager.getInstance();
                    dbManager.cleanAllPODetailData();
                    
                    System.out.println("All PODetail data cleanup completed");
                    
                } catch (Exception e) {
                    System.err.println("Error during cleanup: " + e.getMessage());
                    e.printStackTrace();
                }
            } else {
                System.out.println("Usage: java DatabaseManager [--clean-podetails|--check-podetails|--clean-all-podetails]");
            }
        } else {
            System.out.println("Usage: java DatabaseManager [--clean-podetails|--check-podetails|--clean-all-podetails]");
        }
    }
    
    public void shutdown() {
        try {
            if (emf != null && emf.isOpen()) {
                emf.close();
            }
        } catch (Exception e) {
            System.err.println("Error shutting down DatabaseManager: " + e.getMessage());
        }
    }
    
    // Utility method to test database connection
    public boolean testConnection() {
        try {
            EntityManager em = getEntityManager();
            em.close();
            return true;
        } catch (Exception e) {
            System.err.println("Database connection test failed: " + e.getMessage());
            return false;
        }
    }
}