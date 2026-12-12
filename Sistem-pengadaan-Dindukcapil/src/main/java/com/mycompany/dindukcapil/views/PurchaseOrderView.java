package com.mycompany.dindukcapil.views;

import java.awt.Desktop;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;

import com.mycompany.dindukcapil.components.FormDialogs;
import com.mycompany.dindukcapil.components.UIHelpers;
import com.mycompany.dindukcapil.models.PO;
import com.mycompany.dindukcapil.models.PODetail;
import com.mycompany.dindukcapil.util.DatabaseManager;
import com.mycompany.dindukcapil.util.ExcelTemplateManager;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class PurchaseOrderView extends BaseView {
    private DatabaseManager dbManager;
    private TableView<PO> table;
    private VBox detailView;
    private Runnable onStatusChanged;
    
    public PurchaseOrderView(){
        title("Purchase Order","Buat dan kelola purchase order");
        dbManager = DatabaseManager.getInstance();
        
        VBox card = UIHelpers.card();
        
        // Create table
        table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        
        TableColumn<PO, String> noCol = new TableColumn<>("No PO");
        noCol.setCellValueFactory(new PropertyValueFactory<>("no"));
        
        TableColumn<PO, String> supplierCol = new TableColumn<>("Supplier");
        supplierCol.setCellValueFactory(new PropertyValueFactory<>("supplier"));
        
        TableColumn<PO, String> tanggalCol = new TableColumn<>("Tanggal");
        tanggalCol.setCellValueFactory(new PropertyValueFactory<>("tanggal"));
        
        TableColumn<PO, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        
        table.getColumns().addAll(noCol, supplierCol, tanggalCol, statusCol);
        
        // Buttons
        HBox buttonBox = new HBox(10);
        Button addBtn = UIHelpers.primaryButton("Tambah PO");
        Button deleteBtn = UIHelpers.dangerButton("Hapus");
        
        // Add hover effect for delete button
        deleteBtn.setOnMouseEntered(e -> deleteBtn.setStyle("-fx-background-color: #B91C1C; -fx-text-fill: white; -fx-underline: true; -fx-background-radius: 8; -fx-padding: 10 12 10 12;"));
        deleteBtn.setOnMouseExited(e -> deleteBtn.setStyle("-fx-background-color: #DC2626; -fx-text-fill: white; -fx-underline: false; -fx-background-radius: 8; -fx-padding: 10 12 10 12;"));
        
        buttonBox.getChildren().addAll(addBtn, deleteBtn);
        
        // Detail view
        detailView = new VBox(10);
        detailView.setStyle("-fx-padding: 20; -fx-background-color: white; -fx-border-color: #e5e7eb; -fx-border-width: 1; -fx-border-radius: 8; -fx-background-radius: 8;");
        detailView.setMinHeight(400);
        
        // Add placeholder content
        VBox placeholderBox = new VBox(20);
        placeholderBox.setStyle("-fx-alignment: center;");
        placeholderBox.getChildren().addAll(
            UIHelpers.h3("Detail Purchase Order"),
            UIHelpers.label("Pilih PO dari tabel untuk melihat detail")
        );
        detailView.getChildren().add(placeholderBox);
        
        // Layout
        HBox mainContent = new HBox(20);
        mainContent.setStyle("-fx-padding: 10;");
        
        VBox leftPanel = new VBox(10);
        leftPanel.setStyle("-fx-background-color: white; -fx-border-color: #e5e7eb; -fx-border-width: 1; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 15;");
        leftPanel.getChildren().addAll(buttonBox, table);
        leftPanel.setPrefWidth(600);
        leftPanel.setMinHeight(400);
        
        // Set table styling
        table.setStyle("-fx-background-color: white;");
        table.setPrefHeight(350);
        
        detailView.setPrefWidth(400);
        
        mainContent.getChildren().addAll(leftPanel, detailView);
        card.getChildren().add(mainContent);
        
        root.getChildren().add(card);
        
        // Event handlers
        addBtn.setOnAction(e -> showAddDialog());
        
        deleteBtn.setOnAction(e -> {
            PO selectedPO = table.getSelectionModel().getSelectedItem();
            if (selectedPO != null) {
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("Konfirmasi");
                alert.setHeaderText(null);
                alert.setContentText("Apakah Anda yakin ingin menghapus PO ini?");
                if (alert.showAndWait().get() == ButtonType.OK) {
                    deletePO(selectedPO);
                }
            } else {
                UIHelpers.warning("Peringatan", "Pilih PO yang akan dihapus");
            }
        });
        
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                showPODetail(newSelection);
            } else {
                // Show placeholder when no PO is selected
                showPlaceholder();
            }
        });
        
        loadData();
    }
    
    // Method untuk set callback ketika status PO berubah
    public void setOnStatusChanged(Runnable callback) {
        this.onStatusChanged = callback;
    }
    
    private void loadData() {
        try {
            List<PO> poList = dbManager.getPODAO().findAll();
            System.out.println("Loading PO data: " + poList.size() + " items found");
            table.setItems(FXCollections.observableArrayList(poList));
            
            // If no data, show message
            if (poList.isEmpty()) {
                System.out.println("No PO data found in database");
            }
        } catch (Exception e) {
            System.err.println("Error loading PO data: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void showPlaceholder() {
        detailView.getChildren().clear();
        VBox placeholderBox = new VBox(20);
        placeholderBox.setStyle("-fx-alignment: center;");
        placeholderBox.getChildren().addAll(
            UIHelpers.h3("Detail Purchase Order"),
            UIHelpers.label("Pilih PO dari tabel untuk melihat detail")
        );
        detailView.getChildren().add(placeholderBox);
    }
    
    private void showAddDialog() {
        Optional<PO> newPO = FormDialogs.showBuatPODialog();
        if (newPO.isPresent()) {
            loadData();
            UIHelpers.info("Success", "PO berhasil ditambahkan");
        }
    }

    private void showEditDialog(PO po) {
        Optional<String> newStatus = FormDialogs.showEditStatusDialog(po.getStatus());
        if (newStatus.isPresent()) {
            try {
                System.out.println("Updating PO status from '" + po.getStatus() + "' to '" + newStatus.get() + "'");
                
                // Update status in database using specific updateStatus method
                dbManager.getPODAO().updateStatus(po.getNo(), newStatus.get());
                
                // Refresh table data first
                loadData();
                
                // Find the updated PO from the refreshed data
                PO updatedPO = null;
                for (PO item : table.getItems()) {
                    if (item.getNo().equals(po.getNo())) {
                        updatedPO = item;
                        break;
                    }
                }
                
                // Select and show the updated PO
                if (updatedPO != null) {
                    table.getSelectionModel().select(updatedPO);
                    showPODetail(updatedPO);
                }
                
                UIHelpers.info("Success", "Status PO berhasil diubah menjadi: " + newStatus.get());
                System.out.println("PO status updated successfully: " + po.getNo() + " -> " + newStatus.get());
                
                // Notify other views about status change
                if (onStatusChanged != null) {
                    onStatusChanged.run();
                }
            } catch (Exception e) {
                System.err.println("Error updating PO status: " + e.getMessage());
                e.printStackTrace();
                UIHelpers.error("Error", "Gagal mengubah status PO: " + e.getMessage());
            }
        } else {
            System.out.println("No status change selected");
        }
    }
    
    private void deletePO(PO po) {
        try {
            // Delete PO and its details
            dbManager.getPODAO().delete(po.getNo());
            
            // Check if there are any remaining POs
            List<PO> remainingPOs = dbManager.getPODAO().findAll();
            
            // If no POs remain, reset the counter to 0 so next PO will be PO0001
            if (remainingPOs.isEmpty()) {
                dbManager.getKodeCounterDAO().resetCounter("po", 0);
                System.out.println("All POs deleted. Counter reset to 0. Next PO will be PO0001.");
            }
            
            loadData();
            UIHelpers.info("Success", "PO berhasil dihapus" + 
                (remainingPOs.isEmpty() ? ". Nomor PO direset ke PO0001" : ""));
        } catch (Exception e) {
            System.err.println("Error deleting PO: " + e.getMessage());
            e.printStackTrace();
            UIHelpers.error("Error", "Gagal menghapus PO: " + e.getMessage());
        }
    }
    
    private void showPODetail(PO po) {
        try {
            System.out.println("Showing detail for PO: " + po.getNo());
            detailView.getChildren().clear();
            
            // Header detail
            VBox headerBox = new VBox(5);
            headerBox.setStyle("-fx-padding: 10; -fx-background-color: #f8f9fa; -fx-border-radius: 5;");
            headerBox.getChildren().addAll(
                UIHelpers.h3("Detail Purchase Order"),
                UIHelpers.label("No PO: " + po.getNo()),
                UIHelpers.label("Supplier: " + po.getSupplier()),
                UIHelpers.label("Tanggal: " + po.getTanggal()),
                UIHelpers.label("Status: " + po.getStatus()),
                UIHelpers.label("Kategori: " + (po.getKategori() != null ? po.getKategori() : "-")),
                UIHelpers.label("Alamat Pengiriman: " + (po.getAlamatPengiriman() != null ? po.getAlamatPengiriman() : "-")),
                UIHelpers.label("Total: " + (po.getTotal() != null ? 
                    String.format("Rp %,.0f", po.getTotal().doubleValue()) : "Rp 0"))
            );
            
            // Load PO Details (items)
            List<PODetail> poDetails;
            try {
                poDetails = dbManager.getPoDetailDAO().findByPoNo(po.getNo());
                System.out.println("Found " + poDetails.size() + " PODetail items for PO: " + po.getNo());
            } catch (Exception e) {
                System.err.println("Error loading PODetail: " + e.getMessage());
                poDetails = new java.util.ArrayList<>();
            }
        
        // Items table
        VBox itemsBox = new VBox(5);
        itemsBox.getChildren().add(UIHelpers.label("Items:"));
        
        if (poDetails.isEmpty()) {
            itemsBox.getChildren().add(UIHelpers.label("Tidak ada item"));
        } else {
            TableView<PODetail> itemsTable = new TableView<>();
            itemsTable.setPrefHeight(200);
            
            TableColumn<PODetail, String> noCol = new TableColumn<>("No");
            noCol.setCellValueFactory(cellData -> {
                int index = itemsTable.getItems().indexOf(cellData.getValue()) + 1;
                return new SimpleStringProperty(String.valueOf(index));
            });
            noCol.setPrefWidth(40);
            
            TableColumn<PODetail, String> namaCol = new TableColumn<>("Nama Barang");
            namaCol.setCellValueFactory(new PropertyValueFactory<>("namaBarang"));
            
            TableColumn<PODetail, String> spekCol = new TableColumn<>("Spesifikasi");
            spekCol.setCellValueFactory(new PropertyValueFactory<>("spesifikasi"));
            

            TableColumn<PODetail, String> satuanCol = new TableColumn<>("Satuan");
            satuanCol.setCellValueFactory(new PropertyValueFactory<>("satuan"));
            satuanCol.setPrefWidth(80);

            TableColumn<PODetail, String> jumlahCol = new TableColumn<>("Jumlah");
            jumlahCol.setCellValueFactory(cellData -> {
                Integer jumlah = cellData.getValue().getJumlah();
                return new SimpleStringProperty(jumlah != null ? jumlah.toString() : "0");
            });
            jumlahCol.setPrefWidth(80);

            TableColumn<PODetail, String> hargaCol = new TableColumn<>("Harga Satuan");
            hargaCol.setCellValueFactory(cellData -> {
                // PERBAIKAN: Gunakan BigDecimal instead of Double
                java.math.BigDecimal harga = cellData.getValue().getHargaSatuan();
                if (harga != null) {
                    return new SimpleStringProperty(String.format("Rp %,.0f", harga.doubleValue()));
                } else {
                    return new SimpleStringProperty("Rp 0");
                }
            });
            hargaCol.setPrefWidth(120);

            TableColumn<PODetail, String> subtotalCol = new TableColumn<>("Subtotal");
            subtotalCol.setCellValueFactory(cellData -> {
                // PERBAIKAN: Gunakan BigDecimal instead of Double
                java.math.BigDecimal subtotal = cellData.getValue().getSubtotal();
                if (subtotal != null) {
                    return new SimpleStringProperty(String.format("Rp %,.0f", subtotal.doubleValue()));
                } else {
                    return new SimpleStringProperty("Rp 0");
                }
            });
            subtotalCol.setPrefWidth(120);
            
            itemsTable.getColumns().addAll(noCol, namaCol, spekCol, jumlahCol, satuanCol, hargaCol, subtotalCol);
            itemsTable.getItems().addAll(poDetails);
            
            itemsBox.getChildren().add(itemsTable);
        }
        
        // Action buttons - moved to bottom of detail
        HBox actionBox = new HBox(10);
        actionBox.setStyle("-fx-alignment: center; -fx-padding: 10 0 0 0;");
        
        // Edit button - always available for status changes
        Button editBtn = UIHelpers.primaryButton("Edit Status");
        editBtn.setOnAction(e -> showEditDialog(po));
        
        final List<PODetail> finalPoDetails = poDetails; // Make it final for lambda
        Button excelBtn = UIHelpers.secondaryButton("📊 Export Excel");
        excelBtn.setOnAction(e -> ExcelTemplateManager.exportPOToExcel(po, finalPoDetails));
        
        actionBox.getChildren().addAll(editBtn, excelBtn);
        
            detailView.getChildren().addAll(headerBox, itemsBox, actionBox);
            System.out.println("Detail view updated successfully for PO: " + po.getNo());
        } catch (Exception e) {
            System.err.println("Error showing PO detail: " + e.getMessage());
            e.printStackTrace();
            
            // Show error message in detail view
            detailView.getChildren().clear();
            VBox errorBox = new VBox(10);
            errorBox.setStyle("-fx-padding: 20; -fx-alignment: center;");
            errorBox.getChildren().addAll(
                UIHelpers.h3("Error Loading Detail"),
                UIHelpers.label("PO No: " + po.getNo()),
                UIHelpers.label("Error: " + e.getMessage())
            );
            detailView.getChildren().add(errorBox);
        }
    }
    
    private void printPO(PO selectedPO) {
        try {
            // Create text file that can be opened
            String fileName = "PO_" + selectedPO.getNo() + "_" + System.currentTimeMillis() + ".txt";
            String filePath = System.getProperty("user.home") + File.separator + "Downloads" + File.separator + fileName;
            
            StringBuilder content = new StringBuilder();
            
            // Header with right alignment simulation
            content.append("                                                                    Purwokerto, .................\n\n");
            
            content.append("Kepada:\n");
            content.append("Yth : Kepala DINDUKCAPIL\n");
            content.append("Up. Kasubag Umum\n");
            content.append("Di Tempat.\n\n");
            
            content.append("Perihal barang : Purchase Order (PO)\n\n");
            
            content.append("Dengan ini kami mohon kiranya untuk diberi ATK/Barang Cetak / Alat\n");
            content.append("kebersihan untuk keperluan Dinas pada bagian : .............\n");
            content.append("Adapun kebutuhan dimaksud adalah sebagai berikut:\n\n");
            
            // Table with box drawing characters
            content.append("┌─────┬──────────────────────────┬─────────────┬─────────────────┬─────────────┐\n");
            content.append("│ No  │       Nama Barang        │ Keterangan  │ Jumlah Permintaan│   Satuan    │\n");
            content.append("├─────┼──────────────────────────┼─────────────┼─────────────────┼─────────────┤\n");
            content.append("│  1  │ Kertas A4 80 GSM        │    Baik     │        5        │     Rim     │\n");
            
            // Empty rows with dots
            for (int i = 2; i <= 10; i++) {
                content.append(String.format("│ %2d  │ ........................ │ .......... │ ............... │ ........... │\n", i));
            }
            
            content.append("└─────┴──────────────────────────┴─────────────┴─────────────────┴─────────────┘\n\n");
            
            content.append("Keterangan : Permohonan Barang\n\n\n");
            
            // Signature section
            content.append("Yang menerima,                                                Yang menyerahkan,\n\n\n\n");
            content.append("(.........................)                                  TRISTIAWAN\n");
            content.append("                                                            NIP 198511007 2011406 1 003\n\n\n");
            
            content.append("                                    Mengetahui,\n");
            content.append("                                  Kasubag Umum\n\n\n\n");
            content.append("                               ............................\n");
            content.append("                                       NIP.\n");
            
            // Write to file
            try (FileWriter writer = new FileWriter(filePath)) {
                writer.write(content.toString());
            }
            
            // Open file automatically
            File textFile = new File(filePath);
            if (textFile.exists()) {
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(textFile);
                    UIHelpers.info("Success", "File PO berhasil dibuat dan dibuka: " + fileName);
                } else {
                    UIHelpers.info("Success", "File PO berhasil dibuat di: " + filePath);
                }
            }
            
        } catch (IOException e) {
            UIHelpers.error("Error", "Gagal membuat file PO: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void exportToPDF(PO po, List<PODetail> poDetails) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Simpan PO sebagai Word Document");
        fileChooser.setInitialFileName("PO_" + po.getNo() + ".docx");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Word Documents", "*.docx")
        );
        
        File file = fileChooser.showSaveDialog(new Stage());
        if (file != null) {
            try {
                createWordDocument(po, poDetails, file);
                UIHelpers.info("Success", "File berhasil disimpan: " + file.getName());
                
                // Open file automatically
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(file);
                }
            } catch (Exception e) {
                UIHelpers.error("Error", "Gagal membuat file: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
    
    private void createWordDocument(PO po, List<PODetail> poDetails, File file) throws IOException {
        XWPFDocument document = new XWPFDocument();
        
        // Header
        XWPFParagraph headerPara = document.createParagraph();
        headerPara.setAlignment(ParagraphAlignment.RIGHT);
        XWPFRun headerRun = headerPara.createRun();
        headerRun.setText("Purwokerto, .................");
        headerRun.addBreak();
        headerRun.addBreak();
        
        // Kepada
        XWPFParagraph kepadaPara = document.createParagraph();
        XWPFRun kepadaRun = kepadaPara.createRun();
        kepadaRun.setText("Kepada:");
        kepadaRun.addBreak();
        kepadaRun.setText("Yth : Kepala DINDUKCAPIL");
        kepadaRun.addBreak();
        kepadaRun.setText("Up. Kasubag Umum");
        kepadaRun.addBreak();
        kepadaRun.setText("Di Tempat.");
        kepadaRun.addBreak();
        kepadaRun.addBreak();
        
        // Perihal
        XWPFParagraph perihalPara = document.createParagraph();
        XWPFRun perihalRun = perihalPara.createRun();
        perihalRun.setText("Perihal barang : Purchase Order (PO)");
        perihalRun.addBreak();
        perihalRun.addBreak();
        
        // Content
        XWPFParagraph contentPara = document.createParagraph();
        XWPFRun contentRun = contentPara.createRun();
        contentRun.setText("Dengan ini kami mohon kiranya untuk diberi ATK/Barang Cetak / Alat");
        contentRun.addBreak();
        contentRun.setText("kebersihan untuk keperluan Dinas pada bagian : .............");
        contentRun.addBreak();
        contentRun.setText("Adapun kebutuhan dimaksud adalah sebagai berikut:");
        contentRun.addBreak();
        contentRun.addBreak();
        
        // Table
        XWPFTable table = document.createTable();
        table.setWidth("100%");
        
        // Header row
        XWPFTableRow headerRow = table.getRow(0);
        headerRow.getCell(0).setText("No");
        headerRow.addNewTableCell().setText("Nama Barang");
        headerRow.addNewTableCell().setText("Keterangan");
        headerRow.addNewTableCell().setText("Jumlah Permintaan");
        headerRow.addNewTableCell().setText("Satuan");
        
        // Data rows
        int rowNum = 1;
        for (PODetail detail : poDetails) {
            XWPFTableRow row = table.createRow();
            row.getCell(0).setText(String.valueOf(rowNum++));
            row.getCell(1).setText(detail.getNamaBarang());
            row.getCell(2).setText(detail.getSpesifikasi() != null ? detail.getSpesifikasi() : "Baik");
            row.getCell(3).setText(String.valueOf(detail.getJumlah()));
            row.getCell(4).setText(detail.getSatuan() != null ? detail.getSatuan() : "Unit");
        }
        
        // Empty rows
        for (int i = rowNum; i <= 10; i++) {
            XWPFTableRow row = table.createRow();
            row.getCell(0).setText(String.valueOf(i));
            row.getCell(1).setText("........................");
            row.getCell(2).setText("..........");
            row.getCell(3).setText("...............");
            row.getCell(4).setText("...........");
        }
        
        // Keterangan
        XWPFParagraph ketPara = document.createParagraph();
        XWPFRun ketRun = ketPara.createRun();
        ketRun.addBreak();
        ketRun.setText("Keterangan : Permohonan Barang");
        ketRun.addBreak();
        ketRun.addBreak();
        ketRun.addBreak();
        
        // Signature section
        XWPFParagraph sigPara = document.createParagraph();
        XWPFRun sigRun = sigPara.createRun();
        sigRun.setText("Yang menerima,                                                Yang menyerahkan,");
        sigRun.addBreak();
        sigRun.addBreak();
        sigRun.addBreak();
        sigRun.addBreak();
        sigRun.setText("(.........................)                                  TRISTIAWAN");
        sigRun.addBreak();
        sigRun.setText("                                                            NIP 198511007 2011406 1 003");
        sigRun.addBreak();
        sigRun.addBreak();
        sigRun.addBreak();
        sigRun.setText("                                    Mengetahui,");
        sigRun.addBreak();
        sigRun.setText("                                  Kasubag Umum");
        sigRun.addBreak();
        sigRun.addBreak();
        sigRun.addBreak();
        sigRun.addBreak();
        sigRun.setText("                               ............................");
        sigRun.addBreak();
        sigRun.setText("                                       NIP.");
        
        // Save document
        try (FileOutputStream out = new FileOutputStream(file)) {
            document.write(out);
        }
        
        document.close();
    }
}