package com.mycompany.dindukcapil.service;

import com.mycompany.dindukcapil.dao.KodeCounterDAO;
import com.mycompany.dindukcapil.util.DatabaseManager;

public class KodeGeneratorService {
    private final KodeCounterDAO kodeCounterDAO;
    
    public KodeGeneratorService(KodeCounterDAO kodeCounterDAO) {
        this.kodeCounterDAO = kodeCounterDAO;
    }
    
    /**
     * Generate kode barang otomatis
     * Format: BRG0001, BRG0002, dst.
     */
    public String generateKodeBarang() {
        return kodeCounterDAO.generateNextCode("barang");
    }
    
    /**
     * Generate kode supplier otomatis
     * Format: SUP0001, SUP0002, dst.
     */
    public String generateKodeSupplier() {
        return kodeCounterDAO.generateNextCode("supplier");
    }
    
    /**
     * Generate nomor PO otomatis
     * Format: PO0001, PO0002, dst.
     */
    public String generateNomorPO() {
        return kodeCounterDAO.generateNextCode("po");
    }
    
    /**
     * Preview kode barang berikutnya tanpa increment
     */
    public String previewKodeBarang() {
        return kodeCounterDAO.previewNextCode("barang");
    }
    
    /**
     * Preview kode supplier berikutnya tanpa increment
     */
    public String previewKodeSupplier() {
        return kodeCounterDAO.previewNextCode("supplier");
    }
    
    /**
     * Preview nomor PO berikutnya tanpa increment
     */
    public String previewNomorPO() {
        return kodeCounterDAO.previewNextCode("po");
    }
    
    /**
     * Reset counter untuk jenis tertentu
     */
    public void resetCounter(String jenis, Integer newValue) {
        kodeCounterDAO.resetCounter(jenis, newValue);
    }
    
    /**
     * Get current counter value
     */
    public Integer getCurrentCounter(String jenis) {
        return kodeCounterDAO.getCurrentCounter(jenis);
    }
    
    /**
     * Check if auto-generation is available for specific type
     */
    public boolean isAutoGenerationAvailable(String jenis) {
        return kodeCounterDAO.existsByJenis(jenis);
    }
}