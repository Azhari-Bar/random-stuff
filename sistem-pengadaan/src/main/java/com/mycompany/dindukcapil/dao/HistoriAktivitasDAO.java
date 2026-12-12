package com.mycompany.dindukcapil.dao;

import com.mycompany.dindukcapil.models.HistoriAktivitas;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.time.LocalDateTime;
import java.util.List;

public class HistoriAktivitasDAO extends BaseDAO<HistoriAktivitas> {
    
    public HistoriAktivitasDAO(EntityManager entityManager) {
        super(entityManager, HistoriAktivitas.class);
    }
    
    // Find activities by user
    public List<HistoriAktivitas> findByUserId(String userId) {
        TypedQuery<HistoriAktivitas> query = entityManager.createQuery(
            "SELECT h FROM HistoriAktivitas h WHERE h.userId = :userId ORDER BY h.timestamp DESC", 
            HistoriAktivitas.class
        );
        query.setParameter("userId", userId);
        return query.getResultList();
    }
    
    // Find activities by activity type
    public List<HistoriAktivitas> findByAktivitas(String aktivitas) {
        TypedQuery<HistoriAktivitas> query = entityManager.createQuery(
            "SELECT h FROM HistoriAktivitas h WHERE h.aktivitas = :aktivitas ORDER BY h.timestamp DESC", 
            HistoriAktivitas.class
        );
        query.setParameter("aktivitas", aktivitas);
        return query.getResultList();
    }
    
    // Find activities by table
    public List<HistoriAktivitas> findByTabelTerkait(String tabelTerkait) {
        TypedQuery<HistoriAktivitas> query = entityManager.createQuery(
            "SELECT h FROM HistoriAktivitas h WHERE h.tabelTerkait = :tabelTerkait ORDER BY h.timestamp DESC", 
            HistoriAktivitas.class
        );
        query.setParameter("tabelTerkait", tabelTerkait);
        return query.getResultList();
    }
    
    // Find activities by record ID
    public List<HistoriAktivitas> findByIdRecord(String idRecord) {
        TypedQuery<HistoriAktivitas> query = entityManager.createQuery(
            "SELECT h FROM HistoriAktivitas h WHERE h.idRecord = :idRecord ORDER BY h.timestamp DESC", 
            HistoriAktivitas.class
        );
        query.setParameter("idRecord", idRecord);
        return query.getResultList();
    }
    
    // Find activities within date range
    public List<HistoriAktivitas> findByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        TypedQuery<HistoriAktivitas> query = entityManager.createQuery(
            "SELECT h FROM HistoriAktivitas h WHERE h.timestamp >= :startDate AND h.timestamp <= :endDate ORDER BY h.timestamp DESC", 
            HistoriAktivitas.class
        );
        query.setParameter("startDate", startDate);
        query.setParameter("endDate", endDate);
        return query.getResultList();
    }
    
    // Find activities by user and activity type
    public List<HistoriAktivitas> findByUserIdAndAktivitas(String userId, String aktivitas) {
        TypedQuery<HistoriAktivitas> query = entityManager.createQuery(
            "SELECT h FROM HistoriAktivitas h WHERE h.userId = :userId AND h.aktivitas = :aktivitas ORDER BY h.timestamp DESC", 
            HistoriAktivitas.class
        );
        query.setParameter("userId", userId);
        query.setParameter("aktivitas", aktivitas);
        return query.getResultList();
    }
    
    // Find activities by user within date range
    public List<HistoriAktivitas> findByUserIdAndDateRange(String userId, LocalDateTime startDate, LocalDateTime endDate) {
        TypedQuery<HistoriAktivitas> query = entityManager.createQuery(
            "SELECT h FROM HistoriAktivitas h WHERE h.userId = :userId AND h.timestamp >= :startDate AND h.timestamp <= :endDate ORDER BY h.timestamp DESC", 
            HistoriAktivitas.class
        );
        query.setParameter("userId", userId);
        query.setParameter("startDate", startDate);
        query.setParameter("endDate", endDate);
        return query.getResultList();
    }
    
    // Get latest activities with limit
    public List<HistoriAktivitas> findLatestActivities(int limit) {
        TypedQuery<HistoriAktivitas> query = entityManager.createQuery(
            "SELECT h FROM HistoriAktivitas h ORDER BY h.timestamp DESC", 
            HistoriAktivitas.class
        );
        query.setMaxResults(limit);
        return query.getResultList();
    }
    
    // Get latest activities by user with limit
    public List<HistoriAktivitas> findLatestActivitiesByUser(String userId, int limit) {
        TypedQuery<HistoriAktivitas> query = entityManager.createQuery(
            "SELECT h FROM HistoriAktivitas h WHERE h.userId = :userId ORDER BY h.timestamp DESC", 
            HistoriAktivitas.class
        );
        query.setParameter("userId", userId);
        query.setMaxResults(limit);
        return query.getResultList();
    }
    
    // Count activities by user
    public Long countByUserId(String userId) {
        TypedQuery<Long> query = entityManager.createQuery(
            "SELECT COUNT(h) FROM HistoriAktivitas h WHERE h.userId = :userId", 
            Long.class
        );
        query.setParameter("userId", userId);
        return query.getSingleResult();
    }
    
    // Get distinct activity types
    public List<String> getDistinctAktivitas() {
        TypedQuery<String> query = entityManager.createQuery(
            "SELECT DISTINCT h.aktivitas FROM HistoriAktivitas h ORDER BY h.aktivitas", 
            String.class
        );
        return query.getResultList();
    }
    
    // Delete old activities (older than specified days)
    public int deleteOldActivities(int daysOld) {
        return entityManager.createQuery(
            "DELETE FROM HistoriAktivitas h WHERE h.timestamp < :cutoffDate"
        ).setParameter("cutoffDate", LocalDateTime.now().minusDays(daysOld))
         .executeUpdate();
    }
    
    // Log activity helper method
    public void logActivity(String userId, String aktivitas, String detail, String tabelTerkait, String idRecord) {
        HistoriAktivitas histori = new HistoriAktivitas(userId, aktivitas, detail, tabelTerkait, idRecord);
        save(histori);
    }
}