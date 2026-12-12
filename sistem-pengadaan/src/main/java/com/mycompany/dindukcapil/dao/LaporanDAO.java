package com.mycompany.dindukcapil.dao;

import com.mycompany.dindukcapil.models.Laporan;
import com.mycompany.dindukcapil.models.Laporan.JenisLaporan;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.time.LocalDate;
import java.util.List;

public class LaporanDAO extends BaseDAO<Laporan> {
    
    public LaporanDAO(EntityManager entityManager) {
        super(entityManager, Laporan.class);
    }
    
    // Find reports by type
    public List<Laporan> findByJenisLaporan(JenisLaporan jenisLaporan) {
        TypedQuery<Laporan> query = entityManager.createQuery(
            "SELECT l FROM Laporan l WHERE l.jenisLaporan = :jenisLaporan ORDER BY l.createdAt DESC", 
            Laporan.class
        );
        query.setParameter("jenisLaporan", jenisLaporan);
        return query.getResultList();
    }
    
    // Find reports by creator
    public List<Laporan> findByCreatedBy(String createdBy) {
        TypedQuery<Laporan> query = entityManager.createQuery(
            "SELECT l FROM Laporan l WHERE l.createdBy = :createdBy ORDER BY l.createdAt DESC", 
            Laporan.class
        );
        query.setParameter("createdBy", createdBy);
        return query.getResultList();
    }
    
    // Find reports within date range
    public List<Laporan> findByDateRange(LocalDate startDate, LocalDate endDate) {
        TypedQuery<Laporan> query = entityManager.createQuery(
            "SELECT l FROM Laporan l WHERE l.periodeAwal >= :startDate AND l.periodeAkhir <= :endDate ORDER BY l.createdAt DESC", 
            Laporan.class
        );
        query.setParameter("startDate", startDate);
        query.setParameter("endDate", endDate);
        return query.getResultList();
    }
    
    // Find reports by type and creator
    public List<Laporan> findByJenisLaporanAndCreatedBy(JenisLaporan jenisLaporan, String createdBy) {
        TypedQuery<Laporan> query = entityManager.createQuery(
            "SELECT l FROM Laporan l WHERE l.jenisLaporan = :jenisLaporan AND l.createdBy = :createdBy ORDER BY l.createdAt DESC", 
            Laporan.class
        );
        query.setParameter("jenisLaporan", jenisLaporan);
        query.setParameter("createdBy", createdBy);
        return query.getResultList();
    }
    
    // Find reports created within specific date range
    public List<Laporan> findByCreatedAtRange(LocalDate startDate, LocalDate endDate) {
        TypedQuery<Laporan> query = entityManager.createQuery(
            "SELECT l FROM Laporan l WHERE DATE(l.createdAt) >= :startDate AND DATE(l.createdAt) <= :endDate ORDER BY l.createdAt DESC", 
            Laporan.class
        );
        query.setParameter("startDate", startDate);
        query.setParameter("endDate", endDate);
        return query.getResultList();
    }
    
    // Get latest reports with limit
    public List<Laporan> findLatestReports(int limit) {
        TypedQuery<Laporan> query = entityManager.createQuery(
            "SELECT l FROM Laporan l ORDER BY l.createdAt DESC", 
            Laporan.class
        );
        query.setMaxResults(limit);
        return query.getResultList();
    }
    
    // Count reports by type
    public Long countByJenisLaporan(JenisLaporan jenisLaporan) {
        TypedQuery<Long> query = entityManager.createQuery(
            "SELECT COUNT(l) FROM Laporan l WHERE l.jenisLaporan = :jenisLaporan", 
            Long.class
        );
        query.setParameter("jenisLaporan", jenisLaporan);
        return query.getSingleResult();
    }
    
    // Get distinct report types
    public List<JenisLaporan> getDistinctJenisLaporan() {
        TypedQuery<JenisLaporan> query = entityManager.createQuery(
            "SELECT DISTINCT l.jenisLaporan FROM Laporan l ORDER BY l.jenisLaporan", 
            JenisLaporan.class
        );
        return query.getResultList();
    }
    
    // Delete old reports (older than specified days)
    public int deleteOldReports(int daysOld) {
        return entityManager.createQuery(
            "DELETE FROM Laporan l WHERE l.createdAt < :cutoffDate"
        ).setParameter("cutoffDate", LocalDate.now().minusDays(daysOld).atStartOfDay())
         .executeUpdate();
    }
}