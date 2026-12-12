package com.mycompany.dindukcapil.dao;

import com.mycompany.dindukcapil.models.User;
import com.mycompany.dindukcapil.util.DatabaseManager;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.Optional;

public class UserDAO {
    private EntityManager entityManager;
    
    public UserDAO(EntityManager entityManager) {
        this.entityManager = entityManager;
    }
    
    public void save(User user) {
        EntityManager em = DatabaseManager.getInstance().getEntityManager();
        try {
            em.getTransaction().begin();
            if (user.getId() == null) {
                em.persist(user);
            } else {
                em.merge(user);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Error saving user: " + e.getMessage(), e);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
    
    public Optional<User> findById(Long id) {
        EntityManager em = DatabaseManager.getInstance().getEntityManager();
        try {
            User user = em.find(User.class, id);
            return Optional.ofNullable(user);
        } catch (Exception e) {
            throw new RuntimeException("Error finding user by id: " + e.getMessage(), e);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
    
    public Optional<User> findByUsername(String username) {
        EntityManager em = DatabaseManager.getInstance().getEntityManager();
        try {
            TypedQuery<User> query = em.createQuery(
                "SELECT u FROM User u WHERE u.username = :username", User.class);
            query.setParameter("username", username);
            User user = query.getSingleResult();
            return Optional.of(user);
        } catch (NoResultException e) {
            return Optional.empty();
        } catch (Exception e) {
            throw new RuntimeException("Error finding user by username: " + e.getMessage(), e);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
    
    public List<User> findAll() {
        EntityManager em = DatabaseManager.getInstance().getEntityManager();
        try {
            TypedQuery<User> query = em.createQuery(
                "SELECT u FROM User u ORDER BY u.namaLengkap", User.class);
            return query.getResultList();
        } catch (Exception e) {
            throw new RuntimeException("Error finding all users: " + e.getMessage(), e);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
    
    public List<User> findByRole(User.Role role) {
        try {
            TypedQuery<User> query = entityManager.createQuery(
                "SELECT u FROM User u WHERE u.role = :role ORDER BY u.namaLengkap", User.class);
            query.setParameter("role", role);
            return query.getResultList();
        } catch (Exception e) {
            throw new RuntimeException("Error finding users by role: " + e.getMessage(), e);
        }
    }
    
    public List<User> findByStatus(User.Status status) {
        try {
            TypedQuery<User> query = entityManager.createQuery(
                "SELECT u FROM User u WHERE u.status = :status ORDER BY u.namaLengkap", User.class);
            query.setParameter("status", status);
            return query.getResultList();
        } catch (Exception e) {
            throw new RuntimeException("Error finding users by status: " + e.getMessage(), e);
        }
    }
    
    public void delete(User user) {
        try {
            entityManager.getTransaction().begin();
            if (entityManager.contains(user)) {
                entityManager.remove(user);
            } else {
                entityManager.remove(entityManager.merge(user));
            }
            entityManager.getTransaction().commit();
        } catch (Exception e) {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            throw new RuntimeException("Error deleting user: " + e.getMessage(), e);
        }
    }
    
    public void deleteById(Long id) {
        try {
            entityManager.getTransaction().begin();
            User user = entityManager.find(User.class, id);
            if (user != null) {
                entityManager.remove(user);
            }
            entityManager.getTransaction().commit();
        } catch (Exception e) {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            throw new RuntimeException("Error deleting user by id: " + e.getMessage(), e);
        }
    }
    
    public long count() {
        try {
            TypedQuery<Long> query = entityManager.createQuery(
                "SELECT COUNT(u) FROM User u", Long.class);
            return query.getSingleResult();
        } catch (Exception e) {
            throw new RuntimeException("Error counting users: " + e.getMessage(), e);
        }
    }
    
    public boolean existsByUsername(String username) {
        try {
            TypedQuery<Long> query = entityManager.createQuery(
                "SELECT COUNT(u) FROM User u WHERE u.username = :username", Long.class);
            query.setParameter("username", username);
            return query.getSingleResult() > 0;
        } catch (Exception e) {
            throw new RuntimeException("Error checking if username exists: " + e.getMessage(), e);
        }
    }
    
    public boolean existsByEmail(String email) {
        try {
            TypedQuery<Long> query = entityManager.createQuery(
                "SELECT COUNT(u) FROM User u WHERE u.email = :email", Long.class);
            query.setParameter("email", email);
            return query.getSingleResult() > 0;
        } catch (Exception e) {
            throw new RuntimeException("Error checking if email exists: " + e.getMessage(), e);
        }
    }
}