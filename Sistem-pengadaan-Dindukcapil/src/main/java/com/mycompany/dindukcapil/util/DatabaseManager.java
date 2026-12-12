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
            
            // Create default users if they don't exist
            createDefaultUsers();
            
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
    
    private void createDefaultUsers() {
        try {
            EntityManager em = emf.createEntityManager();
            
            // Check if any users exist using direct EntityManager query
            Long userCount = em.createQuery("SELECT COUNT(u) FROM User u", Long.class).getSingleResult();
            
            if (userCount == 0) {
                System.out.println("Creating default users...");
                
                em.getTransaction().begin();
                
                // Create admin user
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword("admin");
                admin.setNamaLengkap("Administrator");
                admin.setEmail("admin@pengadaan.com");
                admin.setRole(User.Role.admin);
                admin.setStatus(User.Status.aktif);
                em.persist(admin);
                
                // Create admin1 user
                User admin1 = new User();
                admin1.setUsername("admin1");
                admin1.setPassword("admin1");
                admin1.setNamaLengkap("Admin Satu");
                admin1.setEmail("admin1@pengadaan.com");
                admin1.setRole(User.Role.admin);
                admin1.setStatus(User.Status.aktif);
                em.persist(admin1);
                
                // Create test user
                User test = new User();
                test.setUsername("test");
                test.setPassword("test");
                test.setNamaLengkap("Test User");
                test.setEmail("test@pengadaan.com");
                test.setRole(User.Role.admin);
                test.setStatus(User.Status.aktif);
                em.persist(test);
                
                // Create regular user
                User user = new User();
                user.setUsername("user");
                user.setPassword("user123");
                user.setNamaLengkap("User Biasa");
                user.setEmail("user@pengadaan.com");
                user.setRole(User.Role.user);
                user.setStatus(User.Status.aktif);
                em.persist(user);
                
                em.getTransaction().commit();
                System.out.println("Default users created successfully!");
            } else {
                System.out.println("Users already exist, skipping default user creation.");
            }
            
            em.close();
        } catch (Exception e) {
            System.err.println("Error creating default users: " + e.getMessage());
            e.printStackTrace();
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
        // Note: This main method should not be called during normal application execution
        // It's only for standalone database operations
        System.out.println("DatabaseManager main method called - this should only happen for standalone operations");
        
        if (args.length > 0) {
            System.out.println("Standalone database operation requested: " + args[0]);
            // For standalone operations, we can safely create a new instance
            // since this won't interfere with the main application
        } else {
            System.out.println("No arguments provided to DatabaseManager main method");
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