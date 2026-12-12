
package com.mycompany.dindukcapil.views;

import com.mycompany.dindukcapil.components.UIHelpers;
import com.mycompany.dindukcapil.components.FormDialogs;
import com.mycompany.dindukcapil.models.Barang;
import com.mycompany.dindukcapil.models.Supplier;
import com.mycompany.dindukcapil.models.KategoriBarang;
import com.mycompany.dindukcapil.service.LaporanService;
import com.mycompany.dindukcapil.util.DatabaseManager;
import javafx.collections.FXCollections;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javafx.animation.Timeline;
import javafx.animation.KeyFrame;
import javafx.util.Duration;
import javafx.util.Callback;
import javafx.scene.control.TableCell;

public class MasterDataView extends BaseView {
    private DatabaseManager dbManager;
    private LaporanService laporanService;
    private VBox kategoriList;
    private TableView<Barang> barangTable;
    private TableView<Supplier> supplierTable;
    private Timeline refreshTimer;
    
    public MasterDataView(){
        title("Master Data","Kelola data kategori, barang dan supplier");
        dbManager = DatabaseManager.getInstance();
        laporanService = new LaporanService(dbManager.getEntityManager(), dbManager.getKodeCounterDAO());
        // Use VBox for vertical layout to prevent horizontal overflow
        VBox mainContainer = new VBox(16);
        
        // First row: Kategori and Barang side by side
        HBox topRow = new HBox(12, cardKategori(), cardBarang());
        
        // Second row: Supplier full width
        VBox supplierRow = cardSupplier();
        
        mainContainer.getChildren().addAll(topRow, supplierRow);
        root.getChildren().add(mainContainer);
        

    }

    private VBox cardKategori(){
        VBox box = UIHelpers.card();
        var tambahKategoriBtn = UIHelpers.primaryButton("+ Tambah");
        HBox head = new HBox(8, UIHelpers.h3("Kategori Barang"), UIHelpers.spacer(), tambahKategoriBtn);
        box.getChildren().add(head);
        kategoriList = new VBox(6);
        
        loadKategoriData();
        
        // Add event handler for tambah kategori button
        tambahKategoriBtn.setOnAction(e -> {
            FormDialogs.showTambahKategoriDialog().ifPresent(newKategori -> {
                // Refresh kategori data after adding new category
                loadKategoriData();
            });
        });
        
        box.getChildren().add(kategoriList);
        return box;
    }

    private VBox pillRow(String left, String right){
        VBox w = new VBox();
        HBox row = new HBox(8);
        var a = new javafx.scene.control.Label(left); a.setStyle("-fx-text-fill:#111827");
        var b = new javafx.scene.control.Label(right); b.setStyle("-fx-text-fill:#1E40AF;-fx-background-color:#DBEAFE;-fx-background-radius:999; -fx-padding:2 8");
        row.getChildren().addAll(a, UIHelpers.spacer(), b); w.getChildren().add(row); return w;
    }

    private VBox cardBarang(){
        VBox box = UIHelpers.card();
        var tambahBarangBtn = UIHelpers.primaryButton("+ Tambah");
        var refreshBarangBtn = UIHelpers.secondaryButton("🔄 Refresh");
        HBox head = new HBox(8, UIHelpers.h3("Master Barang"), UIHelpers.spacer(), refreshBarangBtn, tambahBarangBtn);
        box.getChildren().add(head);
        barangTable = new TableView<>();
        barangTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        barangTable.getColumns().addAll(col("Kode","kode"), col("Nama","nama"), col("Kategori","kategori"), col("Stok","stok"), col("Alamat Tujuan","alamatTujuan"), createBarangActionColumn());
        
        // Load data from database
        loadBarangData(barangTable);
        
        // Add event handler for refresh button
        refreshBarangBtn.setOnAction(e -> {
            loadBarangData(barangTable);
            loadKategoriData();
        });
        
        // Add event handler for tambah button
        tambahBarangBtn.setOnAction(e -> {
            FormDialogs.showTambahBarangDialog().ifPresent(barang -> {
                loadBarangData(barangTable); // Refresh table
                loadKategoriData(); // Refresh kategori counts
            });
        });
        
        box.getChildren().add(new ScrollPane(barangTable));
        return box;
    }

