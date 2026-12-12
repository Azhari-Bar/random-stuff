
package com.mycompany.dindukcapil.models;

import jakarta.persistence.*;
import javafx.beans.property.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "supplier")
public class Supplier {
    @Id
    @Column(name = "kode", length = 20)
    private String kode;
    
    @Column(name = "nama", nullable = false, length = 100)
    private String nama;
    
    @Column(name = "kontak", length = 100)
    private String kontak;
    
    @Column(name = "alamat", length = 255)
    private String alamat;
    
    @Column(name = "email", length = 100)
    private String email;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // JavaFX Properties (transient)
    @Transient
    private final StringProperty kodeProperty = new SimpleStringProperty();
    @Transient
    private final StringProperty namaProperty = new SimpleStringProperty();
    @Transient
    private final StringProperty kontakProperty = new SimpleStringProperty();
    @Transient
    private final StringProperty alamatProperty = new SimpleStringProperty();
    @Transient
    private final StringProperty emailProperty = new SimpleStringProperty();
    
    // Default constructor for JPA
    public Supplier() {}
    
    // Constructor
    public Supplier(String kode, String nama, String kontak) {
        this.kode = kode;
        this.nama = nama;
        this.kontak = kontak;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        updateProperties();
    }
    
    public Supplier(String kode, String nama, String kontak, String alamat, String email) {
        this.kode = kode;
        this.nama = nama;
        this.kontak = kontak;
        this.alamat = alamat;
        this.email = email;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        updateProperties();
    }
    
    // Getters and Setters
    public String getKode() { return kode; }
    public void setKode(String kode) { 
        this.kode = kode; 
        kodeProperty.set(kode);
    }
    
    public String getNama() { return nama; }
    public void setNama(String nama) { 
        this.nama = nama; 
        namaProperty.set(nama);
    }
    
    public String getKontak() { return kontak; }
    public void setKontak(String kontak) { 
        this.kontak = kontak; 
        kontakProperty.set(kontak);
    }
    
    public String getAlamat() { return alamat; }
    public void setAlamat(String alamat) {
        this.alamat = alamat;
        alamatProperty.set(alamat);
    }
    
    public String getEmail() { return email; }
    public void setEmail(String email) {
        this.email = email;
        emailProperty.set(email);
    }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    
    // JavaFX Property getters
    public StringProperty kodeProperty() { return kodeProperty; }
    public StringProperty namaProperty() { return namaProperty; }
    public StringProperty kontakProperty() { return kontakProperty; }
    public StringProperty alamatProperty() { return alamatProperty; }
    public StringProperty emailProperty() { return emailProperty; }
    
    // Update properties after loading from database
    @PostLoad
    private void updateProperties() {
        kodeProperty.set(kode != null ? kode : "");
        namaProperty.set(nama != null ? nama : "");
        kontakProperty.set(kontak != null ? kontak : "");
        alamatProperty.set(alamat != null ? alamat : "");
        emailProperty.set(email != null ? email : "");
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
        return "Supplier{" +
                "kode='" + kode + '\'' +
                ", nama='" + nama + '\'' +
                ", kontak='" + kontak + '\'' +
                ", alamat='" + alamat + '\'' +
                ", email='" + email + '\'' +
                '}';
    }
}
