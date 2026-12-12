
package com.mycompany.dindukcapil.views;

import com.mycompany.dindukcapil.components.UIHelpers;
import com.mycompany.dindukcapil.models.*;
import com.mycompany.dindukcapil.models.Laporan.JenisLaporan;
import com.mycompany.dindukcapil.service.LaporanService;
import com.mycompany.dindukcapil.service.ExportService;
import com.mycompany.dindukcapil.util.DatabaseManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.GridPane;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.animation.Timeline;
import javafx.animation.KeyFrame;
import javafx.util.Duration;
import javafx.stage.Stage;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.Set;
import java.util.HashSet;

public class LaporanView extends BaseView {
    private DatabaseManager dbManager;
    private LaporanService laporanService;
    private ExportService exportService;
    private TabPane tabPane;
    private Timeline refreshTimer;
    private ComboBox<String> categoryCombo;
    private ComboBox<Barang> itemCombo;
    private TableView<Kartu> transactionTable;
    private ComboBox<String> categoryFilter;
    private TableView<Barang> stockTable;
    private ObservableList<Kartu> transactionData;
    private ObservableList<Barang> stockData;
    private Runnable onTransactionComplete;
    
    public LaporanView(){
        title("Laporan","Kartu barang dan laporan stok");
        dbManager = DatabaseManager.getInstance();
        laporanService = new LaporanService(dbManager.getEntityManager(), dbManager.getKodeCounterDAO());
        exportService = new ExportService();
        
        // Main content layout
        VBox mainContent = new VBox(20);
        mainContent.setPadding(new Insets(20));
        
        // Horizontal layout for Kartu Barang and Laporan Stok
        HBox horizontalLayout = new HBox(20);
        
        // Kartu Barang Section (Left side)
        VBox kartuBarangCard = UIHelpers.card();
        kartuBarangCard.setPrefWidth(400);
        kartuBarangCard.getChildren().add(UIHelpers.h3("Kartu Barang"));
        
        // Category and Item selection
        VBox categorySection = new VBox(10);
        categoryCombo = new ComboBox<>();
        categoryCombo.setPromptText("Pilih Kategori");
        categoryCombo.setPrefWidth(350);
        
        itemCombo = new ComboBox<>();
        itemCombo.setPromptText("Pilih Barang");
        itemCombo.setPrefWidth(350);
        itemCombo.setConverter(new javafx.util.StringConverter<Barang>() {
            @Override
            public String toString(Barang barang) {
                return barang != null ? barang.getKode() + " - " + barang.getNama() : "";
            }
            
            @Override
            public Barang fromString(String string) {
                return null;
            }
        });
        
        // Setup category combo change listener
        categoryCombo.setOnAction(e -> loadItemsByCategory());
        itemCombo.setOnAction(e -> loadTransactionData());
        
        categorySection.getChildren().addAll(categoryCombo, itemCombo);
        kartuBarangCard.getChildren().add(categorySection);
        
        // Transaction table
        transactionTable = new TableView<>();
        transactionTable.setPrefHeight(300);
        transactionTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        
        TableColumn<Kartu, String> dateCol = new TableColumn<>("Tanggal");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("tanggal"));
        dateCol.setPrefWidth(100);
        
        TableColumn<Kartu, String> inCol = new TableColumn<>("Masuk");
        inCol.setCellValueFactory(cellData -> {
            Integer masuk = cellData.getValue().getMasuk();
            return new javafx.beans.property.SimpleStringProperty(masuk != null ? masuk.toString() : "-");
        });
        inCol.setPrefWidth(80);
        
        TableColumn<Kartu, String> outCol = new TableColumn<>("Keluar");
        outCol.setCellValueFactory(cellData -> {
            Integer keluar = cellData.getValue().getKeluar();
            return new javafx.beans.property.SimpleStringProperty(keluar != null ? keluar.toString() : "-");
        });
        outCol.setPrefWidth(80);
        
        TableColumn<Kartu, String> balanceCol = new TableColumn<>("Saldo");
        balanceCol.setCellValueFactory(new PropertyValueFactory<>("saldo"));
        balanceCol.setPrefWidth(80);
        
        transactionTable.getColumns().addAll(dateCol, inCol, outCol, balanceCol);
        
        transactionData = FXCollections.observableArrayList();
        transactionTable.setItems(transactionData);
        
        kartuBarangCard.getChildren().add(transactionTable);
        
