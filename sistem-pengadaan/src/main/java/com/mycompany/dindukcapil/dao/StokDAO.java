package com.mycompany.dindukcapil.dao;

import com.mycompany.dindukcapil.models.Stok;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.List;

public class StokDAO extends BaseDAO<Stok> {
    
    public StokDAO(EntityManager entityManager) {
        super(entityManager, Stok.class);
    }
    
    public List<Stok> findByStatus(String status) {
        TypedQuery<Stok> query = entityManager.createQuery(
            "SELECT s FROM Stok s WHERE s.status = :status", Stok.class);
        query.setParameter("status", status);
        return query.getResultList();
    }
    
    public List<Stok> findLowStock(int threshold) {
        TypedQuery<Stok> query = entityManager.createQuery(
            "SELECT s FROM Stok s WHERE s.stok <= :threshold", Stok.class);
        query.setParameter("threshold", threshold);
        return query.getResultList();
    }
    
    public List<Stok> findByNamaContaining(String nama) {
        TypedQuery<Stok> query = entityManager.createQuery(
            "SELECT s FROM Stok s WHERE LOWER(s.nama) LIKE LOWER(:nama)", Stok.class);
        query.setParameter("nama", "%" + nama + "%");
        return query.getResultList();
    }
    
    public void updateStok(String kode, int newStok) {
        EntityManager em = getEntityManager();
        try {
            em.getTransaction().begin();
            
            // Update tabel stok
            Stok stok = em.find(Stok.class, kode);
            if (stok != null) {
                stok.setStok(newStok);
                // Update status based on stock level
                if (newStok <= 5) {
                    stok.setStatus("Kritis");
                } else if (newStok <= 10) {
                    stok.setStatus("Menipis");
                } else {
                    stok.setStatus("Aman");
                }
                em.merge(stok);
            } else {
                // Jika stok belum ada, buat record baru
                // Ambil data barang untuk mendapatkan nama
                var barang = em.createQuery("SELECT b FROM Barang b WHERE b.kode = :kode", com.mycompany.dindukcapil.models.Barang.class)
                    .setParameter("kode", kode)
                    .getResultStream()
                    .findFirst()
                    .orElse(null);
                
                if (barang != null) {
                    stok = new Stok();
                    stok.setKode(kode);
                    stok.setNama(barang.getNama());
                    stok.setStok(newStok);
                    if (newStok <= 5) {
                        stok.setStatus("Kritis");
                    } else if (newStok <= 10) {
                        stok.setStatus("Menipis");
                    } else {
                        stok.setStatus("Aman");
                    }
                    em.persist(stok);
                }
            }
            
            // PENTING: Update juga tabel barang untuk sinkronisasi
            var barang = em.createQuery("SELECT b FROM Barang b WHERE b.kode = :kode", com.mycompany.dindukcapil.models.Barang.class)
                .setParameter("kode", kode)
                .getResultStream()
                .findFirst()
                .orElse(null);
            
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
    
    public Stok findByKode(String kode) {
        return entityManager.find(Stok.class, kode);
    }
}