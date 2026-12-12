
package com.mycompany.dindukcapil.views;

import com.mycompany.dindukcapil.components.UIHelpers;
import com.mycompany.dindukcapil.models.Barang;
import com.mycompany.dindukcapil.models.Kartu;
import com.mycompany.dindukcapil.models.KartuWithCheckbox;
import com.mycompany.dindukcapil.models.PO;
import com.mycompany.dindukcapil.models.PODetail;
import com.mycompany.dindukcapil.util.DatabaseManager;
import com.mycompany.dindukcapil.util.ExcelTemplateManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class PenerimaanView extends BaseView {
    private DatabaseManager dbManager;
    private VBox riwayatContainer;
    private Runnable onTransactionComplete;
    private ComboBox<String> poComboBox;
    private ComboBox<String> barangComboBox;
    private TableView<KartuWithCheckbox> riwayatTable;
    private ObservableList<KartuWithCheckbox> riwayatData;
    private CheckBox selectAllCheckBox;

    
    public PenerimaanView(){
        this.dbManager = DatabaseManager.getInstance();
        title("Penerimaan Barang","Terima barang dan update stok");
        HBox grid = new HBox(12, form(), riwayat());
        root.getChildren().add(grid);
    }
    
    // Method untuk set callback ketika transaksi selesai
    public void setOnTransactionComplete(Runnable callback) {
        this.onTransactionComplete = callback;
    }

    private VBox form(){
        VBox box = UIHelpers.card();
        box.getChildren().add(UIHelpers.h3("Form Penerimaan Barang"));
        
        // Load data from database - hanya PO dengan status Approved
        this.poComboBox = new ComboBox<String>();
        refreshPOList();
        
        var po = this.poComboBox;
        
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
        
        this.barangComboBox = new ComboBox<String>();
        this.barangComboBox.getItems().add("Pilih Barang");
        this.barangComboBox.getSelectionModel().select(0);
        
        var barang = this.barangComboBox;
        
        // Update barang list ketika PO dipilih
        po.setOnAction(e -> {
            barang.getItems().clear();
            barang.getItems().add("Pilih Barang");
            
            String selectedPO = po.getSelectionModel().getSelectedItem();
            if (selectedPO != null && !selectedPO.equals("Pilih PO")) {
                String noPO = selectedPO.split(" - ")[0];
                try {
                    // Ambil detail barang dari PO yang dipilih
                    List<PODetail> poDetails = dbManager.getPoDetailDAO().findByPoNo(noPO);
                    for (PODetail detail : poDetails) {
                        barang.getItems().add(detail.getKodeBarang() + " - " + detail.getNamaBarang());
                    }
                } catch (Exception ex) {
                    System.err.println("Error loading barang from PO: " + ex.getMessage());
                }
            }
            barang.getSelectionModel().select(0);
        });
        
        var tanggal = new DatePicker();
        tanggal.setValue(LocalDate.now());
        var qty = UIHelpers.numberField();
        var ket = new TextArea();
        
        VBox form = new VBox(10, 
            UIHelpers.label("No. PO"), po, 
            UIHelpers.label("Tanggal Terima"), tanggal, 
            UIHelpers.label("Kategori"), kategori, 
            UIHelpers.label("Barang"), barang, 
            UIHelpers.label("Jumlah Diterima"), qty, 
            UIHelpers.label("Keterangan"), ket);
            
        var proses = UIHelpers.successButton("✔  Proses Penerimaan");
        proses.setOnAction(e -> {
            try {
                // Validasi input
                if (tanggal.getValue() == null) {
                    UIHelpers.error("Error", "Silakan pilih tanggal!");
                    return;
                }
                if (qty.getText().trim().isEmpty()) {
                    UIHelpers.error("Error", "Silakan masukkan jumlah!");
                    return;
                }
                
                // Extract nomor PO
                String selectedPO = po.getSelectionModel().getSelectedItem();
                if (selectedPO == null || selectedPO.equals("Pilih PO")) {
                    UIHelpers.error("Error", "Silakan pilih PO!");
                    return;
                }
                
                String noPO = null;
                if (selectedPO.contains(" - ")) {
                    noPO = selectedPO.split(" - ")[0];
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
                
                // Update stok barang
                Barang barangObj = dbManager.getBarangDAO().findByKode(kodeBarang);
                if (barangObj != null) {
                    int newStok = barangObj.getStok() + jumlah;
                    barangObj.setStok(newStok);
                    dbManager.getBarangDAO().update(barangObj);
                    
                    // Update stok table as well
                    dbManager.getStokDAO().updateStok(kodeBarang, newStok);
                    
                    // Add kartu record
                    dbManager.getKartuDAO().addMasukRecord(kodeBarang, tanggal.getValue(), jumlah);
                    
                    // Update status PO menjadi 'Completed' jika ada PO yang dipilih
                    if (noPO != null && !noPO.trim().isEmpty()) {
                        try {
                            dbManager.getPODAO().updateStatus(noPO, "Completed");
                            System.out.println("Status PO " + noPO + " berhasil diupdate menjadi Completed");
                        } catch (Exception ex) {
                            System.err.println("Error updating PO status: " + ex.getMessage());
                        }
                    }
                    
                    // Refresh riwayat display
                    refreshRiwayat();
                    
                    // Refresh PO list untuk real-time updates
                    refreshPOList();
                    
                    // Notify parent about transaction completion for real-time updates
                    if (onTransactionComplete != null) {
                        onTransactionComplete.run();
                    }
                    
                    UIHelpers.info("Penerimaan", "Penerimaan barang berhasil diproses!\nStok telah diupdate dan kartu barang (masuk) telah dicatat.");
                    
                    // Reset form
                    po.getSelectionModel().select(0);
                    barang.getSelectionModel().select(0);
                    qty.clear();
                    ket.clear();
                    tanggal.setValue(LocalDate.now());
                } else {
                    UIHelpers.error("Error", "Barang tidak ditemukan!");
                }
            } catch (NumberFormatException ex) {
                UIHelpers.error("Error", "Jumlah harus berupa angka!");
            } catch (Exception ex) {
                UIHelpers.error("Error", "Gagal memproses penerimaan: " + ex.getMessage());
            }
        });
        
        box.getChildren().addAll(form, proses);
        return box;
    }

    private VBox riwayat(){
        VBox box = UIHelpers.card();
        
        // Header with title and export button
        HBox header = new HBox(10);
        header.getChildren().add(UIHelpers.h3("Riwayat Penerimaan"));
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
        exportBtn.setOnAction(e -> exportPenerimaanToExcel());
        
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
            // Ambil semua kartu
            List<Kartu> riwayatList = dbManager.getKartuDAO().findAll();
    
            for (Kartu kartu : riwayatList) {
                if (kartu.getMasuk() != null && kartu.getMasuk() > 0) {
                    String namaBarang = "Unknown";
                    String satuan = "pcs"; // default fallback
    
                    try {
                        // Ambil data barang dari database
                        Barang barang = dbManager.getBarangDAO().findByKode(kartu.getKodeBarang());
                        if (barang != null) {
                            namaBarang = barang.getNama();
                            if (barang.getSatuan() != null && !barang.getSatuan().isEmpty()) {
                                satuan = barang.getSatuan(); // ✅ ambil satuan dari barang
                            }
                        }
                    } catch (Exception e) {
                        System.err.println("Error getting barang: " + e.getMessage());
                    }
    
                    // ✅ masukkan satuan ke KartuWithCheckbox
                    riwayatData.add(new KartuWithCheckbox(kartu, namaBarang, satuan));
                }
            }
    
            // Reset "Pilih Semua"
            if (selectAllCheckBox != null) {
                selectAllCheckBox.setSelected(false);
            }
    
            // Refresh tampilan kartu
            refreshRiwayatCards();
    
        } catch (Exception ex) {
            System.err.println("Error loading riwayat: " + ex.getMessage());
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
        
        Label statusLabel = new Label("Completed");
        statusLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #059669; -fx-background-color: #D1FAE5; -fx-padding: 2 8 2 8; -fx-background-radius: 12;");
        
        // Delete button
        Button deleteBtn = new Button("Hapus");
         deleteBtn.setStyle("-fx-font-size: 12px; -fx-background-color: transparent; -fx-text-fill: #DC2626; -fx-border-color: transparent; -fx-underline: false; -fx-padding: 4 8 4 8;");
         deleteBtn.setOnMouseEntered(e -> deleteBtn.setStyle("-fx-font-size: 12px; -fx-background-color: transparent; -fx-text-fill: #DC2626; -fx-border-color: transparent; -fx-underline: true; -fx-padding: 4 8 4 8;"));
         deleteBtn.setOnMouseExited(e -> deleteBtn.setStyle("-fx-font-size: 12px; -fx-background-color: transparent; -fx-text-fill: #DC2626; -fx-border-color: transparent; -fx-underline: false; -fx-padding: 4 8 4 8;"));
         deleteBtn.setOnAction(e -> showDeletePenerimaanConfirmation(item));
        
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
        
        String satuan = item.getSatuan();


        

// Buat label dengan satuan yang benar
Label diterimaLabel = new Label("Diterima: " + item.getMasuk() + " " + satuan);
diterimaLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #059669; -fx-font-weight: 600;");
        
        
        Label saldoLabel = new Label("Saldo: " + item.getSaldoFormatted());
        saldoLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #6B7280;");
        
        qtyInfo.getChildren().addAll(diterimaLabel, saldoLabel);
        
        content.getChildren().addAll(itemInfo, UIHelpers.spacer(), qtyInfo);
        
        // Keterangan if exists
        if (item.getKeterangan() != null && !item.getKeterangan().trim().isEmpty()) {
            Label keteranganLabel = new Label("Keterangan: " + item.getKeterangan());
            keteranganLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #6B7280; -fx-font-style: italic;");
            card.getChildren().addAll(header, content, keteranganLabel);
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

    private void exportPenerimaanToExcel() {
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
            
            ExcelTemplateManager.exportPenerimaanToExcel(selectedKartu, "SELECTED", null);
            UIHelpers.info("Sukses", "Data penerimaan berhasil diekspor ke Excel!");
        } catch (Exception ex) {
            UIHelpers.error("Error", "Gagal mengekspor data: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
    
    private void showDeletePenerimaanConfirmation(KartuWithCheckbox item) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Konfirmasi Hapus");
        alert.setHeaderText("Hapus Data Penerimaan");
        alert.setContentText("Apakah Anda yakin ingin menghapus data penerimaan untuk barang \"" + item.getNamaBarang() + "\" pada tanggal " + item.getTanggalFormatted() + "?");
        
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
                    
                    UIHelpers.info("Sukses", "Data penerimaan berhasil dihapus!");
                } catch (Exception ex) {
                    UIHelpers.error("Error", "Gagal menghapus data: " + ex.getMessage());
                }
            }
        });
    }
    

    
    public void refreshPOList() {
        if (poComboBox != null) {
            String selectedItem = poComboBox.getSelectionModel().getSelectedItem();
            poComboBox.getItems().clear();
            poComboBox.getItems().add("Pilih PO");
            
            try {
                var poList = dbManager.getPODAO().findApprovedPOs();
                for (var poItem : poList) {
                    poComboBox.getItems().add(poItem.getNo() + " - " + poItem.getSupplier());
                }
                
                // Restore selection if still available, otherwise select first item
                if (selectedItem != null && poComboBox.getItems().contains(selectedItem)) {
                    poComboBox.getSelectionModel().select(selectedItem);
                } else {
                    poComboBox.getSelectionModel().select(0);
                    // Clear barang list when PO selection is reset
                    if (barangComboBox != null) {
                        barangComboBox.getItems().clear();
                        barangComboBox.getItems().add("Pilih Barang");
                        barangComboBox.getSelectionModel().select(0);
                    }
                }
                
                System.out.println("PO list refreshed. Found " + poList.size() + " approved POs.");
            } catch (Exception ex) {
                System.err.println("Error refreshing PO data: " + ex.getMessage());
            }
        }
    }

}
