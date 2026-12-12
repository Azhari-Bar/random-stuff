package com.mycompany.dindukcapil.models;

import java.time.format.DateTimeFormatter;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class KartuWithCheckbox {
    private final Kartu kartu;
    private final BooleanProperty selected;
    private final StringProperty namaBarang;
    private final StringProperty tanggalFormatted;
    private final StringProperty masukFormatted;
    private final StringProperty saldoFormatted;
    private final StringProperty satuan;   // ✅ tambahan field satuan
    
    // constructor baru: terima namaBarang + satuan
    public KartuWithCheckbox(Kartu kartu, String namaBarang, String satuan) {
        this.kartu = kartu;
        this.selected = new SimpleBooleanProperty(false);
        this.namaBarang = new SimpleStringProperty(namaBarang);
        this.tanggalFormatted = new SimpleStringProperty(
            kartu.getTanggal().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        );
        this.masukFormatted = new SimpleStringProperty(
            kartu.getMasuk() != null ? kartu.getMasuk().toString() : "-"
        );
        this.saldoFormatted = new SimpleStringProperty(
            kartu.getSaldo() != null ? kartu.getSaldo().toString() : "0"
        );
        this.satuan = new SimpleStringProperty(
            satuan != null && !satuan.isEmpty() ? satuan : "pcs" // default kalau null
        );
    }

    // Getter original Kartu object
    public Kartu getKartu() {
        return kartu;
    }

    // Property getters
    public BooleanProperty selectedProperty() { return selected; }
    public boolean isSelected() { return selected.get(); }
    public void setSelected(boolean selected) { this.selected.set(selected); }

    public StringProperty namaBarangProperty() { return namaBarang; }
    public String getNamaBarang() { return namaBarang.get(); }

    public StringProperty tanggalFormattedProperty() { return tanggalFormatted; }
    public String getTanggalFormatted() { return tanggalFormatted.get(); }

    public StringProperty masukFormattedProperty() { return masukFormatted; }
    public String getMasukFormatted() { return masukFormatted.get(); }

    public StringProperty saldoFormattedProperty() { return saldoFormatted; }
    public String getSaldoFormatted() { return saldoFormatted.get(); }

    public String getKodeBarang() { return kartu.getKodeBarang(); }
    public String getKeterangan() { return kartu.getKeterangan() != null ? kartu.getKeterangan() : ""; }
    public Integer getMasuk() { return kartu.getMasuk(); }

    // ✅ getter untuk satuan
    public StringProperty satuanProperty() { return satuan; }
    public String getSatuan() { return satuan.get(); }
    public void setSatuan(String satuan) { this.satuan.set(satuan); }
}
