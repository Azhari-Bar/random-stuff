package com.mycompany.dindukcapil.dao;

import com.mycompany.dindukcapil.models.Kartu;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.time.LocalDate;
import java.util.List;

public class KartuDAO extends BaseDAO<Kartu> {
    
    public KartuDAO(EntityManager entityManager) {
        super(entityManager, Kartu.class);
    }
    
    public List<Kartu> findByKodeBarang(String kodeBarang) {
        EntityManager em = getEntityManager();
        try {
            TypedQuery<Kartu> query = em.createQuery(
                "SELECT k FROM Kartu k WHERE k.kodeBarang = :kodeBarang ORDER BY k.tanggal DESC", Kartu.class);
            query.setParameter("kodeBarang", kodeBarang);
            return query.getResultList();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
    
    public List<Kartu> findByDateRange(String kodeBarang, LocalDate startDate, LocalDate endDate) {
        EntityManager em = getEntityManager();
        try {
            TypedQuery<Kartu> query = em.createQuery(
                "SELECT k FROM Kartu k WHERE k.kodeBarang = :kodeBarang AND k.tanggal BETWEEN :startDate AND :endDate ORDER BY k.tanggal DESC", Kartu.class);
            query.setParameter("kodeBarang", kodeBarang);
            query.setParameter("startDate", startDate);
            query.setParameter("endDate", endDate);
            return query.getResultList();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
    
    public Kartu getLatestSaldo(String kodeBarang) {
        EntityManager em = getEntityManager();
        try {
            TypedQuery<Kartu> query = em.createQuery(
                "SELECT k FROM Kartu k WHERE k.kodeBarang = :kodeBarang ORDER BY k.tanggal DESC, k.id DESC", Kartu.class);
            query.setParameter("kodeBarang", kodeBarang);
            query.setMaxResults(1);
            List<Kartu> results = query.getResultList();
            return results.isEmpty() ? null : results.get(0);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
    
    public void addMasukRecord(String kodeBarang, LocalDate tanggal, int jumlahMasuk) {
        EntityManager em = getEntityManager();
        try {
            em.getTransaction().begin();
            
            // Get latest saldo
            Kartu latest = getLatestSaldo(kodeBarang);
            int currentSaldo = latest != null ? latest.getSaldo() : 0;
            int newSaldo = currentSaldo + jumlahMasuk;
            
            // Create new record
            Kartu kartu = new Kartu();
            kartu.setKodeBarang(kodeBarang);
            kartu.setTanggal(tanggal);
            kartu.setMasuk(jumlahMasuk);
            kartu.setKeluar(null);
            kartu.setSaldo(newSaldo);
            
            em.persist(kartu);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Error adding masuk record", e);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
    
    public void addKeluarRecord(String kodeBarang, LocalDate tanggal, int jumlahKeluar) {
        EntityManager em = getEntityManager();
        try {
            em.getTransaction().begin();
            
            // Get latest saldo
            Kartu latest = getLatestSaldo(kodeBarang);
            int currentSaldo = latest != null ? latest.getSaldo() : 0;
            
            if (currentSaldo < jumlahKeluar) {
                throw new RuntimeException("Stok tidak mencukupi. Stok saat ini: " + currentSaldo);
            }
            
            int newSaldo = currentSaldo - jumlahKeluar;
            
            // Create new record
            Kartu kartu = new Kartu();
            kartu.setKodeBarang(kodeBarang);
            kartu.setTanggal(tanggal);
            kartu.setMasuk(null);
            kartu.setKeluar(jumlahKeluar);
            kartu.setSaldo(newSaldo);
            
            em.persist(kartu);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Error adding keluar record", e);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
}