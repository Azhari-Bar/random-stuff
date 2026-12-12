package com.mycompany.dindukcapil.models;

import jakarta.persistence.*;
import javafx.beans.property.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "histori_aktivitas")
public class HistoriAktivitas {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id", length = 50, nullable = false)
    private String userId;
    
    @Column(name = "aktivitas", length = 100, nullable = false)
    private String aktivitas;
    
    @Column(name = "detail", columnDefinition = "TEXT")
    private String detail;
    
    @Column(name = "tabel_terkait", length = 50)
    private String tabelTerkait;
    
    @Column(name = "id_record", length = 50)
    private String idRecord;
    
    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;
    
    // JavaFX Properties (transient)
    @Transient
    private final StringProperty userIdProperty = new SimpleStringProperty();
    @Transient
    private final StringProperty aktivitasProperty = new SimpleStringProperty();
    @Transient
    private final StringProperty detailProperty = new SimpleStringProperty();
    @Transient
    private final StringProperty tabelTerkaitProperty = new SimpleStringProperty();
    @Transient
    private final StringProperty idRecordProperty = new SimpleStringProperty();
    @Transient
    private final StringProperty timestampProperty = new SimpleStringProperty();
    
    // Default constructor for JPA
    public HistoriAktivitas() {}
    
    // Constructor
    public HistoriAktivitas(String userId, String aktivitas, String detail, String tabelTerkait, String idRecord) {
        this.userId = userId;
        this.aktivitas = aktivitas;
        this.detail = detail;
        this.tabelTerkait = tabelTerkait;
        this.idRecord = idRecord;
        this.timestamp = LocalDateTime.now();
        updateProperties();
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getUserId() { return userId; }
    public void setUserId(String userId) {
        this.userId = userId;
        userIdProperty.set(userId);
    }
    
    public String getAktivitas() { return aktivitas; }
    public void setAktivitas(String aktivitas) {
        this.aktivitas = aktivitas;
        aktivitasProperty.set(aktivitas);
    }
    
    public String getDetail() { return detail; }
    public void setDetail(String detail) {
        this.detail = detail;
        detailProperty.set(detail);
    }
    
    public String getTabelTerkait() { return tabelTerkait; }
    public void setTabelTerkait(String tabelTerkait) {
        this.tabelTerkait = tabelTerkait;
        tabelTerkaitProperty.set(tabelTerkait);
    }
    
    public String getIdRecord() { return idRecord; }
    public void setIdRecord(String idRecord) {
        this.idRecord = idRecord;
        idRecordProperty.set(idRecord);
    }
    
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
        timestampProperty.set(timestamp != null ? timestamp.toString() : "");
    }
    
    // JavaFX Property getters
    public StringProperty userIdProperty() { return userIdProperty; }
    public StringProperty aktivitasProperty() { return aktivitasProperty; }
    public StringProperty detailProperty() { return detailProperty; }
    public StringProperty tabelTerkaitProperty() { return tabelTerkaitProperty; }
    public StringProperty idRecordProperty() { return idRecordProperty; }
    public StringProperty timestampProperty() { return timestampProperty; }
    
    // Update properties after loading from database
    @PostLoad
    private void updateProperties() {
        userIdProperty.set(userId != null ? userId : "");
        aktivitasProperty.set(aktivitas != null ? aktivitas : "");
        detailProperty.set(detail != null ? detail : "");
        tabelTerkaitProperty.set(tabelTerkait != null ? tabelTerkait : "");
        idRecordProperty.set(idRecord != null ? idRecord : "");
        timestampProperty.set(timestamp != null ? timestamp.toString() : "");
    }
    
    @PrePersist
    public void onCreate() {
        if (timestamp == null) {
            timestamp = LocalDateTime.now();
        }
    }
    
    @Override
    public String toString() {
        return "HistoriAktivitas{" +
                "id=" + id +
                ", userId='" + userId + '\'' +
                ", aktivitas='" + aktivitas + '\'' +
                ", detail='" + detail + '\'' +
                ", tabelTerkait='" + tabelTerkait + '\'' +
                ", idRecord='" + idRecord + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}