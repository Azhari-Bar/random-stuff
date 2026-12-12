package com.mycompany.dindukcapil.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.TypedQuery;
import java.util.List;

public abstract class BaseDAO<T> {
    protected final EntityManager entityManager;
    private final Class<T> entityClass;
    private static EntityManagerFactory staticEmf;
    
    // Constructor with EntityManager injection
    public BaseDAO(EntityManager entityManager, Class<T> entityClass) {
        this.entityManager = entityManager;
        this.entityClass = entityClass;
    }
    
    // Method to set the static EMF after DatabaseManager is initialized
    public static void setEntityManagerFactory(EntityManagerFactory emf) {
        staticEmf = emf;
    }
    
    protected EntityManager getEntityManager() {
        // After initialization, create fresh EntityManager from static EMF
        if (staticEmf != null) {
            return staticEmf.createEntityManager();
        }
        // During initialization, use the injected EntityManager
        if (entityManager != null && entityManager.isOpen()) {
            return entityManager;
        }
        // This should not happen in normal operation
        throw new RuntimeException("No EntityManager available - DatabaseManager not properly initialized");
    }
    
    public T save(T entity) {
        EntityManager em = getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(entity);
            em.getTransaction().commit();
            return entity;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Error saving entity", e);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
    
    public void update(T entity) {
        EntityManager em = getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(entity);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Error updating entity", e);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    public void delete(Object id) {
        EntityManager em = getEntityManager();
        try {
            em.getTransaction().begin();
            T entity = em.find(entityClass, id);
            if (entity != null) {
                em.remove(entity);
            }
            em.getTransaction().commit();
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
    
    public T findById(Object id) {
        EntityManager em = getEntityManager();
        try {
            return em.find(entityClass, id);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
    
    public List<T> findAll() {
        EntityManager em = getEntityManager();
        try {
            TypedQuery<T> query = em.createQuery(
                "SELECT e FROM " + entityClass.getSimpleName() + " e", entityClass);
            return query.getResultList();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
    
    public T findByKode(String kode) {
        EntityManager em = getEntityManager();
        try {
            return em.find(entityClass, kode);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
}