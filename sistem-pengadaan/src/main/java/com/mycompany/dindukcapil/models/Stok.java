
package com.mycompany.dindukcapil.models;

import jakarta.persistence.*;
import javafx.beans.property.*;

@Entity
@Table(name = "stok")
public class Stok {
    @Id
    @Column(name = "kode", length = 20)
    private String kode;
    
    @Column(name = "nama", nullable = false, length = 100)
    private String nama;
    
    @Column(name = "jumlah_stok", nullable = false)
    private Integer stok;
    
    @Column(name = "status", length = 20)
    private String status;
    
    // JavaFX Properties (transient)
    @Transient
    private final StringProperty kodeProperty = new SimpleStringProperty();
    @Transient
    private final StringProperty namaProperty = new SimpleStringProperty();
    @Transient
    private final StringProperty stokProperty = new SimpleStringProperty();
    @Transient
    private final StringProperty statusProperty = new SimpleStringProperty();
    
    // Default constructor for JPA
    public Stok() {}
    
    // Constructor
    public Stok(String kode, String nama, String stok, String status) {
        this.kode = kode;
        this.nama = nama;
        this.stok = Integer.parseInt(stok);
        this.status = status;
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
    
    public Integer getStok() { return stok; }
    public void setStok(Integer stok) { 
        this.stok = stok; 
        stokProperty.set(stok.toString());
    }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { 
        this.status = status; 
        statusProperty.set(status);
    }
    
    // JavaFX Property getters
    public StringProperty kodeProperty() { return kodeProperty; }
    public StringProperty namaProperty() { return namaProperty; }
    public StringProperty stokProperty() { return stokProperty; }
    public StringProperty statusProperty() { return statusProperty; }
    
    // Update properties after loading from database
    @PostLoad
    private void updateProperties() {
        kodeProperty.set(kode);
        namaProperty.set(nama);
        stokProperty.set(stok != null ? stok.toString() : "0");
        statusProperty.set(status);
    }
}
