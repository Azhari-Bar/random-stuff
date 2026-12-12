package com.mycompany.dindukcapil.models;

import jakarta.persistence.*;
import javafx.beans.property.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "po_detail")
public class PODetail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "po_no", length = 20, nullable = false)
    private String poNo;
    
    @Column(name = "kode_barang", length = 20, nullable = false)
    private String kodeBarang;
    
    @Column(name = "nama_barang", length = 100, nullable = false)
    private String namaBarang;
    
    @Column(name = "jumlah", nullable = false)
    private Integer jumlah;
    
    @Column(name = "harga_satuan", precision = 15, scale = 2, nullable = false)
    private BigDecimal hargaSatuan;
    
    @Column(name = "subtotal", precision = 15, scale = 2, nullable = false)
    private BigDecimal subtotal;
    
    @Column(name = "spesifikasi", columnDefinition = "TEXT")
    private String spesifikasi;
    
    @Column(name = "satuan", length = 20)
    private String satuan;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // JavaFX Properties (transient)
    @Transient
    private final StringProperty poNoProperty = new SimpleStringProperty();
    @Transient
    private final StringProperty kodeBarangProperty = new SimpleStringProperty();
    @Transient
    private final StringProperty namaBarangProperty = new SimpleStringProperty();
    @Transient
    private final StringProperty jumlahProperty = new SimpleStringProperty();
    @Transient
    private final StringProperty hargaSatuanProperty = new SimpleStringProperty();
    @Transient
    private final StringProperty subtotalProperty = new SimpleStringProperty();
    @Transient
    private final StringProperty spesifikasiProperty = new SimpleStringProperty();
    @Transient
    private final StringProperty satuanProperty = new SimpleStringProperty();
    
    // Default constructor for JPA
    public PODetail() {}
    
    // Constructor
    public PODetail(String poNo, String kodeBarang, String namaBarang, Integer jumlah, BigDecimal hargaSatuan, String spesifikasi, String satuan) {
        this.poNo = poNo;
        this.kodeBarang = kodeBarang;
        this.namaBarang = namaBarang;
        this.jumlah = jumlah;
        this.hargaSatuan = hargaSatuan;
        this.subtotal = hargaSatuan.multiply(new BigDecimal(jumlah));
        this.spesifikasi = spesifikasi;
        this.satuan = satuan;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        updateProperties();
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getPoNo() { return poNo; }
    public void setPoNo(String poNo) {
        this.poNo = poNo;
        poNoProperty.set(poNo);
    }
    
    public String getKodeBarang() { return kodeBarang; }
    public void setKodeBarang(String kodeBarang) {
        this.kodeBarang = kodeBarang;
        kodeBarangProperty.set(kodeBarang);
    }
    
    public String getNamaBarang() { return namaBarang; }
    public void setNamaBarang(String namaBarang) {
        this.namaBarang = namaBarang;
        namaBarangProperty.set(namaBarang);
    }
    
    public Integer getJumlah() { return jumlah; }
    public void setJumlah(Integer jumlah) {
        this.jumlah = jumlah;
        jumlahProperty.set(jumlah != null ? jumlah.toString() : "0");
        calculateSubtotal();
    }
    
    public BigDecimal getHargaSatuan() { return hargaSatuan; }
    public void setHargaSatuan(BigDecimal hargaSatuan) {
        this.hargaSatuan = hargaSatuan;
        hargaSatuanProperty.set(hargaSatuan != null ? hargaSatuan.toString() : "0");
        calculateSubtotal();
    }
    
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
        subtotalProperty.set(subtotal != null ? subtotal.toString() : "0");
    }
    
    public String getSpesifikasi() { return spesifikasi; }
    public void setSpesifikasi(String spesifikasi) {
        this.spesifikasi = spesifikasi;
        spesifikasiProperty.set(spesifikasi);
    }
    
    public String getSatuan() { return satuan; }
    public void setSatuan(String satuan) {
        this.satuan = satuan;
        satuanProperty.set(satuan);
    }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    
    // JavaFX Property getters
    public StringProperty poNoProperty() { return poNoProperty; }
    public StringProperty kodeBarangProperty() { return kodeBarangProperty; }
    public StringProperty namaBarangProperty() { return namaBarangProperty; }
    public StringProperty jumlahProperty() { return jumlahProperty; }
    public StringProperty hargaSatuanProperty() { return hargaSatuanProperty; }
    public StringProperty subtotalProperty() { return subtotalProperty; }
    public StringProperty spesifikasiProperty() { return spesifikasiProperty; }
    public StringProperty satuanProperty() { return satuanProperty; }
    
    // Helper method to calculate subtotal
    private void calculateSubtotal() {
        if (jumlah != null && hargaSatuan != null) {
            this.subtotal = hargaSatuan.multiply(new BigDecimal(jumlah));
            subtotalProperty.set(subtotal.toString());
        }
    }
    
    // Update properties after loading from database
    @PostLoad
    private void updateProperties() {
        poNoProperty.set(poNo != null ? poNo : "");
        kodeBarangProperty.set(kodeBarang != null ? kodeBarang : "");
        namaBarangProperty.set(namaBarang != null ? namaBarang : "");
        jumlahProperty.set(jumlah != null ? jumlah.toString() : "0");
        hargaSatuanProperty.set(hargaSatuan != null ? hargaSatuan.toString() : "0");
        subtotalProperty.set(subtotal != null ? subtotal.toString() : "0");
        spesifikasiProperty.set(spesifikasi != null ? spesifikasi : "");
        satuanProperty.set(satuan != null ? satuan : "");
    }
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        calculateSubtotal();
    }
    
    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
        calculateSubtotal();
    }
    
    @Override
    public String toString() {
        return "PODetail{" +
                "id=" + id +
                ", poNo='" + poNo + '\'' +
                ", kodeBarang='" + kodeBarang + '\'' +
                ", namaBarang='" + namaBarang + '\'' +
                ", jumlah=" + jumlah +
                ", hargaSatuan=" + hargaSatuan +
                ", subtotal=" + subtotal +
                '}';
    }
}