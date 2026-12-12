package com.mycompany.dindukcapil.dao;

import com.mycompany.dindukcapil.models.PO;
import com.mycompany.dindukcapil.service.KodeGeneratorService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.time.LocalDate;
import java.util.List;

public class PODAO extends BaseDAO<PO> {
    private final KodeGeneratorService kodeGeneratorService;
    
    public PODAO(EntityManager entityManager, KodeCounterDAO kodeCounterDAO) {
        super(entityManager, PO.class);
        this.kodeGeneratorService = new KodeGeneratorService(kodeCounterDAO);
    }
    
    public List<PO> findByStatus(String status) {
        EntityManager em = getEntityManager();
        try {
            TypedQuery<PO> query = em.createQuery(
                "SELECT p FROM PO p WHERE p.status = :status", PO.class);
            query.setParameter("status", status);
            return query.getResultList();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
    
    public List<PO> findBySupplier(String supplierKode) {
        EntityManager em = getEntityManager();
        try {
            TypedQuery<PO> query = em.createQuery(
                "SELECT p FROM PO p WHERE p.supplier = :supplier", PO.class);
            query.setParameter("supplier", supplierKode);
            return query.getResultList();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
    
    public List<PO> findByDateRange(LocalDate startDate, LocalDate endDate) {
        EntityManager em = getEntityManager();
        try {
            TypedQuery<PO> query = em.createQuery(
                "SELECT p FROM PO p WHERE p.tanggal BETWEEN :startDate AND :endDate", PO.class);
            query.setParameter("startDate", startDate);
            query.setParameter("endDate", endDate);
            return query.getResultList();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
    
    public List<PO> findByKategori(String kategori) {
        EntityManager em = getEntityManager();
        try {
            TypedQuery<PO> query = em.createQuery(
                "SELECT p FROM PO p WHERE p.kategori = :kategori", PO.class);
            query.setParameter("kategori", kategori);
            return query.getResultList();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
    
    public void updateStatus(String noPO, String newStatus) {
        EntityManager em = getEntityManager();
        try {
            em.getTransaction().begin();
            PO po = em.find(PO.class, noPO);
            if (po != null) {
                po.setStatus(newStatus);
                em.merge(po);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Error updating PO status", e);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
    
    public boolean isNoPOExists(String noPO) {
        EntityManager em = getEntityManager();
        try {
            TypedQuery<Long> query = em.createQuery(
                "SELECT COUNT(p) FROM PO p WHERE p.no = :noPO", Long.class);
            query.setParameter("noPO", noPO);
            return query.getSingleResult() > 0;
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
    
    /**
     * Save PO with auto-generated number if not provided
     */
    @Override
    public PO save(PO po) {
        if (po.getNo() == null || po.getNo().trim().isEmpty()) {
            String autoNo = kodeGeneratorService.generateNomorPO();
            po.setNo(autoNo);
        }
        return super.save(po);
    }
    
    /**
     * Get next auto-generated PO number preview
     */
    public String getNextNoPreview() {
        return kodeGeneratorService.previewNomorPO();
    }
    
    /**
     * Find PO by created by user
     */
    public List<PO> findByCreatedBy(Integer createdBy) {
        EntityManager em = getEntityManager();
        try {
            TypedQuery<PO> query = em.createQuery(
                "SELECT p FROM PO p WHERE p.createdBy = :createdBy", PO.class);
            query.setParameter("createdBy", createdBy);
            return query.getResultList();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    /**
     * Find PO by approved by user
     */
    public List<PO> findByApprovedBy(Integer approvedBy) {
        EntityManager em = getEntityManager();
        try {
            TypedQuery<PO> query = em.createQuery(
                "SELECT p FROM PO p WHERE p.approvedBy = :approvedBy", PO.class);
            query.setParameter("approvedBy", approvedBy);
            return query.getResultList();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
    
    /**
     * Find pending POs (status = 'PENDING')
     */
    public List<PO> findPendingPOs() {
        return findByStatus("PENDING");
    }
    
    /**
     * Find approved POs (status = 'Approved')
     */
    public List<PO> findApprovedPOs() {
        return findByStatus("Approved");
    }
    
    /**
     * Find recent POs ordered by creation date
     */
    public List<PO> findRecentPOs(int limit) {
        EntityManager em = getEntityManager();
        try {
            TypedQuery<PO> query = em.createQuery(
                "SELECT p FROM PO p ORDER BY p.createdAt DESC", PO.class);
            query.setMaxResults(limit);
            return query.getResultList();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
}