package com.mycompany.dindukcapil.service;

import com.mycompany.dindukcapil.dao.UserDAO;
import com.mycompany.dindukcapil.models.User;
import com.mycompany.dindukcapil.util.DatabaseManager;
import org.mindrot.jbcrypt.BCrypt;

import java.util.Optional;

public class AuthService {
    private static AuthService instance;
    private UserDAO userDAO;
    private User currentUser;
    
    private AuthService() {
        this.userDAO = DatabaseManager.getInstance().getUserDAO();
    }
    
    public static AuthService getInstance() {
        if (instance == null) {
            instance = new AuthService();
        }
        return instance;
    }
    
    /**
     * Melakukan autentikasi user dengan username dan password
     * @param username Username yang dimasukkan
     * @param password Password yang dimasukkan
     * @return true jika login berhasil, false jika gagal
     */
    public boolean login(String username, String password) {
        try {
            System.out.println("=== DEBUG LOGIN ===");
            System.out.println("Attempting login for username: " + username);
            
            // Validasi input
            if (username == null || username.trim().isEmpty() || 
                password == null || password.trim().isEmpty()) {
                System.out.println("Login failed: Empty username or password");
                return false;
            }
            
            // Cari user berdasarkan username
            Optional<User> userOpt = userDAO.findByUsername(username.trim());
            System.out.println("User found in database: " + userOpt.isPresent());
            
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                System.out.println("Found user: " + user.getUsername() + ", Status: " + user.getStatus());
                System.out.println("Stored password: " + user.getPassword());
                System.out.println("Input password: " + password);
                
                // Periksa status user
                if (user.getStatus() != User.Status.aktif) {
                    System.out.println("Login failed: User status is not active");
                    return false;
                }
                
                // Verifikasi password
                boolean passwordMatch = verifyPassword(password, user.getPassword());
                System.out.println("Password verification result: " + passwordMatch);
                
                if (passwordMatch) {
                    this.currentUser = user;
                    System.out.println("Login berhasil untuk user: " + user.getUsername() + " (" + user.getRole() + ")");
                    return true;
                } else {
                    System.out.println("Login failed: Password mismatch");
                }
            } else {
                System.out.println("Login failed: User not found in database");
            }
            
            return false;
        } catch (Exception e) {
            System.err.println("Error saat login: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Melakukan logout user
     */
    public void logout() {
        if (currentUser != null) {
            System.out.println("User " + currentUser.getUsername() + " telah logout");
            this.currentUser = null;
        }
    }
    
    /**
     * Mendapatkan user yang sedang login
     * @return User yang sedang login atau null jika belum login
     */
    public User getCurrentUser() {
        return currentUser;
    }
    
    /**
     * Mengecek apakah user sudah login
     * @return true jika sudah login, false jika belum
     */
    public boolean isLoggedIn() {
        return currentUser != null;
    }
    
    /**
     * Mengecek apakah user memiliki role tertentu
     * @param role Role yang ingin dicek
     * @return true jika user memiliki role tersebut
     */
    public boolean hasRole(User.Role role) {
        return currentUser != null && currentUser.getRole() == role;
    }
    
    /**
     * Mengecek apakah user adalah admin
     * @return true jika user adalah admin
     */
    public boolean isAdmin() {
        return hasRole(User.Role.admin);
    }
    
    /**
     * Verifikasi password menggunakan BCrypt
     * @param plainPassword Password plain text
     * @param hashedPassword Password yang sudah di-hash
     * @return true jika password cocok
     */
    private boolean verifyPassword(String plainPassword, String hashedPassword) {
        try {
            return BCrypt.checkpw(plainPassword, hashedPassword);
        } catch (Exception e) {
            // Fallback untuk password yang tidak di-hash (untuk testing)
            return plainPassword.equals(hashedPassword);
        }
    }
    
    /**
     * Hash password menggunakan BCrypt
     * @param plainPassword Password plain text
     * @return Password yang sudah di-hash
     */
    public static String hashPassword(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt());
    }
}