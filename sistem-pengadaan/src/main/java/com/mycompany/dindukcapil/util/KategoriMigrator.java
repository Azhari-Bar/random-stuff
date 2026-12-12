package com.mycompany.dindukcapil.util;

import com.mycompany.dindukcapil.models.Barang;
import com.mycompany.dindukcapil.models.KategoriBarang;
import com.mycompany.dindukcapil.dao.KategoriBarangDAO;
import jakarta.persistence.EntityManager;

/**
 * Utility class untuk migrasi kategori dari enum ke tabel database
 */
public class KategoriMigrator {
    
    private final DatabaseManager dbManager;
    
    public KategoriMigrator(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }
    
    /**
     * Migrasi semua kategori dari enum ke tabel kategori_barang
     */
    public void migrateKategoriFromEnum() {
        try {
            KategoriBarangDAO kategoriDAO = dbManager.getKategoriBarangDAO();
            
            System.out.println("=== Migrasi Kategori dari Enum ke Database ===");
            
            // Migrasi semua kategori dari enum
            for (Barang.Kategori enumKategori : Barang.Kategori.values()) {
                String namaKategori = enumKategori.getDisplayName();
                
                // Cek apakah kategori sudah ada
                if (!kategoriDAO.existsByNama(namaKategori)) {
                    KategoriBarang kategoriBarang = new KategoriBarang(
                        namaKategori,
                        "Kategori yang dimigrasi dari sistem lama"
                    );
                    
                    kategoriDAO.save(kategoriBarang);
                    System.out.println("✓ Kategori ditambahkan: " + namaKategori);
                } else {
                    System.out.println("- Kategori sudah ada: " + namaKategori);
                }
            }
            
            System.out.println("=== Migrasi Kategori Selesai ===");
            
        } catch (Exception e) {
            System.err.println("Error saat migrasi kategori: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Menampilkan semua kategori yang tersedia
     */
    public void displayAvailableKategori() {
        try {
            KategoriBarangDAO kategoriDAO = dbManager.getKategoriBarangDAO();
            var kategoriList = kategoriDAO.findAllOrderByNama();
            
            System.out.println("\n=== Daftar Kategori yang Tersedia ===");
            if (kategoriList.isEmpty()) {
                System.out.println("Belum ada kategori yang tersimpan.");
            } else {
                for (int i = 0; i < kategoriList.size(); i++) {
                    KategoriBarang kategori = kategoriList.get(i);
                    System.out.println((i + 1) + ". " + kategori.getNama());
                }
                System.out.println("\nTotal kategori: " + kategoriList.size());
            }
            
        } catch (Exception e) {
            System.err.println("Error saat menampilkan kategori: " + e.getMessage());
            e.printStackTrace();
        }
    }
}