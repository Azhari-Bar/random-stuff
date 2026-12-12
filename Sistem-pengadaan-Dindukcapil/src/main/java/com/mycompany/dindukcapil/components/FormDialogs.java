package com.mycompany.dindukcapil.components;

import com.mycompany.dindukcapil.models.Barang;
import com.mycompany.dindukcapil.models.Supplier;
import com.mycompany.dindukcapil.models.PO;
import com.mycompany.dindukcapil.models.PODetail;
import com.mycompany.dindukcapil.models.KategoriBarang;
import com.mycompany.dindukcapil.util.DatabaseManager;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Modality;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class FormDialogs {
    
    private static void loadKategoriData(ComboBox<KategoriBarang> kategoriCombo) {
        try {
            DatabaseManager dbManager = DatabaseManager.getInstance();
            List<KategoriBarang> kategoriList = dbManager.getKategoriBarangDAO().findAllOrderByNama();
            kategoriCombo.setItems(FXCollections.observableArrayList(kategoriList));
        } catch (Exception e) {
            System.err.println("Error loading kategori: " + e.getMessage());
        }
    }
    
    private static javafx.util.StringConverter<KategoriBarang> createKategoriStringConverter() {
        return new javafx.util.StringConverter<KategoriBarang>() {
            @Override
            public String toString(KategoriBarang kategori) {
                return kategori != null ? kategori.getNama() : "";
            }
            
            @Override
            public KategoriBarang fromString(String string) {
                return null;
            }
        };
    }
    
    private static ComboBox<KategoriBarang> setupKategoriCombo(String promptText) {
        ComboBox<KategoriBarang> kategoriCombo = new ComboBox<>();
        loadKategoriData(kategoriCombo);
        kategoriCombo.setPromptText(promptText);
        kategoriCombo.setPrefWidth(200);
        kategoriCombo.setConverter(createKategoriStringConverter());
        return kategoriCombo;
    }
    
    private static HBox createKategoriBox(ComboBox<KategoriBarang> kategoriCombo) {
        HBox kategoriBox = new HBox(10);
        Button tambahKategoriBtn = new Button("+");
        tambahKategoriBtn.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-weight: bold;");
        tambahKategoriBtn.setOnAction(e -> {
            showTambahKategoriDialog().ifPresent(newKategori -> {
                loadKategoriData(kategoriCombo);
                kategoriCombo.setValue(newKategori);
            });
        });
        kategoriBox.getChildren().addAll(kategoriCombo, tambahKategoriBtn);
        return kategoriBox;
    }
    
    public static class ButtonPair {
        public final Button simpanBtn;
        public final Button batalBtn;
        public final HBox buttonBox;
        
        public ButtonPair() {
            this.simpanBtn = UIHelpers.successButton("Simpan");
            this.batalBtn = UIHelpers.dangerButton("Batal");
            this.buttonBox = new HBox(10);
            this.buttonBox.getChildren().addAll(simpanBtn, batalBtn);
        }
    }
    
    private static ButtonPair createButtonBox() {
        return new ButtonPair();
    }
    
    private static Stage createDialog(String title) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initStyle(StageStyle.UTILITY);
        dialog.setTitle(title);
        dialog.setResizable(false);
        return dialog;
    }
    
    private static VBox createDialogRoot() {
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: white;");
        return root;
    }
    
    public static Optional<Barang> showTambahBarangDialog() {
        Stage dialog = createDialog("Tambah Barang Baru");
        VBox root = createDialogRoot();
        
        // Form fields
        TextField namaField = new TextField();
        namaField.setPromptText("Nama barang");
        
        ComboBox<KategoriBarang> kategoriCombo = setupKategoriCombo("Pilih kategori");
        
        // Kategori box with add button
        HBox kategoriBox = createKategoriBox(kategoriCombo);
        
        TextField stokField = new TextField();
        stokField.setPromptText("Jumlah stok awal");
        
        TextField alamatField = new TextField();
        alamatField.setPromptText("Alamat tujuan");
        
        TextArea spesifikasiArea = new TextArea();
        spesifikasiArea.setPromptText("Spesifikasi barang");
        spesifikasiArea.setPrefRowCount(3);
        
        // Buttons
        ButtonPair buttons = createButtonBox();
        HBox buttonBox = buttons.buttonBox;
        Button simpanBtn = buttons.simpanBtn;
        Button batalBtn = buttons.batalBtn;
        
        // Form layout
        VBox form = new VBox(10);
        form.getChildren().addAll(
            UIHelpers.label("Nama Barang *"), namaField,
            UIHelpers.label("Kategori *"), kategoriBox,
            UIHelpers.label("Stok Awal"), stokField,
            UIHelpers.label("Alamat Tujuan"), alamatField,
            UIHelpers.label("Spesifikasi"), spesifikasiArea,
            buttonBox
        );
        
        root.getChildren().addAll(
            UIHelpers.h3("Tambah Barang Baru"),
            form
        );
        
        Scene scene = new Scene(root, 400, 500);
        dialog.setScene(scene);
        
        final Barang[] result = {null};
        
        simpanBtn.setOnAction(e -> {
            if (validateBarangForm(namaField, kategoriCombo, stokField)) {
                try {
                    DatabaseManager dbManager = DatabaseManager.getInstance();
                    String kode = dbManager.getKodeCounterDAO().generateNextCode("barang");
                    
                    int stok = stokField.getText().isEmpty() ? 0 : Integer.parseInt(stokField.getText());
                    
                    Barang barang = new Barang(
                        kode,
                        namaField.getText().trim(),
                        kategoriCombo.getValue().getNama(),
                        stok,
                        alamatField.getText().trim(),
                        spesifikasiArea.getText().trim()
                    );
                    
                    dbManager.getBarangDAO().save(barang);
                    result[0] = barang;
                    
                    UIHelpers.info("Sukses", "Barang berhasil ditambahkan dengan kode: " + kode);
                    dialog.close();
                } catch (Exception ex) {
                    UIHelpers.error("Error", "Gagal menyimpan barang: " + ex.getMessage());
                }
            }
        });
        
        batalBtn.setOnAction(e -> dialog.close());
        
        dialog.showAndWait();
        return Optional.ofNullable(result[0]);
    }
    
    public static Optional<Supplier> showTambahSupplierDialog() {
        Stage dialog = createDialog("Tambah Supplier Baru");
        VBox root = createDialogRoot();
        
        // Form fields
        TextField namaField = new TextField();
        namaField.setPromptText("Nama supplier");
        
        TextField kontakField = new TextField();
        kontakField.setPromptText("Nomor telepon");
        
        TextField emailField = new TextField();
        emailField.setPromptText("Email supplier");
        
        TextArea alamatArea = new TextArea();
        alamatArea.setPromptText("Alamat lengkap supplier");
        alamatArea.setPrefRowCount(3);
        
        // Buttons
        ButtonPair buttons = createButtonBox();
        HBox buttonBox = buttons.buttonBox;
        Button simpanBtn = buttons.simpanBtn;
        Button batalBtn = buttons.batalBtn;
        
        // Form layout
        VBox form = new VBox(10);
        form.getChildren().addAll(
            UIHelpers.label("Nama Supplier *"), namaField,
            UIHelpers.label("Kontak *"), kontakField,
            UIHelpers.label("Email"), emailField,
            UIHelpers.label("Alamat"), alamatArea,
            buttonBox
        );
        
        root.getChildren().addAll(
            UIHelpers.h3("Tambah Supplier Baru"),
            form
        );
        
        Scene scene = new Scene(root, 400, 400);
        dialog.setScene(scene);
        
        final Supplier[] result = {null};
        
        simpanBtn.setOnAction(e -> {
            if (validateSupplierForm(namaField, kontakField)) {
                try {
                    DatabaseManager dbManager = DatabaseManager.getInstance();
                    String kode = dbManager.getKodeCounterDAO().generateNextCode("supplier");
                    
                    Supplier supplier = new Supplier(
                        kode,
                        namaField.getText().trim(),
                        kontakField.getText().trim(),
                        emailField.getText().trim(),
                        alamatArea.getText().trim()
                    );
                    
                    dbManager.getSupplierDAO().save(supplier);
                    result[0] = supplier;
                    
                    UIHelpers.info("Sukses", "Supplier berhasil ditambahkan dengan kode: " + kode);
                    dialog.close();
                } catch (Exception ex) {
                    UIHelpers.error("Error", "Gagal menyimpan supplier: " + ex.getMessage());
                }
            }
        });
        
        batalBtn.setOnAction(e -> dialog.close());
        
        dialog.showAndWait();
        return Optional.ofNullable(result[0]);
    }
    
    public static Optional<PO> showBuatPODialog() {
        Stage dialog = createDialog("Buat Purchase Order Baru");
        VBox root = createDialogRoot();
        
        // Load suppliers
        DatabaseManager dbManager = DatabaseManager.getInstance();
        List<Supplier> suppliers = dbManager.getSupplierDAO().findAll();
        
        // Header fields
        TextField noPOField = new TextField();
        noPOField.setEditable(false);
        noPOField.setStyle("-fx-background-color: #f5f5f5;");
        
        DatePicker tanggalPicker = new DatePicker(LocalDate.now());
        
        ComboBox<Supplier> supplierCombo = new ComboBox<>();
        supplierCombo.setItems(FXCollections.observableArrayList(suppliers));
        supplierCombo.setPromptText("Pilih Supplier");
        supplierCombo.setConverter(new javafx.util.StringConverter<Supplier>() {
            @Override
            public String toString(Supplier supplier) {
                return supplier != null ? supplier.getKode() + " - " + supplier.getNama() : "";
            }
            
            @Override
            public Supplier fromString(String string) {
                return null;
            }
        });
        
        ComboBox<KategoriBarang> kategoriCombo = setupKategoriCombo("Pilih Kategori");
         
         HBox kategoriBox = createKategoriBox(kategoriCombo);
        
        // Alamat pengiriman field
        TextArea alamatPengirimanArea = new TextArea();
        alamatPengirimanArea.setPrefRowCount(2);
        alamatPengirimanArea.setPromptText("Masukkan alamat pengiriman...");
        
        // Total PO field
        TextField totalPOField = new TextField();
        totalPOField.setEditable(false);
        totalPOField.setStyle("-fx-background-color: #f5f5f5; -fx-font-weight: bold; -fx-font-size: 14px;");
        totalPOField.setText("Rp 0");
        
        // Keterangan (moved up to be accessible in delete button scope)
        TextArea keteranganArea = new TextArea();
        keteranganArea.setPromptText("Keterangan tambahan");
        keteranganArea.setPrefRowCount(3);
        
        // Detail Barang Section
        VBox detailBarangSection = new VBox(10);
        detailBarangSection.setStyle("-fx-border-color: #ddd; -fx-border-radius: 5; -fx-padding: 10;");
        
        // Table for barang details
        TableView<BarangPOItem> barangTable = new TableView<>();
        barangTable.setPrefHeight(150);
        
        // Function to update total PO
        Runnable updateTotalPO = () -> {
            BigDecimal totalPO = BigDecimal.ZERO;
            for (BarangPOItem item : barangTable.getItems()) {
                String totalStr = item.getTotal().replaceAll("[^0-9]", "");
                if (!totalStr.isEmpty()) {
                    totalPO = totalPO.add(new BigDecimal(totalStr));
                }
            }
            totalPOField.setText(String.format("Rp %,.0f", totalPO.doubleValue()));
        };
        
        TableColumn<BarangPOItem, String> namaCol = new TableColumn<>("Barang");
        namaCol.setCellValueFactory(new PropertyValueFactory<>("nama"));
        namaCol.setPrefWidth(120);
        
        TableColumn<BarangPOItem, Integer> qtyCol = new TableColumn<>("Qty");
        qtyCol.setCellValueFactory(new PropertyValueFactory<>("qty"));
        qtyCol.setPrefWidth(60);
        
        TableColumn<BarangPOItem, String> satuanCol = new TableColumn<>("Satuan");
        satuanCol.setCellValueFactory(new PropertyValueFactory<>("satuan"));
        satuanCol.setPrefWidth(80);
        
        TableColumn<BarangPOItem, String> hargaCol = new TableColumn<>("Harga");
        hargaCol.setCellValueFactory(new PropertyValueFactory<>("harga"));
        hargaCol.setPrefWidth(100);
        
        TableColumn<BarangPOItem, String> totalCol = new TableColumn<>("Total");
        totalCol.setCellValueFactory(new PropertyValueFactory<>("total"));
        totalCol.setPrefWidth(100);
        
        TableColumn<BarangPOItem, Void> aksiCol = new TableColumn<>("Aksi");
        aksiCol.setPrefWidth(60);
        aksiCol.setCellFactory(param -> new TableCell<BarangPOItem, Void>() {
            private final Button deleteBtn = new Button("-");
            {
                deleteBtn.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-font-weight: bold;");
                deleteBtn.setOnAction(e -> {
                    BarangPOItem item = getTableView().getItems().get(getIndex());
                    getTableView().getItems().remove(item);
                    updateTotalPO.run(); // Update total PO after deletion
                    
                    // Reset form if all items are deleted
                    if (getTableView().getItems().isEmpty()) {
                        // Reset supplier selection
                        supplierCombo.setValue(null);
                        // Reset kategori selection
                        kategoriCombo.setValue(null);
                        // Reset alamat pengiriman
                        alamatPengirimanArea.clear();
                        // Reset keterangan
                        keteranganArea.clear();
                        // Reset tanggal to today
                        tanggalPicker.setValue(java.time.LocalDate.now());
                        // Generate new PO number
                        try {
                            String newNoPO = dbManager.getKodeCounterDAO().previewNextCode("po");
                            noPOField.setText(newNoPO);
                        } catch (Exception ex) {
                            // Keep current PO number if preview fails
                        }
                        System.out.println("Form reset: All PO items deleted, form cleared for new PO");
                    }
                });
            }
            
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : deleteBtn);
            }
        });
        
        barangTable.getColumns().addAll(namaCol, qtyCol, satuanCol, hargaCol, totalCol, aksiCol);
        
        // Add barang form
        HBox addBarangForm = new HBox(10);
        
        // Load barang data for ComboBox
        List<com.mycompany.dindukcapil.models.Barang> barangList = dbManager.getBarangDAO().findAll();
        ComboBox<com.mycompany.dindukcapil.models.Barang> barangCombo = new ComboBox<>();
        barangCombo.setItems(FXCollections.observableArrayList(barangList));
        barangCombo.setPromptText("Pilih Barang");
        barangCombo.setPrefWidth(150);
        barangCombo.setConverter(new javafx.util.StringConverter<com.mycompany.dindukcapil.models.Barang>() {
            @Override
            public String toString(com.mycompany.dindukcapil.models.Barang barang) {
                return barang != null ? barang.getKode() + " - " + barang.getNama() : "";
            }
            
            @Override
            public com.mycompany.dindukcapil.models.Barang fromString(String string) {
                return null;
            }
        });
        
        TextField qtyField = new TextField();
        qtyField.setPromptText("Qty");
        qtyField.setPrefWidth(80);
        
        TextField satuanField = new TextField();
        satuanField.setPromptText("Satuan");
        satuanField.setPrefWidth(80);
        
        TextField hargaField = new TextField();
        hargaField.setPromptText("Harga");
        hargaField.setPrefWidth(100);
        
        // Add input validation to allow large numbers with optional decimal
        hargaField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && !newVal.matches("[0-9]*\\.?[0-9]*")) {
                hargaField.setText(oldVal);
            }
            // Prevent multiple decimal points
            if (newVal != null && newVal.chars().filter(ch -> ch == '.').count() > 1) {
                hargaField.setText(oldVal);
            }
        });
        
        TextField totalField = new TextField();
        totalField.setPromptText("Total");
        totalField.setPrefWidth(100);
        totalField.setEditable(false);
        totalField.setStyle("-fx-background-color: #f5f5f5;");
        
        Button addBtn = new Button("+");
        addBtn.setStyle("-fx-background-color: #007bff; -fx-text-fill: white; -fx-font-weight: bold;");
        
        // Auto calculate total when qty or harga changes
        qtyField.textProperty().addListener((obs, oldVal, newVal) -> calculateTotal(qtyField, hargaField, totalField));
        hargaField.textProperty().addListener((obs, oldVal, newVal) -> calculateTotal(qtyField, hargaField, totalField));
        
        addBtn.setOnAction(e -> {
            if (validateBarangItemNew(barangCombo, qtyField, hargaField)) {
                com.mycompany.dindukcapil.models.Barang selectedBarang = barangCombo.getValue();
                BarangPOItem item = new BarangPOItem(
                    selectedBarang.getKode(),
                    selectedBarang.getNama(),
                    Integer.parseInt(qtyField.getText().trim()),
                    satuanField.getText().trim(),
                    hargaField.getText().trim(),
                    totalField.getText().trim()
                );
                barangTable.getItems().add(item);
                updateTotalPO.run(); // Update total PO
                
                // Clear form
                barangCombo.setValue(null);
                qtyField.clear();
                satuanField.clear();
                hargaField.clear();
                totalField.clear();
            }
        });
        
        addBarangForm.getChildren().addAll(barangCombo, qtyField, satuanField, hargaField, totalField, addBtn);
        
        detailBarangSection.getChildren().addAll(
            UIHelpers.label("Detail Barang"),
            addBarangForm,
            barangTable
        );
        
        // Buttons
        HBox buttonBox = new HBox(10);
        Button buatPOBtn = UIHelpers.successButton("Buat PO");
        Button batalBtn = UIHelpers.dangerButton("Batal");
        buttonBox.getChildren().addAll(buatPOBtn, batalBtn);
        
        // Preview PO number when dialog opens (don't increment counter yet)
        try {
            String noPO = dbManager.getKodeCounterDAO().previewNextCode("po");
            noPOField.setText(noPO);
        } catch (Exception ex) {
            noPOField.setText("PO003"); // fallback
        }
        
        // Form layout
        VBox form = new VBox(15);
        form.getChildren().addAll(
            new HBox(20, 
                new VBox(5, UIHelpers.label("No. PO"), noPOField),
                new VBox(5, UIHelpers.label("Tanggal"), tanggalPicker)
            ),
            new HBox(20,
                 new VBox(5, UIHelpers.label("Supplier"), supplierCombo),
                 new VBox(5, UIHelpers.label("Kategori Utama"), kategoriBox)
             ),
            new VBox(5, UIHelpers.label("Alamat Pengiriman"), alamatPengirimanArea),
            detailBarangSection,
            new VBox(5, UIHelpers.label("Total PO"), totalPOField),
            new VBox(5, UIHelpers.label("Keterangan"), keteranganArea),
            buttonBox
        );
        
        root.getChildren().addAll(
            UIHelpers.h3("Buat Purchase Order Baru"),
            form
        );
        
        Scene scene = new Scene(root, 700, 600);
        dialog.setScene(scene);
        
        final PO[] result = {null};
        
        buatPOBtn.setOnAction(e -> {
            if (validatePOFormNew(supplierCombo, tanggalPicker, barangTable)) {
                try {
                    // Generate actual PO number when saving
                    String actualNoPO = dbManager.getKodeCounterDAO().generateNextCode("po");
                    
                    // Calculate total from all items in table
                    BigDecimal totalPO = BigDecimal.ZERO;
                    for (BarangPOItem item : barangTable.getItems()) {
                        String totalStr = item.getTotal().replaceAll("[^0-9]", "");
                        if (!totalStr.isEmpty()) {
                            totalPO = totalPO.add(new BigDecimal(totalStr));
                        }
                    }
                    
                    PO po = new PO(
                        actualNoPO,
                        tanggalPicker.getValue(),
                        supplierCombo.getValue().getKode(),
                        kategoriCombo.getValue() != null ? kategoriCombo.getValue().getNama() : "UMUM",
                        totalPO,
                        "Pending",
                        alamatPengirimanArea.getText(),
                        null  // createdBy will be null for now, can be set to logged user ID later
                    );
                    
                    dbManager.getPODAO().save(po);
                    
                    // Save PO details for each item
                    for (BarangPOItem item : barangTable.getItems()) {
                        String hargaStr = item.getHarga().replaceAll("[^0-9.]", "");
                        BigDecimal hargaSatuan = new BigDecimal(hargaStr.isEmpty() ? "0" : hargaStr);
                        
                        PODetail detail = new PODetail(
                            actualNoPO,
                            item.getKodeBarang(), // Use actual kode barang from selected item
                            item.getNama(),
                            item.getQty(),
                            hargaSatuan,
                            "", // spesifikasi
                            item.getSatuan()
                        );
                        
                        dbManager.getPoDetailDAO().save(detail);
                    }
                    
                    result[0] = po;
                    
                    UIHelpers.info("Sukses", "Purchase Order berhasil dibuat dengan nomor: " + actualNoPO);
                    dialog.close();
                } catch (Exception ex) {
                    UIHelpers.error("Error", "Gagal membuat PO: " + ex.getMessage());
                }
            }
        });
        
        batalBtn.setOnAction(e -> dialog.close());
        
        dialog.showAndWait();
        return Optional.ofNullable(result[0]);
    }
    
    // Helper class for barang items in PO
    public static class BarangPOItem {
        private String kodeBarang;
        private String nama;
        private Integer qty;
        private String satuan;
        private String harga;
        private String total;
        
        public BarangPOItem(String kodeBarang, String nama, Integer qty, String satuan, String harga, String total) {
            this.kodeBarang = kodeBarang;
            this.nama = nama;
            this.qty = qty;
            this.satuan = satuan;
            this.harga = harga;
            this.total = total;
        }
        
        public String getKodeBarang() { return kodeBarang; }
        public String getNama() { return nama; }
        public Integer getQty() { return qty; }
        public String getSatuan() { return satuan; }
        public String getHarga() { return harga; }
        public String getTotal() { return total; }
    }
    
    public static Optional<KategoriBarang> showKategoriListDialog() {
        Stage dialog = createDialog("Pilih Kategori Barang");
        VBox root = createDialogRoot();
        root.setStyle("-fx-background-color: white;");
        
        // Search field
        TextField searchField = new TextField();
        searchField.setPromptText("Cari kategori...");
        
        // List view for categories
        ListView<KategoriBarang> kategoriList = new ListView<>();
        try {
            DatabaseManager dbManager = DatabaseManager.getInstance();
            List<KategoriBarang> allKategori = dbManager.getKategoriBarangDAO().findAllOrderByNama();
            kategoriList.setItems(FXCollections.observableArrayList(allKategori));
        } catch (Exception e) {
            System.err.println("Error loading kategori: " + e.getMessage());
        }
        kategoriList.setPrefHeight(300);
        
        // Custom cell factory to show display names
        kategoriList.setCellFactory(listView -> new ListCell<KategoriBarang>() {
            @Override
            protected void updateItem(KategoriBarang kategori, boolean empty) {
                super.updateItem(kategori, empty);
                if (empty || kategori == null) {
                    setText(null);
                } else {
                    setText(kategori.getNama());
                }
            }
        });
        
        // Search functionality
        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            try {
                DatabaseManager dbManager = DatabaseManager.getInstance();
                List<KategoriBarang> allKategori = dbManager.getKategoriBarangDAO().findAllOrderByNama();
                
                if (newVal == null || newVal.trim().isEmpty()) {
                    kategoriList.setItems(FXCollections.observableArrayList(allKategori));
                } else {
                    String searchText = newVal.toLowerCase();
                    List<KategoriBarang> filteredKategori = allKategori.stream()
                        .filter(k -> k.getNama().toLowerCase().contains(searchText))
                        .collect(java.util.stream.Collectors.toList());
                    kategoriList.setItems(FXCollections.observableArrayList(filteredKategori));
                }
            } catch (Exception e) {
                System.err.println("Error filtering kategori: " + e.getMessage());
            }
        });
        
        // Buttons
        HBox buttonBox = new HBox(10);
        Button pilihBtn = UIHelpers.successButton("Pilih");
        Button batalBtn = UIHelpers.dangerButton("Batal");
        buttonBox.getChildren().addAll(pilihBtn, batalBtn);
        
        root.getChildren().addAll(
            UIHelpers.h3("Daftar Kategori Barang"),
            UIHelpers.label("Pencarian"), searchField,
            UIHelpers.label("Kategori"), kategoriList,
            buttonBox
        );
        
        Scene scene = new Scene(root, 400, 500);
        dialog.setScene(scene);
        
        final KategoriBarang[] result = {null};
        
        pilihBtn.setOnAction(e -> {
            KategoriBarang selected = kategoriList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                result[0] = selected;
                dialog.close();
            } else {
                UIHelpers.warning("Peringatan", "Silakan pilih kategori terlebih dahulu!");
            }
        });
        
        batalBtn.setOnAction(e -> dialog.close());
        
        // Double click to select
        kategoriList.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                KategoriBarang selected = kategoriList.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    result[0] = selected;
                    dialog.close();
                }
            }
        });
        
        dialog.showAndWait();
        return Optional.ofNullable(result[0]);
    }
    
    public static Optional<KategoriBarang> showTambahKategoriDialog() {
        Stage dialog = createDialog("Tambah Kategori Barang Baru");
        VBox root = createDialogRoot();
        root.setStyle("-fx-background-color: white;");
        
        // Form fields
        TextField namaField = new TextField();
        namaField.setPromptText("Nama kategori");
        namaField.setPrefWidth(300);
        
        TextArea deskripsiArea = new TextArea();
        deskripsiArea.setPromptText("Deskripsi kategori (opsional)");
        deskripsiArea.setPrefRowCount(3);
        deskripsiArea.setPrefWidth(300);
        
        // Buttons
        ButtonPair buttons = createButtonBox();
        HBox buttonBox = buttons.buttonBox;
        Button simpanBtn = buttons.simpanBtn;
        Button batalBtn = buttons.batalBtn;
        
        // Form layout
        VBox form = new VBox(10);
        form.getChildren().addAll(
            UIHelpers.label("Nama Kategori *"), namaField,
            UIHelpers.label("Deskripsi"), deskripsiArea,
            buttonBox
        );
        
        root.getChildren().addAll(
            UIHelpers.h3("Tambah Kategori Barang Baru"),
            form
        );
        
        Scene scene = new Scene(root, 400, 350);
        dialog.setScene(scene);
        
        final KategoriBarang[] result = {null};
        
        simpanBtn.setOnAction(e -> {
            if (validateKategoriForm(namaField)) {
                try {
                    DatabaseManager dbManager = DatabaseManager.getInstance();
                    
                    // Check if kategori already exists
                    if (dbManager.getKategoriBarangDAO().existsByNama(namaField.getText().trim().toUpperCase())) {
                        UIHelpers.warning("Peringatan", "Kategori dengan nama tersebut sudah ada!");
                        return;
                    }
                    
                    KategoriBarang kategori = new KategoriBarang(
                        namaField.getText().trim().toUpperCase(),
                        deskripsiArea.getText().trim()
                    );
                    
                    dbManager.getKategoriBarangDAO().save(kategori);
                    result[0] = kategori;
                    
                    UIHelpers.info("Sukses", "Kategori berhasil ditambahkan: " + kategori.getNama());
                    dialog.close();
                } catch (Exception ex) {
                    UIHelpers.error("Error", "Gagal menyimpan kategori: " + ex.getMessage());
                }
            }
        });
        
        batalBtn.setOnAction(e -> dialog.close());
        
        dialog.showAndWait();
        return Optional.ofNullable(result[0]);
    }
    
    private static void calculateTotal(TextField qtyField, TextField hargaField, TextField totalField) {
        try {
            if (!qtyField.getText().trim().isEmpty() && !hargaField.getText().trim().isEmpty()) {
                int qty = Integer.parseInt(qtyField.getText().trim());
                String hargaStr = hargaField.getText().trim().replaceAll("[^0-9.]", "");
                
                // Validate that there's only one decimal point
                if (hargaStr.chars().filter(ch -> ch == '.').count() > 1) {
                    totalField.clear();
                    return;
                }
                
                BigDecimal harga = new BigDecimal(hargaStr.isEmpty() ? "0" : hargaStr);
                BigDecimal total = harga.multiply(new BigDecimal(qty));
                // Format with thousands separator
                totalField.setText(String.format("Rp %,.0f", total.doubleValue()));
            }
        } catch (NumberFormatException e) {
            totalField.clear();
        }
    }
    
    private static boolean validateBarangItem(TextField nama, TextField qty, TextField harga) {
        if (nama.getText().trim().isEmpty()) {
            UIHelpers.error("Validasi", "Nama barang harus diisi!");
            return false;
        }
        if (qty.getText().trim().isEmpty()) {
            UIHelpers.error("Validasi", "Qty harus diisi!");
            return false;
        }
        if (harga.getText().trim().isEmpty()) {
            UIHelpers.error("Validasi", "Harga harus diisi!");
            return false;
        }
        try {
            Integer.parseInt(qty.getText().trim());
        } catch (NumberFormatException e) {
            UIHelpers.error("Validasi", "Qty harus berupa angka!");
            return false;
        }
        try {
            Double.parseDouble(harga.getText().trim().replaceAll("[^0-9.]", ""));
        } catch (NumberFormatException e) {
            UIHelpers.error("Validasi", "Harga harus berupa angka!");
            return false;
        }
        return true;
    }
    
    private static boolean validateBarangItemNew(ComboBox<com.mycompany.dindukcapil.models.Barang> barangCombo, TextField qtyField, TextField hargaField) {
        if (barangCombo.getValue() == null) {
            UIHelpers.error("Validasi", "Barang harus dipilih!");
            return false;
        }
        if (qtyField.getText().trim().isEmpty()) {
            UIHelpers.error("Validasi", "Qty harus diisi!");
            return false;
        }
        if (hargaField.getText().trim().isEmpty()) {
            UIHelpers.error("Validasi", "Harga harus diisi!");
            return false;
        }
        try {
            Integer.parseInt(qtyField.getText().trim());
        } catch (NumberFormatException e) {
            UIHelpers.error("Validasi", "Qty harus berupa angka!");
            return false;
        }
        try {
            Double.parseDouble(hargaField.getText().trim().replaceAll("[^0-9.]", ""));
        } catch (NumberFormatException e) {
            UIHelpers.error("Validasi", "Harga harus berupa angka!");
            return false;
        }
        return true;
    }
    
    private static boolean validatePOFormNew(ComboBox<Supplier> supplier, DatePicker tanggal, TableView<BarangPOItem> barangTable) {
        if (supplier.getValue() == null) {
            UIHelpers.error("Validasi", "Supplier harus dipilih!");
            return false;
        }
        if (tanggal.getValue() == null) {
            UIHelpers.error("Validasi", "Tanggal harus diisi!");
            return false;
        }
        if (barangTable.getItems().isEmpty()) {
            UIHelpers.error("Validasi", "Minimal harus ada 1 item barang!");
            return false;
        }
        return true;
    }
    
    private static boolean validateBarangForm(TextField nama, ComboBox<KategoriBarang> kategori, TextField stok) {
        if (nama.getText().trim().isEmpty()) {
            UIHelpers.error("Validasi", "Nama barang harus diisi!");
            return false;
        }
        if (kategori.getValue() == null) {
            UIHelpers.error("Validasi", "Kategori harus dipilih!");
            return false;
        }
        if (!stok.getText().trim().isEmpty()) {
            try {
                int stokValue = Integer.parseInt(stok.getText().trim());
                if (stokValue < 0) {
                    UIHelpers.error("Validasi", "Stok tidak boleh negatif!");
                    return false;
                }
            } catch (NumberFormatException e) {
                UIHelpers.error("Validasi", "Stok harus berupa angka!");
                return false;
            }
        }
        return true;
    }
    
    private static boolean validateSupplierForm(TextField nama, TextField kontak) {
        if (nama.getText().trim().isEmpty()) {
            UIHelpers.error("Validasi", "Nama supplier harus diisi!");
            return false;
        }
        if (kontak.getText().trim().isEmpty()) {
            UIHelpers.error("Validasi", "Kontak supplier harus diisi!");
            return false;
        }
        return true;
    }
    
    private static boolean validatePOForm(ComboBox<Supplier> supplier, DatePicker tanggal) {
        if (supplier.getValue() == null) {
            UIHelpers.error("Validasi", "Supplier harus dipilih!");
            return false;
        }
        if (tanggal.getValue() == null) {
            UIHelpers.error("Validasi", "Tanggal harus diisi!");
            return false;
        }
        return true;
    }
    
    private static boolean validateKategoriForm(TextField nama) {
        if (nama.getText() == null || nama.getText().trim().isEmpty()) {
            UIHelpers.warning("Validasi", "Nama kategori harus diisi!");
            nama.requestFocus();
            return false;
        }
        
        if (nama.getText().trim().length() < 3) {
            UIHelpers.warning("Validasi", "Nama kategori minimal 3 karakter!");
            nama.requestFocus();
            return false;
        }
        
        if (nama.getText().trim().length() > 100) {
            UIHelpers.warning("Validasi", "Nama kategori maksimal 100 karakter!");
            nama.requestFocus();
            return false;
        }
        
        return true;
    }
    
    public static void showPrintPreview(String title, String content) {
        Stage dialog = createDialog(title);
        // Set landscape dimensions for preview
        dialog.setWidth(900);
        dialog.setHeight(650);
        
        VBox root = createDialogRoot();
        
        // Create text area for print content with landscape formatting
        TextArea textArea = new TextArea(content);
        textArea.setEditable(false);
        textArea.setWrapText(false); // Disable wrap for landscape format
        textArea.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 11px;");
        
        // Create buttons
        HBox buttonBox = new HBox(10);
        Button printBtn = UIHelpers.primaryButton("🖨️ Print");
        Button closeBtn = UIHelpers.secondaryButton("Tutup");
        
        printBtn.setOnAction(e -> {
            // In a real application, you would integrate with JavaFX printing API
            // For now, just show a message
            UIHelpers.info("Print", "Dokumen akan dikirim ke printer default dalam format landscape");
            dialog.close();
        });
        
        closeBtn.setOnAction(e -> dialog.close());
        
        buttonBox.getChildren().addAll(printBtn, closeBtn);
        buttonBox.setStyle("-fx-alignment: center-right;");
        
        root.getChildren().addAll(
            UIHelpers.h3("Preview Dokumen (Landscape)"),
            textArea,
            buttonBox
        );
        
        VBox.setVgrow(textArea, Priority.ALWAYS);
        
        Scene scene = new Scene(root);
        dialog.setScene(scene);
        dialog.showAndWait();
    }
    
    public static Optional<String> showEditStatusDialog(String currentStatus) {
        Stage dialog = new Stage();
        dialog.setTitle("Edit Status PO");
        dialog.setWidth(400);
        dialog.setHeight(280);
        dialog.setResizable(false);
        dialog.initModality(Modality.APPLICATION_MODAL);
        
        VBox root = new VBox(15);
        root.setStyle("-fx-padding: 20;");
        
        // Current status label
        Label currentLabel = UIHelpers.label("Status saat ini: " + currentStatus);
        
        // Status selection
        ComboBox<String> statusCombo = new ComboBox<>();
        statusCombo.getItems().addAll("Pending", "Approved", "Rejected", "Completed");
        statusCombo.setValue(currentStatus);
        statusCombo.setPrefWidth(200);
        
        // Buttons
        HBox buttonBox = new HBox(10);
        Button saveBtn = UIHelpers.primaryButton("Simpan");
        Button cancelBtn = UIHelpers.secondaryButton("Batal");
        buttonBox.getChildren().addAll(saveBtn, cancelBtn);
        buttonBox.setStyle("-fx-alignment: center;");
        
        root.getChildren().addAll(
            UIHelpers.h3("Edit Status Purchase Order"),
            currentLabel,
            UIHelpers.label("Status baru:"),
            statusCombo,
            buttonBox
        );
        
        final String[] result = {null};
        
        saveBtn.setOnAction(e -> {
            String selectedStatus = statusCombo.getValue();
            System.out.println("Save button clicked! Selected status: " + selectedStatus);
            
            if (selectedStatus != null) {
                result[0] = selectedStatus;
                System.out.println("Status will be changed to: " + selectedStatus);
                dialog.close();
            } else {
                System.out.println("No status selected");
                UIHelpers.warning("Peringatan", "Silakan pilih status terlebih dahulu!");
            }
        });
        
        cancelBtn.setOnAction(e -> {
            System.out.println("Cancel button clicked");
            dialog.close();
        });
        
        Scene scene = new Scene(root);
        dialog.setScene(scene);
        dialog.showAndWait();
        
        System.out.println("Dialog closed, returning result: " + result[0]);
        return result[0] != null ? Optional.of(result[0]) : Optional.empty();
    }
}