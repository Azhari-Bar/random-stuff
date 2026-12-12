
package com.mycompany.dindukcapil.views;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import com.mycompany.dindukcapil.components.UIHelpers;
import com.mycompany.dindukcapil.models.Barang;
import com.mycompany.dindukcapil.models.Kartu;
import com.mycompany.dindukcapil.models.KartuWithCheckbox;
import com.mycompany.dindukcapil.util.DatabaseManager;
import com.mycompany.dindukcapil.util.ExcelTemplateManager;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

public class PengeluaranView extends BaseView {
    private DatabaseManager dbManager;
    private VBox riwayatContainer;
    private Runnable onTransactionComplete;
    private TableView<KartuWithCheckbox> riwayatTable;
    private ObservableList<KartuWithCheckbox> riwayatData;
    private CheckBox selectAllCheckBox;

    
    public PengeluaranView(){
        this.dbManager = DatabaseManager.getInstance();
        title("Pengeluaran Barang","Keluarkan barang ke unit dan update stok");
        HBox grid = new HBox(12, form(), riwayat());
        root.getChildren().add(grid);
    }
    
    // Method untuk set callback ketika transaksi selesai
    public void setOnTransactionComplete(Runnable callback) {
        this.onTransactionComplete = callback;
    }

    private VBox form(){
        VBox box = UIHelpers.card();
        box.getChildren().add(UIHelpers.h3("Form Pengeluaran Barang"));
        
        var unit = new ComboBox<>(FXCollections.observableArrayList("Pilih Bidang","Bidang Piak","Bidang Pdil","Bidang Pp","Bidang Ps","Bidang Sekertariat","Bidang Tu")); 
        unit.getSelectionModel().select(0);
        
        var kategori = new ComboBox<String>();
        kategori.getItems().add("Pilih Kategori");
        try {
            var kategoriList = dbManager.getKategoriBarangDAO().findAll();
            for (var kat : kategoriList) {
                kategori.getItems().add(kat.getNama());
            }
        } catch (Exception ex) {
            System.err.println("Error loading kategori data: " + ex.getMessage());
        }
        kategori.getSelectionModel().select(0);
        
        var barang = new ComboBox<String>();
        barang.getItems().add("Pilih Barang");
        
        // Load initial barang data
        loadBarangByKategori(barang, null);
        
        // Add listener untuk filter barang berdasarkan kategori
        kategori.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && !newVal.equals("Pilih Kategori")) {
                loadBarangByKategori(barang, newVal);
            } else {
                loadBarangByKategori(barang, null);
            }
        });
        
        var tanggal = new DatePicker();
        tanggal.setValue(LocalDate.now());
        var qty = UIHelpers.numberField();
        var kep = new TextArea();
        
        VBox form = new VBox(10, 
            UIHelpers.label("Bidang Tujuan"), unit, 
            UIHelpers.label("Tanggal Keluar"), tanggal, 
            UIHelpers.label("Kategori"), kategori, 
            UIHelpers.label("Barang"), barang, 
            UIHelpers.label("Jumlah Keluar"), qty, 
            UIHelpers.label("Keperluan"), kep);
            
        var proses = UIHelpers.warnButton("➡  Proses Pengeluaran");
        proses.setOnAction(e -> {
            try {
                // Validasi input
                if (unit.getSelectionModel().getSelectedIndex() == 0) {
                    UIHelpers.error("Error", "Silakan pilih unit tujuan!");
                    return;
                }

                if (tanggal.getValue() == null) {
                    UIHelpers.error("Error", "Silakan pilih tanggal!");
                    return;
                }
                if (qty.getText().trim().isEmpty()) {
                    UIHelpers.error("Error", "Silakan masukkan jumlah!");
                    return;
                }
                
                // Extract kode barang
                String selectedBarang = barang.getSelectionModel().getSelectedItem();
                if (selectedBarang == null || selectedBarang.equals("Pilih Barang")) {
                    UIHelpers.error("Error", "Silakan pilih barang!");
                    return;
                }
                
                String kodeBarang;
                if (selectedBarang.contains(" - ")) {
                    kodeBarang = selectedBarang.split(" - ")[0];
                } else {
                    // Fallback jika format tidak sesuai
                    kodeBarang = selectedBarang.trim();
                }
                int jumlah = Integer.parseInt(qty.getText().trim());
                
                // Check and update stok barang
                Barang barangObj = dbManager.getBarangDAO().findByKode(kodeBarang);
                if (barangObj != null) {
                    if (barangObj.getStok() < jumlah) {
                        UIHelpers.error("Error", "Stok tidak mencukupi!\nStok tersedia: " + barangObj.getStok() + "\nJumlah diminta: " + jumlah);
                        return;
                    }
                    
                    int newStok = barangObj.getStok() - jumlah;
                    barangObj.setStok(newStok);
                    dbManager.getBarangDAO().update(barangObj);
                    
                    // Update stok table as well
                    dbManager.getStokDAO().updateStok(kodeBarang, newStok);
                    
                    // Add kartu record
                    dbManager.getKartuDAO().addKeluarRecord(kodeBarang, tanggal.getValue(), jumlah);
                    
                    // Refresh riwayat display
                    refreshRiwayat();
                    
                    UIHelpers.info("Pengeluaran", "Pengeluaran barang berhasil diproses!\nStok telah diupdate dan kartu barang (keluar) telah dicatat.");
                    
                    // Reset form
                    unit.getSelectionModel().select(0);
                    barang.getSelectionModel().select(0);
                    qty.clear();
                    kep.clear();
                    tanggal.setValue(LocalDate.now());
                    
                    // Refresh barang list to show updated stock while maintaining kategori filter
                    String selectedKategori = kategori.getSelectionModel().getSelectedItem();
                    if (selectedKategori != null && !selectedKategori.equals("Pilih Kategori")) {
                        loadBarangByKategori(barang, selectedKategori);
                    } else {
                        loadBarangByKategori(barang, null);
                    }
                    
                    // Notify parent about transaction completion for real-time updates
                    if (onTransactionComplete != null) {
                        onTransactionComplete.run();
                    }
                } else {
                    UIHelpers.error("Error", "Barang tidak ditemukan!");
                }
            } catch (NumberFormatException ex) {
                UIHelpers.error("Error", "Jumlah harus berupa angka!");
            } catch (Exception ex) {
                UIHelpers.error("Error", "Gagal memproses pengeluaran: " + ex.getMessage());
            }
        });
        
        box.getChildren().addAll(form, proses);
        return box;
    }
    
    private void refreshBarangList(ComboBox<String> barang) {
        try {
            barang.getItems().clear();
            barang.getItems().add("Pilih Barang");
            List<Barang> barangList = dbManager.getBarangDAO().findAll();
            for (Barang brg : barangList) {
                barang.getItems().add(brg.getKode() + " - " + brg.getNama());
            }
            barang.getSelectionModel().select(0);
        } catch (Exception ex) {
            System.err.println("Error refreshing barang data: " + ex.getMessage());
        }
    }
    
    private void loadBarangByKategori(ComboBox<String> barang, String kategori) {
        try {
            barang.getItems().clear();
            barang.getItems().add("Pilih Barang");
            
            List<Barang> barangList;
            if (kategori == null || kategori.equals("Pilih Kategori")) {
                // Load all barang
                barangList = dbManager.getBarangDAO().findAll();
            } else {
                // Filter by kategori
                barangList = dbManager.getBarangDAO().findAll().stream()
                    .filter(brg -> kategori.equals(brg.getKategori()))
                    .collect(Collectors.toList());
            }
            
            for (Barang brg : barangList) {
                barang.getItems().add(brg.getKode() + " - " + brg.getNama());
            }
            barang.getSelectionModel().select(0);
        } catch (Exception ex) {
            System.err.println("Error loading barang data by kategori: " + ex.getMessage());
        }
    }

    private VBox riwayat(){
        VBox box = UIHelpers.card();
        
        // Header with title and export button
        HBox header = new HBox(10);
        header.getChildren().add(UIHelpers.h3("Riwayat Pengeluaran"));
        header.getChildren().add(UIHelpers.spacer());
        
        // Select All checkbox
        selectAllCheckBox = new CheckBox("Pilih Semua");
        selectAllCheckBox.setOnAction(e -> {
            boolean selectAll = selectAllCheckBox.isSelected();
            for (KartuWithCheckbox item : riwayatData) {
                item.setSelected(selectAll);
            }
            refreshRiwayatCards();
        });
        
        Button exportBtn = UIHelpers.primaryButton("Export Excel");
        exportBtn.setOnAction(e -> exportPengeluaranToExcel());
        
        HBox controls = new HBox(10, selectAllCheckBox, UIHelpers.spacer(), exportBtn);
        header.getChildren().add(controls);
        
        box.getChildren().add(header);
        
        // Initialize data
        riwayatData = FXCollections.observableArrayList();
        
        // Create container for cards
        riwayatContainer = new VBox(8);
        riwayatContainer.setPadding(new Insets(8));
        
        // Create scroll pane for cards
        ScrollPane scrollPane = new ScrollPane(riwayatContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(400);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        
        refreshRiwayat();
        
        box.getChildren().add(scrollPane);
        return box;
    }
    
    private void refreshRiwayat() {
        riwayatData.clear();
        
        try {
            // Load kartu data for outgoing items (keluar > 0)
            List<Kartu> kartuList = dbManager.getKartuDAO().findAll();
            
            for (Kartu kartu : kartuList) {
                if (kartu.getKeluar() != null && kartu.getKeluar() > 0) { // Only show outgoing records
                    // Get barang name from kode
                    Barang barang = dbManager.getBarangDAO().findByKode(kartu.getKodeBarang());
                    String namaBarang = barang != null ? barang.getNama() : "Barang tidak ditemukan";
                    String satuan = (barang != null && barang.getSatuan() != null) ? barang.getSatuan() : "pcs";

                    riwayatData.add(new KartuWithCheckbox(kartu, namaBarang, satuan));
                }
            }
            
            // Reset select all checkbox
            if (selectAllCheckBox != null) {
                selectAllCheckBox.setSelected(false);
            }
            
            // Refresh card display
            refreshRiwayatCards();
            
        } catch (Exception ex) {
            System.err.println("Error loading riwayat pengeluaran: " + ex.getMessage());
        }
    }
    
    private void refreshRiwayatCards() {
        if (riwayatContainer == null) return;
        
        riwayatContainer.getChildren().clear();
        
        for (KartuWithCheckbox item : riwayatData) {
            VBox card = createRiwayatCard(item);
            riwayatContainer.getChildren().add(card);
        }
    }
    
    private VBox createRiwayatCard(KartuWithCheckbox item) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(12));
        card.setBackground(new Background(new BackgroundFill(Color.WHITE, new CornerRadii(8), Insets.EMPTY)));
        card.setBorder(new Border(new BorderStroke(Color.rgb(229,231,235), BorderStrokeStyle.SOLID, new CornerRadii(8), new BorderWidths(1))));
        
        // Header with checkbox and date
        HBox header = new HBox(8);
        header.setAlignment(Pos.CENTER_LEFT);
        
        CheckBox checkbox = new CheckBox();
        checkbox.setSelected(item.isSelected());
        checkbox.setOnAction(e -> {
            item.setSelected(checkbox.isSelected());
            updateSelectAllCheckbox();
        });
        
        Label dateLabel = new Label(item.getTanggalFormatted());
        dateLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #6B7280; -fx-font-weight: 500;");
        
        Label statusLabel = new Label("Keluar");
        statusLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #DC2626; -fx-background-color: #FEE2E2; -fx-padding: 2 8 2 8; -fx-background-radius: 12;");
        
        // Delete button
        Button deleteBtn = new Button("Hapus");
        deleteBtn.setStyle("-fx-font-size: 12px; -fx-background-color: transparent; -fx-text-fill: #DC2626; -fx-border-color: transparent; -fx-underline: false; -fx-padding: 4 8 4 8;");
        deleteBtn.setOnMouseEntered(e -> deleteBtn.setStyle("-fx-font-size: 12px; -fx-background-color: transparent; -fx-text-fill: #DC2626; -fx-border-color: transparent; -fx-underline: true; -fx-padding: 4 8 4 8;"));
        deleteBtn.setOnMouseExited(e -> deleteBtn.setStyle("-fx-font-size: 12px; -fx-background-color: transparent; -fx-text-fill: #DC2626; -fx-border-color: transparent; -fx-underline: false; -fx-padding: 4 8 4 8;"));
        deleteBtn.setOnAction(e -> showDeletePengeluaranConfirmation(item));
        
        header.getChildren().addAll(checkbox, dateLabel, UIHelpers.spacer(), statusLabel, deleteBtn);
        
        // Main content
        HBox content = new HBox(12);
        content.setAlignment(Pos.CENTER_LEFT);
        
        // Left side - Item info
        VBox itemInfo = new VBox(4);
        
        Label kodeLabel = new Label(item.getKodeBarang());
        kodeLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #6B7280; -fx-font-weight: 500;");
        
        Label namaLabel = new Label(item.getNamaBarang());
        namaLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #111827; -fx-font-weight: 600;");
        
        itemInfo.getChildren().addAll(kodeLabel, namaLabel);
        
        // Right side - Quantity info
        VBox qtyInfo = new VBox(4);
        qtyInfo.setAlignment(Pos.CENTER_RIGHT);
        
        String satuan = item.getSatuan() != null ? item.getSatuan() : "pcs";
        Integer keluar = item.getKartu().getKeluar();
        Label keluarLabel = new Label("Keluar: " + (keluar != null ? keluar : 0) + " " + satuan);
        keluarLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #DC2626; -fx-font-weight: 600;");
        
        Label saldoLabel = new Label("Saldo: " + item.getSaldoFormatted());
        saldoLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #6B7280;");
        
        qtyInfo.getChildren().addAll(keluarLabel, saldoLabel);
        
        content.getChildren().addAll(itemInfo, UIHelpers.spacer(), qtyInfo);
        
        // Keperluan if exists
        if (item.getKeterangan() != null && !item.getKeterangan().trim().isEmpty()) {
            Label keperluanLabel = new Label("Keperluan: " + item.getKeterangan());
            keperluanLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #6B7280; -fx-font-style: italic;");
            card.getChildren().addAll(header, content, keperluanLabel);
        } else {
            card.getChildren().addAll(header, content);
        }
        
        return card;
    }
    
    private void updateSelectAllCheckbox() {
        if (selectAllCheckBox == null) return;
        
        long selectedCount = riwayatData.stream().mapToLong(item -> item.isSelected() ? 1 : 0).sum();
        
        if (selectedCount == 0) {
            selectAllCheckBox.setSelected(false);
            selectAllCheckBox.setIndeterminate(false);
        } else if (selectedCount == riwayatData.size()) {
            selectAllCheckBox.setSelected(true);
            selectAllCheckBox.setIndeterminate(false);
        } else {
            selectAllCheckBox.setSelected(false);
            selectAllCheckBox.setIndeterminate(true);
        }
    }

    private void exportPengeluaranToExcel() {
        try {
            // Get selected items
            List<Kartu> selectedKartu = riwayatData.stream()
                .filter(KartuWithCheckbox::isSelected)
                .map(KartuWithCheckbox::getKartu)
                .collect(Collectors.toList());
            
            if (selectedKartu.isEmpty()) {
                UIHelpers.warning("Peringatan", "Pilih minimal satu item untuk diekspor!");
                return;
            }
            
            ExcelTemplateManager.exportPengeluaranToExcel(selectedKartu, "SELECTED", null);
            UIHelpers.info("Sukses", "Data pengeluaran berhasil diekspor ke Excel!");
        } catch (Exception ex) {
            UIHelpers.error("Error", "Gagal mengekspor data: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
    
    private void showDeletePengeluaranConfirmation(KartuWithCheckbox item) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Konfirmasi Hapus");
        alert.setHeaderText("Hapus Data Pengeluaran");
        alert.setContentText("Apakah Anda yakin ingin menghapus data pengeluaran untuk barang \"" + item.getNamaBarang() + "\" pada tanggal " + item.getTanggalFormatted() + "?");
        
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    // Delete from database
                    dbManager.getKartuDAO().delete(item.getKartu().getId());
                    
                    // Refresh the display
                    refreshRiwayat();
                    
                    // Notify parent about transaction completion for real-time updates
                    if (onTransactionComplete != null) {
                        onTransactionComplete.run();
                    }
                    
                    UIHelpers.info("Sukses", "Data pengeluaran berhasil dihapus!");
                } catch (Exception ex) {
                    UIHelpers.error("Error", "Gagal menghapus data: " + ex.getMessage());
                }
            }
        });
    }
}
