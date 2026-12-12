package com.mycompany.dindukcapil.models;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "kategori_barang")
public class KategoriBarang {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "nama", nullable = false, unique = true, length = 100)
    private String nama;
    
    @Column(name = "deskripsi", length = 255)
    private String deskripsi;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // Default constructor for JPA
    public KategoriBarang() {}
    
    // Constructor
    public KategoriBarang(String nama, String deskripsi) {
        this.nama = nama;
        this.deskripsi = deskripsi;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getNama() { return nama; }
    public void setNama(String nama) { 
        this.nama = nama;
        this.updatedAt = LocalDateTime.now();
    }
    
    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { 
        this.deskripsi = deskripsi;
        this.updatedAt = LocalDateTime.now();
    }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    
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
        return nama;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        KategoriBarang that = (KategoriBarang) obj;
        return nama != null ? nama.equals(that.nama) : that.nama == null;
    }
    
    @Override
    public int hashCode() {
        return nama != null ? nama.hashCode() : 0;
    }
}