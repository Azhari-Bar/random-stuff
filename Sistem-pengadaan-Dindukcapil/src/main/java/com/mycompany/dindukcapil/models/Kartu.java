
package com.mycompany.dindukcapil.models;

import jakarta.persistence.*;
import javafx.beans.property.*;
import java.time.LocalDate;

@Entity
@Table(name = "kartu")
public class Kartu {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "kode_barang", length = 20)
    private String kodeBarang;
    
    @Column(name = "tanggal", nullable = false)
    private LocalDate tanggal;
    
    @Column(name = "masuk")
    private Integer masuk;
    
    @Column(name = "keluar")
    private Integer keluar;
    
    @Column(name = "saldo", nullable = false)
    private Integer saldo;
    
    @Column(name = "keterangan", length = 255)
    private String keterangan;
    
    // JavaFX Properties (transient)
    @Transient
    private final StringProperty tanggalProperty = new SimpleStringProperty();
    @Transient
    private final StringProperty masukProperty = new SimpleStringProperty();
    @Transient
    private final StringProperty keluarProperty = new SimpleStringProperty();
    @Transient
    private final StringProperty saldoProperty = new SimpleStringProperty();
    @Transient
    private final StringProperty keteranganProperty = new SimpleStringProperty();
    
    // Default constructor for JPA
    public Kartu() {}
    
    // Constructor
    public Kartu(String tanggal, String masuk, String keluar, String saldo) {
        this.tanggal = LocalDate.parse(tanggal);
        this.masuk = masuk.equals("-") ? null : Integer.parseInt(masuk);
        this.keluar = keluar.equals("-") ? null : Integer.parseInt(keluar);
        this.saldo = Integer.parseInt(saldo);
        updateProperties();
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getKodeBarang() { return kodeBarang; }
    public void setKodeBarang(String kodeBarang) { this.kodeBarang = kodeBarang; }
    
    public LocalDate getTanggal() { return tanggal; }
    public void setTanggal(LocalDate tanggal) { 
        this.tanggal = tanggal; 
        tanggalProperty.set(tanggal.toString());
    }
    
    public Integer getMasuk() { return masuk; }
    public void setMasuk(Integer masuk) { 
        this.masuk = masuk; 
        masukProperty.set(masuk != null ? masuk.toString() : "-");
    }
    
    public Integer getKeluar() { return keluar; }
    public void setKeluar(Integer keluar) { 
        this.keluar = keluar; 
        keluarProperty.set(keluar != null ? keluar.toString() : "-");
    }
    
    public Integer getSaldo() { return saldo; }
    public void setSaldo(Integer saldo) { 
        this.saldo = saldo; 
        saldoProperty.set(saldo.toString());
    }
    
    public String getKeterangan() { return keterangan; }
    public void setKeterangan(String keterangan) { 
        this.keterangan = keterangan; 
        keteranganProperty.set(keterangan != null ? keterangan : "");
    }
    
    // JavaFX Property getters
    public StringProperty tanggalProperty() { return tanggalProperty; }
    public StringProperty masukProperty() { return masukProperty; }
    public StringProperty keluarProperty() { return keluarProperty; }
    public StringProperty saldoProperty() { return saldoProperty; }
    public StringProperty keteranganProperty() { return keteranganProperty; }
    
    // Update properties after loading from database
    @PostLoad
    private void updateProperties() {
        tanggalProperty.set(tanggal != null ? tanggal.toString() : "");
        masukProperty.set(masuk != null ? masuk.toString() : "-");
        keluarProperty.set(keluar != null ? keluar.toString() : "-");
        saldoProperty.set(saldo != null ? saldo.toString() : "0");
        keteranganProperty.set(keterangan != null ? keterangan : "");
    }
}
