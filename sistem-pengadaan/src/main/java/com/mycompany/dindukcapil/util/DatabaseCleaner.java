package com.mycompany.dindukcapil.util;

import com.mycompany.dindukcapil.models.*;
import java.util.List;

public class DatabaseCleaner {
    private DatabaseManager dbManager;
    
    public DatabaseCleaner() {
        this.dbManager = DatabaseManager.getInstance();
    }
    
    /**
     * Menghapus semua data PODetail yang ada
     */
    public void cleanAllPODetails() {
        try {
            System.out.println("Menghapus semua data PODetail...");
            
            // Hapus semua PODetail
            List<PODetail> allPODetails = dbManager.getPoDetailDAO().findAll();
            System.out.println("Found " + allPODetails.size() + " PODetail records to delete");
            
            for (PODetail detail : allPODetails) {
                dbManager.getPoDetailDAO().delete(detail.getId());
                System.out.println("Deleted PODetail: " + detail.getPoNo() + " - " + detail.getNamaBarang());
            }
            
            System.out.println("All PODetail data cleaned successfully!");
            
        } catch (Exception e) {
            System.err.println("Error cleaning PODetail data: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Menghapus semua data dummy yang dibuat oleh DatabaseInitializer
     */
    public void cleanDummyData() {
        try {
            System.out.println("Menghapus data dummy...");
            
            // Hapus PO dummy berdasarkan nomor PO yang diketahui
            String[] dummyPONumbers = {"PO001", "PO002", "PO003", "PO004"};
            
            for (String poNo : dummyPONumbers) {
                try {
                    // Hapus PODetail terlebih dahulu
                    List<PODetail> details = dbManager.getPoDetailDAO().findByPoNo(poNo);
                    for (PODetail detail : details) {
                        dbManager.getPoDetailDAO().delete(detail.getId());
                    }
                    
                    // Hapus PO
                    PO po = dbManager.getPODAO().findById(poNo);
                    if (po != null) {
                        dbManager.getPODAO().delete(poNo);
                        System.out.println("Deleted dummy PO: " + poNo);
                    }
                } catch (Exception e) {
                    System.out.println("PO " + poNo + " tidak ditemukan atau sudah dihapus");
                }
            }
            
            // Hapus barang dummy berdasarkan kode yang diketahui
            String[] dummyBarangCodes = {"BRG001", "BRG002", "BRG003", "BRG004", "BRG005", 
                                       "BRG006", "BRG007", "BRG008", "BRG009"};
            
            for (String kodeBarang : dummyBarangCodes) {
                try {
                    Barang barang = dbManager.getBarangDAO().findByKode(kodeBarang);
                    if (barang != null) {
                        dbManager.getBarangDAO().delete(kodeBarang);
                        System.out.println("Deleted dummy Barang: " + kodeBarang);
                    }
                } catch (Exception e) {
                    System.out.println("Barang " + kodeBarang + " tidak ditemukan atau sudah dihapus");
                }
            }
            
            // Hapus supplier dummy berdasarkan nama yang diketahui
            String[] dummySupplierNames = {"PT Sinar Jaya", "CV Maju Bersama", "PT Berkah Jaya", "CV Elektronik Mandiri"};
            
            for (String supplierName : dummySupplierNames) {
                try {
                    List<Supplier> suppliers = dbManager.getSupplierDAO().findAll();
                    for (Supplier supplier : suppliers) {
                        if (supplierName.equals(supplier.getNama())) {
                            dbManager.getSupplierDAO().delete(supplier.getKode());
                            System.out.println("Deleted dummy Supplier: " + supplierName);
                            break;
                        }
                    }
                } catch (Exception e) {
                    System.out.println("Supplier " + supplierName + " tidak ditemukan atau sudah dihapus");
                }
            }
            
            // Hapus data stok dummy
            try {
                List<Stok> stokList = dbManager.getStokDAO().findAll();
                for (Stok stok : stokList) {
                    // Hapus stok yang terkait dengan barang dummy
                    for (String dummyCode : dummyBarangCodes) {
                        if (dummyCode.equals(stok.getKode())) {
                            dbManager.getStokDAO().delete(stok.getKode());
                            System.out.println("Deleted dummy Stok: " + stok.getKode());
                            break;
                        }
                    }
                }
            } catch (Exception e) {
                System.out.println("Error menghapus data stok dummy: " + e.getMessage());
            }
            
            // Hapus data kartu dummy
            try {
                List<Kartu> kartuList = dbManager.getKartuDAO().findAll();
                for (Kartu kartu : kartuList) {
                    // Hapus kartu yang terkait dengan barang dummy
                    for (String dummyCode : dummyBarangCodes) {
                        if (dummyCode.equals(kartu.getKodeBarang())) {
                            dbManager.getKartuDAO().delete(kartu.getId());
                            System.out.println("Deleted dummy Kartu: " + kartu.getId());
                            break;
                        }
                    }
                }
            } catch (Exception e) {
                System.out.println("Error menghapus data kartu dummy: " + e.getMessage());
            }
            
            System.out.println("Pembersihan data dummy selesai!");
            
        } catch (Exception e) {
            System.err.println("Error saat membersihkan data dummy: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public static void main(String[] args) {
        DatabaseCleaner cleaner = new DatabaseCleaner();
        cleaner.cleanDummyData();
    }
}