    private VBox cardSupplier(){
        VBox box = UIHelpers.card();
        var tambahSupplierBtn = UIHelpers.primaryButton("+ Tambah");
        var refreshSupplierBtn = UIHelpers.secondaryButton("🔄 Refresh");
        HBox head = new HBox(8, UIHelpers.h3("Master Supplier"), UIHelpers.spacer(), refreshSupplierBtn, tambahSupplierBtn);
        box.getChildren().add(head);
        supplierTable = new TableView<>();
        supplierTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        supplierTable.getColumns().addAll(col("Kode","kode"), col("Nama","nama"), col("Kontak","kontak"), createSupplierActionColumn());
        
        // Load data from database
        loadSupplierData(supplierTable);
        
        // Add event handler for refresh button
        refreshSupplierBtn.setOnAction(e -> {
            loadSupplierData(supplierTable);
        });
        
        // Add event handler for tambah button
        tambahSupplierBtn.setOnAction(e -> {
            FormDialogs.showTambahSupplierDialog().ifPresent(supplier -> {
                loadSupplierData(supplierTable); // Refresh table
            });
        });
        
        box.getChildren().add(supplierTable);
        return box;
    }

    private <T> TableColumn<T,String> col(String title, String prop){ var c=new TableColumn<T,String>(title); c.setCellValueFactory(new PropertyValueFactory<>(prop)); return c; }
    
    private void loadKategoriData() {
        kategoriList.getChildren().clear();
        try {
            // Load all categories from database
            List<KategoriBarang> allKategori = dbManager.getKategoriBarangDAO().findAllOrderByNama();
            
            // Load barang data to count items per category
            List<Barang> barangList = dbManager.getBarangDAO().findAll();
            
            // Group by kategori and count items
            Map<String, Long> kategoriCount = barangList.stream()
                .collect(Collectors.groupingBy(
                    barang -> barang.getKategori(),
                    Collectors.counting()
                ));
            
            // Show all categories with their counts
            for (KategoriBarang kategori : allKategori) {
                Long count = kategoriCount.getOrDefault(kategori.getNama(), 0L);
                String itemText = count == 1 ? "item" : "item";
                kategoriList.getChildren().add(pillRow(kategori.getNama(), count + " " + itemText));
            }
            
            // If no categories exist, show message
            if (allKategori.isEmpty()) {
                kategoriList.getChildren().add(pillRow("Belum ada kategori", "Tambah kategori baru"));
            }
            
        } catch (Exception e) {
            System.err.println("Error loading kategori data: " + e.getMessage());
            // Fallback: show error message
            kategoriList.getChildren().add(pillRow("Error loading data", "Coba lagi"));
        }
    }
    
    // Method untuk refresh semua data
    public void refreshAllData() {
        try {
            if (barangTable != null) {
                loadBarangData(barangTable);
            }
            if (supplierTable != null) {
                loadSupplierData(supplierTable);
            }
            loadKategoriData();
            System.out.println("Master data refreshed");
        } catch (Exception ex) {
            System.err.println("Error refreshing master data: " + ex.getMessage());
        }
    }
    
    private void loadBarangData(TableView<Barang> table) {
        try {
            List<Barang> barangList = dbManager.getBarangDAO().findAll();
            table.setItems(FXCollections.observableArrayList(barangList));
        } catch (Exception e) {
            System.err.println("Error loading barang data: " + e.getMessage());
            // Clear table if database fails - no dummy data
            table.getItems().clear();
        }
    }
    
    private void loadSupplierData(TableView<Supplier> table) {
        try {
            List<Supplier> supplierList = dbManager.getSupplierDAO().findAll();
            table.setItems(FXCollections.observableArrayList(supplierList));
        } catch (Exception e) {
            System.err.println("Error loading supplier data: " + e.getMessage());
            // Clear table if database fails - no dummy data
            table.getItems().clear();
        }
    }
    
