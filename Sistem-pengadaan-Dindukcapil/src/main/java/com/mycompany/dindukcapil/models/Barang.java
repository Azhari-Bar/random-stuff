package com.mycompany.dindukcapil.models;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

@Entity
@Table(name = "barang")
public class Barang {

    // ===================== FIELDS =====================
    @Id
    @Column(name = "kode", length = 20)
    private String kode;

    @Column(name = "nama", nullable = false, length = 100)
    private String nama;

    @Column(name = "kategori", nullable = false, length = 100)
    private String kategori;

    @Column(name = "stok")
    private Integer stok;

    @Column(name = "satuan", length = 50)
    private String satuan;

    @Column(name = "alamat_tujuan", length = 255)
    private String alamatTujuan;

    @Column(name = "spesifikasi", columnDefinition = "TEXT")
    private String spesifikasi;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ===================== ENUM =====================
    public enum Kategori {
        ALAT_LISTRIK("ALAT LISTRIK"),
        ALAT_TULIS_KANTOR("ALAT TULIS KANTOR"),
        KERTAS_DAN_COVER("KERTAS DAN COVER"),
        ALAT_BAHAN_UNTUK_KEG_KANTOR_LAINNYA("ALAT/BAHAN UNTUK KEG. KANTOR LAINNYA"),
        BAHAN_BAKAR_DAN_PELUMAS("BAHAN BAKAR DAN PELUMAS"),
        BELANJA_BAHAN_BANGUNAN_KONTRUKSI("BELANJA BAHAN BANGUNAN & KONTRUKSI"),
        BAHAN_CETAK("BAHAN CETAK"),
        BAHAN_KOMPUTER("BAHAN KOMPUTER"),
        BAHAN_LAINNYA("BAHAN LAINNYA"),
        BENDA_POS("BENDA POS"),
        ISI_TABUNG_GAS("ISI TABUNG GAS"),
        NATURA("NATURA"),
        OBAT("OBAT"),
        PERABOTAN_KANTOR("PERABOTAN KANTOR"),
        PERLENGKAPAN_DINAS("PERLENGKAPAN DINAS"),
        SUKU_CADANG_ALAT_ANGKUT("SUKU CADANG ALAT ANGKUT");

        private final String displayName;

        Kategori(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }

    // ===================== JAVAFX PROPERTIES =====================
    @Transient private final StringProperty kodeProperty = new SimpleStringProperty();
    @Transient private final StringProperty namaProperty = new SimpleStringProperty();
    @Transient private final StringProperty kategoriProperty = new SimpleStringProperty();
    @Transient private final IntegerProperty stokProperty = new SimpleIntegerProperty();
    @Transient private final StringProperty satuanProperty = new SimpleStringProperty();
    @Transient private final StringProperty alamatTujuanProperty = new SimpleStringProperty();
    @Transient private final StringProperty spesifikasiProperty = new SimpleStringProperty();

    // ===================== CONSTRUCTORS =====================
    public Barang() {}

    public Barang(String kode, String nama, String kategori, Integer stok) {
        this.kode = kode;
        this.nama = nama;
        this.kategori = kategori;
        this.stok = stok;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        updateProperties();
    }

    public Barang(String kode, String nama, String kategori, Integer stok, String alamatTujuan, String spesifikasi) {
        this.kode = kode;
        this.nama = nama;
        this.kategori = kategori;
        this.stok = stok;
        this.alamatTujuan = alamatTujuan;
        this.spesifikasi = spesifikasi;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        updateProperties();
    }

    // ===================== GETTERS & SETTERS =====================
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

    public String getKategori() { return kategori; }
    public void setKategori(String kategori) {
        this.kategori = kategori;
        kategoriProperty.set(kategori != null ? kategori : "");
    }

    public Integer getStok() { return stok; }
    public void setStok(Integer stok) {
        this.stok = stok;
        stokProperty.set(stok != null ? stok : 0);
    }

    public String getSatuan() { return satuan; }
    public void setSatuan(String satuan) {
        this.satuan = satuan;
        satuanProperty.set(satuan);
    }

    public String getAlamatTujuan() { return alamatTujuan; }
    public void setAlamatTujuan(String alamatTujuan) {
        this.alamatTujuan = alamatTujuan;
        alamatTujuanProperty.set(alamatTujuan);
    }

    public String getSpesifikasi() { return spesifikasi; }
    public void setSpesifikasi(String spesifikasi) {
        this.spesifikasi = spesifikasi;
        spesifikasiProperty.set(spesifikasi);
    }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    // ===================== PROPERTY GETTERS =====================
    public StringProperty kodeProperty() { return kodeProperty; }
    public StringProperty namaProperty() { return namaProperty; }
    public StringProperty kategoriProperty() { return kategoriProperty; }
    public IntegerProperty stokProperty() { return stokProperty; }
    public StringProperty satuanProperty() { return satuanProperty; }
    public StringProperty alamatTujuanProperty() { return alamatTujuanProperty; }
    public StringProperty spesifikasiProperty() { return spesifikasiProperty; }

    // ===================== JPA CALLBACKS =====================
    @PostLoad
    private void updateProperties() {
        kodeProperty.set(kode != null ? kode : "");
        namaProperty.set(nama != null ? nama : "");
        kategoriProperty.set(kategori != null ? kategori : "");
        stokProperty.set(stok != null ? stok : 0);
        satuanProperty.set(satuan != null ? satuan : "");
        alamatTujuanProperty.set(alamatTujuan != null ? alamatTujuan : "");
        spesifikasiProperty.set(spesifikasi != null ? spesifikasi : "");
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

    // ===================== TO STRING =====================
    @Override
    public String toString() {
        return "Barang{" +
                "kode='" + kode + '\'' +
                ", nama='" + nama + '\'' +
                ", kategori='" + kategori + '\'' +
                ", stok=" + stok +
                ", satuan='" + satuan + '\'' +
                ", alamatTujuan='" + alamatTujuan + '\'' +
                ", spesifikasi='" + spesifikasi + '\'' +
                '}';
    }
}
