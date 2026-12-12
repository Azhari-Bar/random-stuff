package com.mycompany.dindukcapil.dao;

import com.mycompany.dindukcapil.models.PODetail;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.List;

public class PODetailDAO extends BaseDAO<PODetail> {
    
    public PODetailDAO(EntityManager entityManager) {
        super(entityManager, PODetail.class);
    }
    
    // Find all details for a specific PO
    public List<PODetail> findByPoNo(String poNo) {
        EntityManager em = null;
        try {
            // Get a fresh EntityManager to avoid "Session/EntityManager is closed" errors
            em = getEntityManager();
            TypedQuery<PODetail> query = em.createQuery(
                "SELECT pd FROM PODetail pd WHERE pd.poNo = :poNo ORDER BY pd.id", 
                PODetail.class
            );
            query.setParameter("poNo", poNo);
            return query.getResultList();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
    
    // Find details by item code
    public List<PODetail> findByKodeBarang(String kodeBarang) {
        TypedQuery<PODetail> query = entityManager.createQuery(
            "SELECT pd FROM PODetail pd WHERE pd.kodeBarang = :kodeBarang ORDER BY pd.createdAt DESC", 
            PODetail.class
        );
        query.setParameter("kodeBarang", kodeBarang);
        return query.getResultList();
    }
    
    // Find details by item name (partial match)
    public List<PODetail> findByNamaBarangContaining(String namaBarang) {
        TypedQuery<PODetail> query = entityManager.createQuery(
            "SELECT pd FROM PODetail pd WHERE LOWER(pd.namaBarang) LIKE LOWER(:namaBarang) ORDER BY pd.namaBarang", 
            PODetail.class
        );
        query.setParameter("namaBarang", "%" + namaBarang + "%");
        return query.getResultList();
    }
    
    // Delete all details for a specific PO
    public int deleteByPoNo(String poNo) {
        return entityManager.createQuery(
            "DELETE FROM PODetail pd WHERE pd.poNo = :poNo"
        ).setParameter("poNo", poNo).executeUpdate();
    }
    
    // Get total quantity for a specific item across all POs
    public Long getTotalQuantityByKodeBarang(String kodeBarang) {
        TypedQuery<Long> query = entityManager.createQuery(
            "SELECT COALESCE(SUM(pd.jumlah), 0) FROM PODetail pd WHERE pd.kodeBarang = :kodeBarang", 
            Long.class
        );
        query.setParameter("kodeBarang", kodeBarang);
        return query.getSingleResult();
    }
    
    // Get count of details for a specific PO
    public Long countByPoNo(String poNo) {
        TypedQuery<Long> query = entityManager.createQuery(
            "SELECT COUNT(pd) FROM PODetail pd WHERE pd.poNo = :poNo", 
            Long.class
        );
        query.setParameter("poNo", poNo);
        return query.getSingleResult();
    }
    
    // Find details with quantity greater than specified amount
    public List<PODetail> findByJumlahGreaterThan(Integer minQuantity) {
        TypedQuery<PODetail> query = entityManager.createQuery(
            "SELECT pd FROM PODetail pd WHERE pd.jumlah > :minQuantity ORDER BY pd.jumlah DESC", 
            PODetail.class
        );
        query.setParameter("minQuantity", minQuantity);
        return query.getResultList();
    }
    
    // Get most ordered items (by total quantity)
    public List<Object[]> getMostOrderedItems(int limit) {
        TypedQuery<Object[]> query = entityManager.createQuery(
            "SELECT pd.kodeBarang, pd.namaBarang, SUM(pd.jumlah) as totalQuantity " +
            "FROM PODetail pd " +
            "GROUP BY pd.kodeBarang, pd.namaBarang " +
            "ORDER BY totalQuantity DESC", 
            Object[].class
        );
        query.setMaxResults(limit);
        return query.getResultList();
    }
}