    private TableColumn<Barang, Void> createBarangActionColumn() {
        TableColumn<Barang, Void> actionCol = new TableColumn<>("Aksi");
        actionCol.setPrefWidth(80);
        actionCol.setMinWidth(80);
        actionCol.setMaxWidth(80);
        
        Callback<TableColumn<Barang, Void>, TableCell<Barang, Void>> cellFactory = new Callback<TableColumn<Barang, Void>, TableCell<Barang, Void>>() {
            @Override
            public TableCell<Barang, Void> call(final TableColumn<Barang, Void> param) {
                final TableCell<Barang, Void> cell = new TableCell<Barang, Void>() {
                    private final Button deleteBtn = new Button("Hapus");
                    
                    {                        deleteBtn.setStyle("-fx-font-size: 12px; -fx-background-color: transparent; -fx-text-fill: #DC2626; -fx-border-color: transparent; -fx-underline: false; -fx-padding: 4 8 4 8;");                        deleteBtn.setOnMouseEntered(e -> deleteBtn.setStyle("-fx-font-size: 12px; -fx-background-color: transparent; -fx-text-fill: #DC2626; -fx-border-color: transparent; -fx-underline: true; -fx-padding: 4 8 4 8;"));                        deleteBtn.setOnMouseExited(e -> deleteBtn.setStyle("-fx-font-size: 12px; -fx-background-color: transparent; -fx-text-fill: #DC2626; -fx-border-color: transparent; -fx-underline: false; -fx-padding: 4 8 4 8;"));                    }
                    
                    {
                        deleteBtn.setPrefWidth(60);
                        deleteBtn.setOnAction(event -> {
                            Barang barang = getTableView().getItems().get(getIndex());
                            showDeleteBarangConfirmation(barang);
                        });
                    }
                    
                    @Override
                    public void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            setGraphic(deleteBtn);
                        }
                    }
                };
                return cell;
            }
        };
        
        actionCol.setCellFactory(cellFactory);
        return actionCol;
    }
    
    private void showDeleteBarangConfirmation(Barang barang) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Konfirmasi Hapus");
        alert.setHeaderText("Hapus Barang");
        alert.setContentText("Apakah Anda yakin ingin menghapus barang '" + barang.getNama() + "'?\n\nPerhatian: Data yang sudah dihapus tidak dapat dikembalikan.");
        
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    dbManager.getBarangDAO().delete(barang.getKode());
                    loadBarangData(barangTable);
                    loadKategoriData();
                    UIHelpers.info("Berhasil", "Barang berhasil dihapus!");
                } catch (Exception e) {
                    UIHelpers.error("Error", "Gagal menghapus barang: " + e.getMessage());
                }
            }
        });
     }
     
     private TableColumn<Supplier, Void> createSupplierActionColumn() {
         TableColumn<Supplier, Void> actionCol = new TableColumn<>("Aksi");
         actionCol.setPrefWidth(80);
         actionCol.setMinWidth(80);
         actionCol.setMaxWidth(80);
         
         Callback<TableColumn<Supplier, Void>, TableCell<Supplier, Void>> cellFactory = new Callback<TableColumn<Supplier, Void>, TableCell<Supplier, Void>>() {
             @Override
             public TableCell<Supplier, Void> call(final TableColumn<Supplier, Void> param) {
                 final TableCell<Supplier, Void> cell = new TableCell<Supplier, Void>() {
                     private final Button deleteBtn = new Button("Hapus");
                     
                     {                         deleteBtn.setStyle("-fx-font-size: 12px; -fx-background-color: transparent; -fx-text-fill: #DC2626; -fx-border-color: transparent; -fx-underline: false; -fx-padding: 4 8 4 8;");                         deleteBtn.setOnMouseEntered(e -> deleteBtn.setStyle("-fx-font-size: 12px; -fx-background-color: transparent; -fx-text-fill: #DC2626; -fx-border-color: transparent; -fx-underline: true; -fx-padding: 4 8 4 8;"));                         deleteBtn.setOnMouseExited(e -> deleteBtn.setStyle("-fx-font-size: 12px; -fx-background-color: transparent; -fx-text-fill: #DC2626; -fx-border-color: transparent; -fx-underline: false; -fx-padding: 4 8 4 8;"));                     }
                     
                     {
                         deleteBtn.setPrefWidth(60);
                         deleteBtn.setOnAction(event -> {
                             Supplier supplier = getTableView().getItems().get(getIndex());
                             showDeleteSupplierConfirmation(supplier);
                         });
                     }
                     
                     @Override
                     public void updateItem(Void item, boolean empty) {
                         super.updateItem(item, empty);
                         if (empty) {
                             setGraphic(null);
                         } else {
                             setGraphic(deleteBtn);
                         }
                     }
                 };
                 return cell;
             }
         };
         
         actionCol.setCellFactory(cellFactory);
         return actionCol;
     }
     
     private void showDeleteSupplierConfirmation(Supplier supplier) {
         Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
         alert.setTitle("Konfirmasi Hapus");
         alert.setHeaderText("Hapus Supplier");
         alert.setContentText("Apakah Anda yakin ingin menghapus supplier '" + supplier.getNama() + "'?\n\nPerhatian: Data yang sudah dihapus tidak dapat dikembalikan.");
         
         alert.showAndWait().ifPresent(response -> {
             if (response == ButtonType.OK) {
                 try {
                     dbManager.getSupplierDAO().delete(supplier.getKode());
                     loadSupplierData(supplierTable);
                     UIHelpers.info("Berhasil", "Supplier berhasil dihapus!");
                 } catch (Exception e) {
                     UIHelpers.error("Error", "Gagal menghapus supplier: " + e.getMessage());
                 }
             }
         });
     }
 }
