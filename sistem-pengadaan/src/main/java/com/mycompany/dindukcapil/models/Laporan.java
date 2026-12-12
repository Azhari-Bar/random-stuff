package com.mycompany.dindukcapil.models;

import jakarta.persistence.*;
import javafx.beans.property.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "laporan")
public class Laporan {
    
    // Enum for Jenis Laporan
    public enum JenisLaporan {
        STOK("stok"),
        PEMBELIAN("pembelian"),
        MUTASI("mutasi"),
        SUPPLIER("supplier");
        
        private final String value;
        
        JenisLaporan(String value) {
            this.value = value;
        }
        
        public String getValue() {
            return value;
        }
        
        @Override
        public String toString() {
            return value;
        }
    }
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "jenis_laporan", nullable = false)
    private JenisLaporan jenisLaporan;
    
    @Column(name = "periode_awal", nullable = false)
    private LocalDate periodeAwal;
    
    @Column(name = "periode_akhir", nullable = false)
    private LocalDate periodeAkhir;
    
    @Column(name = "data_laporan", columnDefinition = "LONGTEXT")
    private String dataLaporan;
    
    @Column(name = "created_by", length = 50, nullable = false)
    private String createdBy;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    // JavaFX Properties (transient)
    @Transient
    private final StringProperty jenisLaporanProperty = new SimpleStringProperty();
    @Transient
    private final StringProperty periodeAwalProperty = new SimpleStringProperty();
    @Transient
    private final StringProperty periodeAkhirProperty = new SimpleStringProperty();
    @Transient
    private final StringProperty createdByProperty = new SimpleStringProperty();
    @Transient
    private final StringProperty createdAtProperty = new SimpleStringProperty();
    
    // Default constructor for JPA
    public Laporan() {}
    
    // Constructor
    public Laporan(JenisLaporan jenisLaporan, LocalDate periodeAwal, LocalDate periodeAkhir, String dataLaporan, String createdBy) {
        this.jenisLaporan = jenisLaporan;
        this.periodeAwal = periodeAwal;
        this.periodeAkhir = periodeAkhir;
        this.dataLaporan = dataLaporan;
        this.createdBy = createdBy;
        this.createdAt = LocalDateTime.now();
        updateProperties();
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public JenisLaporan getJenisLaporan() { return jenisLaporan; }
    public void setJenisLaporan(JenisLaporan jenisLaporan) {
        this.jenisLaporan = jenisLaporan;
        jenisLaporanProperty.set(jenisLaporan != null ? jenisLaporan.getValue() : "");
    }
    
    public LocalDate getPeriodeAwal() { return periodeAwal; }
    public void setPeriodeAwal(LocalDate periodeAwal) {
        this.periodeAwal = periodeAwal;
        periodeAwalProperty.set(periodeAwal != null ? periodeAwal.toString() : "");
    }
    
    public LocalDate getPeriodeAkhir() { return periodeAkhir; }
    public void setPeriodeAkhir(LocalDate periodeAkhir) {
        this.periodeAkhir = periodeAkhir;
        periodeAkhirProperty.set(periodeAkhir != null ? periodeAkhir.toString() : "");
    }
    
    public String getDataLaporan() { return dataLaporan; }
    public void setDataLaporan(String dataLaporan) { this.dataLaporan = dataLaporan; }
    
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
        createdByProperty.set(createdBy);
    }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
        createdAtProperty.set(createdAt != null ? createdAt.toString() : "");
    }
    
    // JavaFX Property getters
    public StringProperty jenisLaporanProperty() { return jenisLaporanProperty; }
    public StringProperty periodeAwalProperty() { return periodeAwalProperty; }
    public StringProperty periodeAkhirProperty() { return periodeAkhirProperty; }
    public StringProperty createdByProperty() { return createdByProperty; }
    public StringProperty createdAtProperty() { return createdAtProperty; }
    
    // Update properties after loading from database
    @PostLoad
    private void updateProperties() {
        jenisLaporanProperty.set(jenisLaporan != null ? jenisLaporan.getValue() : "");
        periodeAwalProperty.set(periodeAwal != null ? periodeAwal.toString() : "");
        periodeAkhirProperty.set(periodeAkhir != null ? periodeAkhir.toString() : "");
        createdByProperty.set(createdBy != null ? createdBy : "");
        createdAtProperty.set(createdAt != null ? createdAt.toString() : "");
    }
    
    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
    }
    
    @Override
    public String toString() {
        return "Laporan{" +
                "id=" + id +
                ", jenisLaporan='" + jenisLaporan + '\'' +
                ", periodeAwal=" + periodeAwal +
                ", periodeAkhir=" + periodeAkhir +
                ", createdBy='" + createdBy + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}