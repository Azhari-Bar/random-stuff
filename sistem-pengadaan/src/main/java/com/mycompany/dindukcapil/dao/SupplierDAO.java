package com.mycompany.dindukcapil.dao;

import com.mycompany.dindukcapil.models.Supplier;
import com.mycompany.dindukcapil.service.KodeGeneratorService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.List;

public class SupplierDAO extends BaseDAO<Supplier> {
    private final KodeGeneratorService kodeGeneratorService;
    
    public SupplierDAO(EntityManager entityManager, KodeCounterDAO kodeCounterDAO) {
        super(entityManager, Supplier.class);
        this.kodeGeneratorService = new KodeGeneratorService(kodeCounterDAO);
    }
    
    public List<Supplier> findByNamaContaining(String nama) {
        TypedQuery<Supplier> query = entityManager.createQuery(
            "SELECT s FROM Supplier s WHERE LOWER(s.nama) LIKE LOWER(:nama)", Supplier.class);
        query.setParameter("nama", "%" + nama + "%");
        return query.getResultList();
    }
    
    public Supplier findByKode(String kode) {
        return entityManager.find(Supplier.class, kode);
    }
    
    public boolean isKodeExists(String kode) {
        TypedQuery<Long> query = entityManager.createQuery(
            "SELECT COUNT(s) FROM Supplier s WHERE s.kode = :kode", Long.class);
        query.setParameter("kode", kode);
        return query.getSingleResult() > 0;
    }
    
    /**
     * Save supplier with auto-generated code if not provided
     */
    @Override
    public Supplier save(Supplier supplier) {
        if (supplier.getKode() == null || supplier.getKode().trim().isEmpty()) {
            String autoKode = kodeGeneratorService.generateKodeSupplier();
            supplier.setKode(autoKode);
        }
        return super.save(supplier);
    }
    
    /**
     * Get next auto-generated code preview
     */
    public String getNextKodePreview() {
        return kodeGeneratorService.previewKodeSupplier();
    }
    
    /**
     * Find suppliers by email
     */
    public List<Supplier> findByEmailContaining(String email) {
        TypedQuery<Supplier> query = entityManager.createQuery(
            "SELECT s FROM Supplier s WHERE LOWER(s.email) LIKE LOWER(:email)", Supplier.class);
        query.setParameter("email", "%" + email + "%");
        return query.getResultList();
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
            Supplier entity = em.find(Supplier.class, id);
            if (entity != null) {
                em.remove(entity);
            }
            
            // Check if there are any remaining suppliers in the same transaction
            TypedQuery<Long> countQuery = em.createQuery(
                "SELECT COUNT(s) FROM Supplier s", Long.class);
            Long remainingCount = countQuery.getSingleResult();
            
            em.getTransaction().commit();
            
            // If no suppliers remain, reset the counter to 0 so next supplier will be SUP0001
            if (remainingCount == 0) {
                kodeGeneratorService.resetCounter("supplier", 0);
                System.out.println("All suppliers deleted. Counter reset to 0. Next supplier will be SUP0001.");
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
    
    /**
     * Find suppliers by alamat
     */
    public List<Supplier> findByAlamatContaining(String alamat) {
        TypedQuery<Supplier> query = entityManager.createQuery(
            "SELECT s FROM Supplier s WHERE LOWER(s.alamat) LIKE LOWER(:alamat)", Supplier.class);
        query.setParameter("alamat", "%" + alamat + "%");
        return query.getResultList();
    }
}