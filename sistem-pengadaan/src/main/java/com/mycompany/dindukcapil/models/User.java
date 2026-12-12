package com.mycompany.dindukcapil.models;

import jakarta.persistence.*;
import javafx.beans.property.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "username", length = 50, nullable = false, unique = true)
    private String username;
    
    @Column(name = "password", nullable = false)
    private String password;
    
    @Column(name = "nama_lengkap", length = 100, nullable = false)
    private String namaLengkap;
    
    @Column(name = "email", length = 100)
    private String email;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private Role role = Role.user;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private Status status = Status.aktif;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // JavaFX Properties (transient)
    @Transient
    private final StringProperty usernameProperty = new SimpleStringProperty();
    @Transient
    private final StringProperty namaLengkapProperty = new SimpleStringProperty();
    @Transient
    private final StringProperty emailProperty = new SimpleStringProperty();
    @Transient
    private final StringProperty roleProperty = new SimpleStringProperty();
    @Transient
    private final StringProperty statusProperty = new SimpleStringProperty();
    
    // Enums
    public enum Role {
        admin, user, operator
    }
    
    public enum Status {
        aktif, nonaktif
    }
    
    // Constructors
    public User() {
        updateProperties();
    }
    
    public User(String username, String password, String namaLengkap, String email, Role role) {
        this.username = username;
        this.password = password;
        this.namaLengkap = namaLengkap;
        this.email = email;
        this.role = role;
        this.status = Status.aktif;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        updateProperties();
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) {
        this.username = username;
        usernameProperty.set(username);
    }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public String getNamaLengkap() { return namaLengkap; }
    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap = namaLengkap;
        namaLengkapProperty.set(namaLengkap);
    }
    
    public String getEmail() { return email; }
    public void setEmail(String email) {
        this.email = email;
        emailProperty.set(email);
    }
    
    public Role getRole() { return role; }
    public void setRole(Role role) {
        this.role = role;
        roleProperty.set(role != null ? role.name() : "");
    }
    
    public Status getStatus() { return status; }
    public void setStatus(Status status) {
        this.status = status;
        statusProperty.set(status != null ? status.name() : "");
    }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    
    // JavaFX Property getters
    public StringProperty usernameProperty() { return usernameProperty; }
    public StringProperty namaLengkapProperty() { return namaLengkapProperty; }
    public StringProperty emailProperty() { return emailProperty; }
    public StringProperty roleProperty() { return roleProperty; }
    public StringProperty statusProperty() { return statusProperty; }
    
    // Update properties after loading from database
    @PostLoad
    private void updateProperties() {
        usernameProperty.set(username != null ? username : "");
        namaLengkapProperty.set(namaLengkap != null ? namaLengkap : "");
        emailProperty.set(email != null ? email : "");
        roleProperty.set(role != null ? role.name() : "");
        statusProperty.set(status != null ? status.name() : "");
    }
    
    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", namaLengkap='" + namaLengkap + '\'' +
                ", email='" + email + '\'' +
                ", role=" + role +
                ", status=" + status +
                '}';
    }
}