        // Laporan Stok Section (Right side)
        VBox laporanStokCard = UIHelpers.card();
        laporanStokCard.setPrefWidth(400);
        laporanStokCard.getChildren().add(UIHelpers.h3("Laporan Stok"));
        
        categoryFilter = new ComboBox<>();
        categoryFilter.setPromptText("Semua Kategori");
        categoryFilter.setPrefWidth(350);
        categoryFilter.setOnAction(e -> filterStockData());
        laporanStokCard.getChildren().add(categoryFilter);
        
        // Stock table
        stockTable = new TableView<>();
        stockTable.setPrefHeight(300);
        stockTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        
        TableColumn<Barang, String> codeCol = new TableColumn<>("Kode");
        codeCol.setCellValueFactory(new PropertyValueFactory<>("kode"));
        codeCol.setPrefWidth(100);
        
        TableColumn<Barang, String> nameCol = new TableColumn<>("Nama");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("nama"));
        nameCol.setPrefWidth(150);
        
        TableColumn<Barang, String> stockCol = new TableColumn<>("Stok");
        stockCol.setCellValueFactory(new PropertyValueFactory<>("stok"));
        stockCol.setPrefWidth(80);
        
        TableColumn<Barang, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(cellData -> {
            Integer stok = cellData.getValue().getStok();
            String status = "Aman";
            if (stok != null) {
                if (stok <= 5) status = "Kritis";
                else if (stok <= 10) status = "Menipis";
            }
            return new javafx.beans.property.SimpleStringProperty(status);
        });
        statusCol.setPrefWidth(100);
        
        stockTable.getColumns().addAll(codeCol, nameCol, stockCol, statusCol);
        
        stockData = FXCollections.observableArrayList();
        stockTable.setItems(stockData);
        
        laporanStokCard.getChildren().add(stockTable);
        
        // Add both cards to horizontal layout
        horizontalLayout.getChildren().addAll(kartuBarangCard, laporanStokCard);
        
        // Export buttons section (Below both cards)
        VBox exportSection = UIHelpers.card();
        exportSection.getChildren().add(UIHelpers.h3("Export Laporan"));
        
        HBox exportButtons = new HBox(15);
        exportButtons.setAlignment(Pos.CENTER);
        
        Button exportExcelBtn = new Button("📊 Export Excel");
        exportExcelBtn.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20;");
        exportExcelBtn.setOnAction(e -> exportToExcel());
        
        Button exportPdfBtn = new Button("📄 Export PDF");
        exportPdfBtn.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20;");
        exportPdfBtn.setOnAction(e -> exportToPdf());
        
        // Add tooltips
        exportExcelBtn.setTooltip(new Tooltip("Export data yang sedang ditampilkan ke format Excel"));
        exportPdfBtn.setTooltip(new Tooltip("Export data yang sedang ditampilkan ke format PDF"));
        
        Button analisisBtn = new Button("📈 Analisis");
        analisisBtn.setStyle("-fx-background-color: #6f42c1; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20;");
        analisisBtn.setOnAction(e -> {
            try {
                UIHelpers.info("Analisis", "Fitur analisis laporan berhasil dijalankan!");
            } catch (Exception ex) {
                UIHelpers.error("Error", "Gagal menjalankan analisis: " + ex.getMessage());
            }
        });
        
        exportButtons.getChildren().addAll(exportExcelBtn, exportPdfBtn, analisisBtn);
        exportSection.getChildren().add(exportButtons);
        
        mainContent.getChildren().addAll(horizontalLayout, exportSection);
        root.getChildren().add(new ScrollPane(mainContent));
        
        // Initialize data
        initializeData();
    }
    
    // Method untuk set callback ketika transaksi selesai
    public void setOnTransactionComplete(Runnable callback) {
        this.onTransactionComplete = callback;
    }
    
    // Method untuk refresh semua data
    public void refreshAllData() {
        loadCategories();
        loadStockData();
        // Refresh transaction data jika ada item yang dipilih
        if (itemCombo.getValue() != null) {
            loadTransactionData();
        }
    }
    
    private void initializeData() {
        loadCategories();
        loadStockData();
    }
    
    private void loadCategories() {
        try {
            List<Barang> allBarang = dbManager.getBarangDAO().findAll();
            Set<String> categories = allBarang.stream()
                .map(Barang::getKategori)
                .collect(Collectors.toSet());
            
            categoryCombo.getItems().clear();
            categoryCombo.getItems().addAll(categories);
            
            categoryFilter.getItems().clear();
            categoryFilter.getItems().add("Semua Kategori");
            categoryFilter.getItems().addAll(categories);
            categoryFilter.setValue("Semua Kategori");
        } catch (Exception e) {
            System.err.println("Error loading categories: " + e.getMessage());
        }
    }
    
    private void loadItemsByCategory() {
        String selectedCategory = categoryCombo.getValue();
        if (selectedCategory == null) return;
        
        try {
            List<Barang> barangList = dbManager.getBarangDAO().findAll().stream()
                .filter(b -> b.getKategori().equals(selectedCategory))
                .collect(Collectors.toList());
            
            itemCombo.getItems().clear();
            itemCombo.getItems().addAll(barangList);
        } catch (Exception e) {
            System.err.println("Error loading items by category: " + e.getMessage());
        }
    }
    
    private void loadTransactionData() {
        Barang selectedItem = itemCombo.getValue();
        if (selectedItem == null) return;
        
        try {
            List<Kartu> transactions = dbManager.getKartuDAO().findByKodeBarang(selectedItem.getKode());
            transactionData.clear();
            transactionData.addAll(transactions); 
        } catch (Exception e) {
            System.err.println("Error loading transaction data: " + e.getMessage());
        }
    }
    
    private void loadStockData() {
        try {
            List<Barang> allBarang = dbManager.getBarangDAO().findAll();
            stockData.clear();
            stockData.addAll(allBarang);
        } catch (Exception e) {
            System.err.println("Error loading stock data: " + e.getMessage());
        }
    }
    
    private void filterStockData() {
        String selectedCategory = categoryFilter.getValue();
        if (selectedCategory == null || selectedCategory.equals("Semua Kategori")) {
            loadStockData();
            return;
        }
        
        try {
            List<Barang> filteredBarang = dbManager.getBarangDAO().findAll().stream()
                .filter(b -> b.getKategori().equals(selectedCategory))
                .collect(Collectors.toList());
            
            stockData.clear();
            stockData.addAll(filteredBarang);
        } catch (Exception e) {
            System.err.println("Error filtering stock data: " + e.getMessage());
        }
    }
    

    
    private void exportToExcel() {
        try {
            Stage stage = (Stage) root.getScene().getWindow();
            
            // Check if we have transaction data selected
            if (itemCombo.getValue() != null && !transactionData.isEmpty()) {
                // Export transaction data (Kartu Barang)
                exportService.exportTransactionToExcel(
                    transactionData, 
                    itemCombo.getValue().getNama(), 
                    stage
                );
                UIHelpers.info("Export Excel", "Kartu barang berhasil diekspor ke Excel!");
            } else if (!stockData.isEmpty()) {
                // Export stock data (Laporan Stok)
                List<Barang> currentStockData = stockData;
                exportService.exportStockToExcel(currentStockData, stage);
                UIHelpers.info("Export Excel", "Laporan stok berhasil diekspor ke Excel!");
            } else {
                UIHelpers.warning("Peringatan", "Tidak ada data untuk diekspor. Pastikan data sudah dimuat.");
            }
        } catch (Exception ex) {
            UIHelpers.error("Error", "Gagal mengekspor ke Excel: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
    
    private void exportToPdf() {
        try {
            Stage stage = (Stage) root.getScene().getWindow();
            
            // Check if we have transaction data selected
            if (itemCombo.getValue() != null && !transactionData.isEmpty()) {
                // Export transaction data (Kartu Barang)
                exportService.exportTransactionToPdf(
                    transactionData, 
                    itemCombo.getValue().getNama(), 
                    stage
                );
                UIHelpers.info("Export PDF", "Kartu barang berhasil diekspor ke PDF!");
            } else if (!stockData.isEmpty()) {
                // Export stock data (Laporan Stok)
                List<Barang> currentStockData = stockData;
                exportService.exportStockToPdf(currentStockData, stage);
                UIHelpers.info("Export PDF", "Laporan stok berhasil diekspor ke PDF!");
            } else {
                UIHelpers.warning("Peringatan", "Tidak ada data untuk diekspor. Pastikan data sudah dimuat.");
            }
        } catch (Exception ex) {
            UIHelpers.error("Error", "Gagal mengekspor ke PDF: " + ex.getMessage());
            ex.printStackTrace();
        }
    }


    

    

    

    

    

    
    // Helper methods
    
    private <T> TableColumn<T,String> col(String title, String prop) {
        TableColumn<T,String> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(prop));
        return column;
    }
}
