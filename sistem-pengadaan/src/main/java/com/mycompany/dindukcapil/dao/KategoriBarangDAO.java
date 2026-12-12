package com.mycompany.dindukcapil.dao;

import com.mycompany.dindukcapil.models.KategoriBarang;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.Optional;

public class KategoriBarangDAO extends BaseDAO<KategoriBarang> {
    
    public KategoriBarangDAO(EntityManager entityManager) {
        super(entityManager, KategoriBarang.class);
    }
    
    public List<KategoriBarang> findAllOrderByNama() {
        EntityManager em = getEntityManager();
        try {
            TypedQuery<KategoriBarang> query = em.createQuery(
                "SELECT k FROM KategoriBarang k ORDER BY k.nama ASC", KategoriBarang.class);
            return query.getResultList();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
    
    public Optional<KategoriBarang> findByNama(String nama) {
        EntityManager em = getEntityManager();
        try {
            TypedQuery<KategoriBarang> query = em.createQuery(
                "SELECT k FROM KategoriBarang k WHERE k.nama = :nama", KategoriBarang.class);
            query.setParameter("nama", nama);
            List<KategoriBarang> results = query.getResultList();
            return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
    
    public List<KategoriBarang> findByNamaContaining(String nama) {
        EntityManager em = getEntityManager();
        try {
            TypedQuery<KategoriBarang> query = em.createQuery(
                "SELECT k FROM KategoriBarang k WHERE LOWER(k.nama) LIKE LOWER(:nama) ORDER BY k.nama ASC", 
                KategoriBarang.class);
            query.setParameter("nama", "%" + nama + "%");
            return query.getResultList();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
    
    public boolean existsByNama(String nama) {
        EntityManager em = getEntityManager();
        try {
            TypedQuery<Long> query = em.createQuery(
                "SELECT COUNT(k) FROM KategoriBarang k WHERE k.nama = :nama", Long.class);
            query.setParameter("nama", nama);
            return query.getSingleResult() > 0;
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
}