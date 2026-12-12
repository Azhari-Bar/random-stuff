package com.mycompany.dindukcapil.dao;

import com.mycompany.dindukcapil.models.Barang;
import com.mycompany.dindukcapil.service.KodeGeneratorService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.List;

public class BarangDAO extends BaseDAO<Barang> {
    private final KodeGeneratorService kodeGeneratorService;
    
    public BarangDAO(EntityManager entityManager, KodeCounterDAO kodeCounterDAO) {
        super(entityManager, Barang.class);
        this.kodeGeneratorService = new KodeGeneratorService(kodeCounterDAO);
    }
    
    public List<Barang> findByKategori(String kategori) {
        TypedQuery<Barang> query = entityManager.createQuery(
            "SELECT b FROM Barang b WHERE b.kategori = :kategori", Barang.class);
        query.setParameter("kategori", kategori);
        return query.getResultList();
    }
    
    public List<Barang> findByNamaContaining(String nama) {
        TypedQuery<Barang> query = entityManager.createQuery(
            "SELECT b FROM Barang b WHERE LOWER(b.nama) LIKE LOWER(:nama)", Barang.class);
        query.setParameter("nama", "%" + nama + "%");
        return query.getResultList();
    }
    
    public List<Barang> findLowStock(int threshold) {
        TypedQuery<Barang> query = entityManager.createQuery(
            "SELECT b FROM Barang b WHERE b.stok <= :threshold", Barang.class);
        query.setParameter("threshold", threshold);
        return query.getResultList();
    }
    
    public void updateStok(String kode, int newStok) {
        EntityManager em = getEntityManager();
        try {
            em.getTransaction().begin();
            Barang barang = em.find(Barang.class, kode);
            if (barang != null) {
                barang.setStok(newStok);
                em.merge(barang);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Error updating stock", e);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
    
    /**
     * Save barang with auto-generated code if not provided
     */
    @Override
    public Barang save(Barang barang) {
        if (barang.getKode() == null || barang.getKode().trim().isEmpty()) {
            String autoKode = kodeGeneratorService.generateKodeBarang();
            barang.setKode(autoKode);
        }
        return super.save(barang);
    }
    
    /**
     * Get next auto-generated code preview
     */
    public String getNextKodePreview() {
        return kodeGeneratorService.previewKodeBarang();
    }
    
    /**
     * Check if kode already exists
     */
    public boolean isKodeExists(String kode) {
        TypedQuery<Long> query = entityManager.createQuery(
            "SELECT COUNT(b) FROM Barang b WHERE b.kode = :kode", Long.class);
        query.setParameter("kode", kode);
        return query.getSingleResult() > 0;
    }
    
    /**
     * Override delete method to reset counter when all data is deleted
     */
    @Override
    public void delete(Object id) {
        EntityManager em = getEntityManager();
        try {
            em.getTransaction().begin();
            
            // Delete the entity
            Barang entity = em.find(Barang.class, id);
            if (entity != null) {
                em.remove(entity);
            }
            
            // Check if there are any remaining barang in the same transaction
            TypedQuery<Long> countQuery = em.createQuery(
                "SELECT COUNT(b) FROM Barang b", Long.class);
            Long remainingCount = countQuery.getSingleResult();
            
            em.getTransaction().commit();
            
            // If no barang remain, reset the counter to 0 so next barang will be BRG0001
            if (remainingCount == 0) {
                kodeGeneratorService.resetCounter("barang", 0);
                System.out.println("All barang deleted. Counter reset to 0. Next barang will be BRG0001.");
            }
            
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Error deleting entity", e);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
}