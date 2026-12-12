
package com.mycompany.dindukcapil.models;

import jakarta.persistence.*;
import javafx.beans.property.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "po")
public class PO {
    @Id
    @Column(name = "no", length = 20)
    private String no;
    
    @Column(name = "tanggal", nullable = false)
    private LocalDate tanggal;
    
    @Column(name = "supplier", length = 20)
    private String supplier;
    
    @Column(name = "kategori", length = 50)
    private String kategori;
    
    @Column(name = "total", precision = 15, scale = 2)
    private BigDecimal total;
    
    @Column(name = "status", length = 20)
    private String status;
    
    @Column(name = "alamat_pengiriman", length = 255)
    private String alamatPengiriman;
    
    @Column(name = "created_by")
    private Integer createdBy;
    
    @Column(name = "approved_by")
    private Integer approvedBy;
    
    @Column(name = "approved_at")
    private LocalDateTime approvedAt;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // JavaFX Properties (transient)
    @Transient
    private final StringProperty noProperty = new SimpleStringProperty();
    @Transient
    private final StringProperty tanggalProperty = new SimpleStringProperty();
    @Transient
    private final StringProperty supplierProperty = new SimpleStringProperty();
    @Transient
    private final StringProperty kategoriProperty = new SimpleStringProperty();
    @Transient
    private final StringProperty totalProperty = new SimpleStringProperty();
    @Transient
    private final StringProperty statusProperty = new SimpleStringProperty();
    @Transient
    private final StringProperty alamatPengirimanProperty = new SimpleStringProperty();
    @Transient
    private final StringProperty createdByProperty = new SimpleStringProperty();
    @Transient
    private final StringProperty approvedByProperty = new SimpleStringProperty();
    
    // Default constructor for JPA
    public PO() {
        // Initialize properties with empty values
        initializeProperties();
        updateProperties();
    }
    
    // Constructor
    public PO(String no, String tanggal, String supplier, String kategori, String total, String status) {
        this.no = no;
        this.tanggal = LocalDate.parse(tanggal);
        this.supplier = supplier;
        this.kategori = kategori;
        // Parse currency string by removing 'Rp' prefix and dots
        String cleanTotal = total.replaceAll("Rp\\s*", "").replaceAll("\\.", "").trim();
        this.total = new BigDecimal(cleanTotal);
        this.status = status;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        updateProperties();
    }
    
    public PO(String no, LocalDate tanggal, String supplier, String kategori, BigDecimal total, String status, String alamatPengiriman, Integer createdBy) {
        this.no = no;
        this.tanggal = tanggal;
        this.supplier = supplier;
        this.kategori = kategori;
        this.total = total;
        this.status = status;
        this.alamatPengiriman = alamatPengiriman;
        this.createdBy = createdBy;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        initializeProperties();
        updateProperties();
    }
    
    // Getters and Setters
    public String getNo() { return no; }
    public void setNo(String no) { 
        this.no = no; 
        noProperty.set(no);
    }
    
    public LocalDate getTanggal() { return tanggal; }
    public void setTanggal(LocalDate tanggal) { 
        this.tanggal = tanggal; 
        tanggalProperty.set(tanggal.toString());
    }
    
    public String getSupplier() { return supplier; }
    public void setSupplier(String supplier) { 
        this.supplier = supplier; 
        supplierProperty.set(supplier);
    }
    
    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { 
        this.kategori = kategori; 
        kategoriProperty.set(kategori);
    }
    
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { 
        this.total = total; 
        // Format with currency and thousands separator
        totalProperty.set(String.format("Rp %,.0f", total.doubleValue()));
    }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { 
        this.status = status; 
        statusProperty.set(status);
    }
    
    public String getAlamatPengiriman() { return alamatPengiriman; }
    public void setAlamatPengiriman(String alamatPengiriman) {
        this.alamatPengiriman = alamatPengiriman;
        alamatPengirimanProperty.set(alamatPengiriman);
    }
    
    public Integer getCreatedBy() { return createdBy; }
    public void setCreatedBy(Integer createdBy) {
        this.createdBy = createdBy;
        createdByProperty.set(createdBy != null ? createdBy.toString() : "");
    }
    
    public Integer getApprovedBy() { return approvedBy; }
    public void setApprovedBy(Integer approvedBy) {
        this.approvedBy = approvedBy;
        approvedByProperty.set(approvedBy != null ? approvedBy.toString() : "");
    }
    
    public LocalDateTime getApprovedAt() { return approvedAt; }
    public void setApprovedAt(LocalDateTime approvedAt) { this.approvedAt = approvedAt; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    
    // JavaFX Property getters
    public StringProperty noProperty() { return noProperty; }
    public StringProperty getNoPO() { return noProperty; } // Alias for TableView binding
    public StringProperty tanggalProperty() { return tanggalProperty; }
    public StringProperty supplierProperty() { return supplierProperty; }
    public StringProperty kategoriProperty() { return kategoriProperty; }
    public StringProperty totalProperty() { return totalProperty; }
    public StringProperty statusProperty() { return statusProperty; }
    public StringProperty alamatPengirimanProperty() { return alamatPengirimanProperty; }
    public StringProperty createdByProperty() { return createdByProperty; }
    public StringProperty approvedByProperty() { return approvedByProperty; }
    
    // Initialize properties (called in constructors)
    private void initializeProperties() {
        if (noProperty == null) {
            // Properties are already initialized as final fields
            return;
        }
    }
    
    // Update properties after loading from database or after persist
    @PostLoad
    @PostPersist
    @PostUpdate
    private void updateProperties() {
        noProperty.set(no != null ? no : "");
        tanggalProperty.set(tanggal != null ? tanggal.toString() : "");
        supplierProperty.set(supplier != null ? supplier : "");
        kategoriProperty.set(kategori != null ? kategori : "");
        // Format total with currency and thousands separator
        totalProperty.set(total != null ? String.format("Rp %,.0f", total.doubleValue()) : "Rp 0");
        statusProperty.set(status != null ? status : "");
        alamatPengirimanProperty.set(alamatPengiriman != null ? alamatPengiriman : "");
        createdByProperty.set(createdBy != null ? createdBy.toString() : "");
        approvedByProperty.set(approvedBy != null ? approvedBy.toString() : "");
    }
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        updateProperties(); // Update JavaFX properties before persist
    }
    
    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
        updateProperties(); // Update JavaFX properties before update
    }
    
    // Method to approve PO
    public void approve(Integer approvedBy) {
        this.status = "Approved";
        this.approvedBy = approvedBy;
        this.approvedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        updateProperties();
    }
    
    @Override
    public String toString() {
        return "PO{" +
                "no='" + no + '\'' +
                ", tanggal=" + tanggal +
                ", supplier='" + supplier + '\'' +
                ", kategori='" + kategori + '\'' +
                ", total=" + total +
                ", status='" + status + '\'' +
                ", alamatPengiriman='" + alamatPengiriman + '\'' +
                '}';
    }
}
