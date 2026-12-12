package com.mycompany.dindukcapil.dao;

import com.mycompany.dindukcapil.models.KodeCounter;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.Optional;

public class KodeCounterDAO extends BaseDAO<KodeCounter> {
    
    public KodeCounterDAO(EntityManager entityManager) {
        super(entityManager, KodeCounter.class);
    }
    
    // Find counter by prefix
    public Optional<KodeCounter> findByPrefix(String prefix) {
        try {
            EntityManager em = getEntityManager();
            TypedQuery<KodeCounter> query = em.createQuery(
                "SELECT k FROM KodeCounter k WHERE k.prefix = :prefix", 
                KodeCounter.class
            );
            query.setParameter("prefix", prefix);
            return Optional.of(query.getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }
    
    // Generate next code for specific type
    public String generateNextCode(String type) {
        String prefix = getPrefix(type);
        Optional<KodeCounter> counterOpt = findByPrefix(prefix);
        if (counterOpt.isPresent()) {
            KodeCounter counter = counterOpt.get();
            String nextCode = counter.generateNextCode();
            update(counter);
            return nextCode;
        } else {
            throw new RuntimeException("Counter not found for type: " + type);
        }
    }
    
    // Get current counter value
    public Integer getCurrentCounter(String type) {
        String prefix = getPrefix(type);
        Optional<KodeCounter> counterOpt = findByPrefix(prefix);
        return counterOpt.map(KodeCounter::getCounter).orElse(0);
    }
    
    // Reset counter to specific value
    public void resetCounter(String type, Integer newValue) {
        String prefix = getPrefix(type);
        Optional<KodeCounter> counterOpt = findByPrefix(prefix);
        if (counterOpt.isPresent()) {
            KodeCounter counter = counterOpt.get();
            counter.setCounter(newValue);
            update(counter);
        } else {
            throw new RuntimeException("Counter not found for type: " + type);
        }
    }
    
    // Helper method to map type to prefix
    private String getPrefix(String type) {
        switch (type.toLowerCase()) {
            case "barang": return "BRG";
            case "supplier": return "SUP";
            case "po": return "PO";
            default: throw new IllegalArgumentException("Unknown type: " + type);
        }
    }
    
    // Create or update counter
    public void createOrUpdateCounter(String prefix, Integer counter, String format, String deskripsi) {
        Optional<KodeCounter> existingCounter = findByPrefix(prefix);
        if (existingCounter.isPresent()) {
            KodeCounter kodeCounter = existingCounter.get();
            kodeCounter.setCounter(counter);
            kodeCounter.setFormat(format);
            kodeCounter.setDeskripsi(deskripsi);
            update(kodeCounter);
        } else {
            KodeCounter newCounter = new KodeCounter(prefix, counter, format, deskripsi);
            save(newCounter);
        }
    }
    
    // Get all counter prefixes
    public List<String> getAllPrefixes() {
        EntityManager em = getEntityManager();
        TypedQuery<String> query = em.createQuery(
            "SELECT k.prefix FROM KodeCounter k ORDER BY k.prefix", 
            String.class
        );
        return query.getResultList();
    }
    
    // Check if counter exists
    public boolean existsByJenis(String type) {
        try {
            String prefix = getPrefix(type);
            return findByPrefix(prefix).isPresent();
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
    
    // Get next code without incrementing (preview)
    public String previewNextCode(String type) {
        String prefix = getPrefix(type);
        Optional<KodeCounter> counterOpt = findByPrefix(prefix);
        if (counterOpt.isPresent()) {
            KodeCounter counter = counterOpt.get();
            return String.format(counter.getFormat(), counter.getPrefix(), counter.getCounter() + 1);
        } else {
            throw new RuntimeException("Counter not found for type: " + type);
        }
    }
    
    // Initialize default counters if they don't exist
    public void initializeDefaultCounters() {
        // Initialize barang counter if not exists
        if (!existsByJenis("barang")) {
            createOrUpdateCounter("BRG", 0, "%s%04d", "Kode Barang Otomatis");
        }
        
        // Initialize supplier counter if not exists
        if (!existsByJenis("supplier")) {
            createOrUpdateCounter("SUP", 0, "%s%04d", "Kode Supplier Otomatis");
        }
        
        // Initialize PO counter if not exists
        if (!existsByJenis("po")) {
            createOrUpdateCounter("PO", 0, "%s%04d", "Nomor Purchase Order Otomatis");
        }
    }
}