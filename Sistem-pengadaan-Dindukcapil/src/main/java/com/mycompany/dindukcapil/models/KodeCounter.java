package com.mycompany.dindukcapil.models;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "kode_counter")
public class KodeCounter {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;
    
    @Column(name = "prefix", length = 10, nullable = false, unique = true)
    private String prefix;
    
    @Column(name = "counter", nullable = false)
    private Integer counter;
    
    @Column(name = "format", length = 20, nullable = false)
    private String format;
    
    @Column(name = "deskripsi", length = 100)
    private String deskripsi;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // Default constructor for JPA
    public KodeCounter() {}
    
    // Constructor
    public KodeCounter(String prefix, Integer counter, String format, String deskripsi) {
        this.prefix = prefix;
        this.counter = counter;
        this.format = format;
        this.deskripsi = deskripsi;
        this.updatedAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    
    public String getPrefix() { return prefix; }
    public void setPrefix(String prefix) { this.prefix = prefix; }
    
    public Integer getCounter() { return counter; }
    public void setCounter(Integer counter) { this.counter = counter; }
    
    public String getFormat() { return format; }
    public void setFormat(String format) { this.format = format; }
    
    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    
    // Method to increment counter
    public void incrementCounter() {
        this.counter++;
        this.updatedAt = LocalDateTime.now();
    }
    
    // Method to generate next code
    public String generateNextCode() {
        incrementCounter();
        return String.format(format, prefix, counter);
    }
    
    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    @Override
    public String toString() {
        return "KodeCounter{" +
                "id=" + id +
                ", prefix='" + prefix + '\'' +
                ", counter=" + counter +
                ", format='" + format + '\'' +
                ", deskripsi='" + deskripsi + '\'' +
                ", updatedAt=" + updatedAt +
                '}';
    }
}