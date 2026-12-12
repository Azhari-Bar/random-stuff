
package com.mycompany.dindukcapil.views;

import com.mycompany.dindukcapil.components.UIHelpers;
import com.mycompany.dindukcapil.util.DatabaseManager;
import com.mycompany.dindukcapil.models.*;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.chart.PieChart;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.control.Button;
import javafx.geometry.Pos;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.function.Consumer;

public class DashboardView extends BaseView {
    private DatabaseManager dbManager;
    private Consumer<String> navigationHandler;

    
    public DashboardView(){
        title("Dashboard","Ringkasan sistem pengadaan barang");
        dbManager = DatabaseManager.getInstance();

        // Create UI with placeholder data first
        HBox cards = new HBox(12,
                stat("Total Barang", "Loading...", Color.web("#3B82F6")),
                stat("PO Aktif", "Loading...", Color.web("#10B981")),
                stat("Total Supplier", "Loading...", Color.web("#F59E0B")),
                stat("Stok Rendah", "Loading...", Color.web("#EF4444"))
        );

        HBox row = new HBox(12, createPlaceholderPieCard(), createPlaceholderActivityCard());

        HBox quick = new HBox(12,
                listCard("Stok Menipis", new String[][]{{"Loading...", ""}}),
                listCard("Supplier Aktif", new String[][]{{"Loading...", ""}}),
                listCard("Kategori Terpopuler", new String[][]{{"Loading...", ""}})
        );

        // Add quick action buttons
        HBox quickActions = createQuickActionButtons();
        
        // Add refresh button
        Button refreshBtn = UIHelpers.primaryButton("🔄 Refresh Data");
        refreshBtn.setOnAction(e -> loadDataAsync());
        HBox refreshBox = new HBox(refreshBtn);
        refreshBox.setAlignment(Pos.CENTER_RIGHT);
        
        root.getChildren().addAll(refreshBox, cards, row, quick, quickActions);
        
        // Load data asynchronously after UI is created
        loadDataAsync();
    }
    
    // Method to set navigation handler from App.java
    public void setNavigationHandler(Consumer<String> handler) {
        this.navigationHandler = handler;
    }
    
    // Method to refresh dashboard data
    public void refreshData() {
        loadDataAsync();
    }
    


    private VBox stat(String label,String value, Color accent){
        VBox box = UIHelpers.card();
        box.setBorder(new Border(new BorderStroke(accent, BorderStrokeStyle.SOLID, new CornerRadii(12,false), new BorderWidths(0,0,0,4))));
        Text l = UIHelpers.mutedText(label); l.setStyle("-fx-font-size:12px");
        Text v = new Text(value); v.setFill(Color.web("#111827")); v.setStyle("-fx-font-weight:700;-fx-font-size:24px");
        box.getChildren().addAll(l, v);
        return box;
    }

    private VBox pieCard(){
        VBox box = UIHelpers.card();
        box.getChildren().add(UIHelpers.h3("Stok Berdasarkan Kategori"));
        
        PieChart chart = new PieChart();
        try {
            List<Barang> barangList = dbManager.getBarangDAO().findAll();
            Map<String, Integer> kategoriCount = barangList.stream()
                .collect(Collectors.groupingBy(
                    barang -> barang.getKategori(),
                    Collectors.summingInt(barang -> barang.getStok())
                ));
            
            chart.setData(FXCollections.observableArrayList(
                kategoriCount.entrySet().stream()
                    .map(entry -> new PieChart.Data(entry.getKey(), entry.getValue()))
                    .collect(Collectors.toList())
            ));
        } catch (Exception e) {
            // Fallback data
            chart.setData(FXCollections.observableArrayList(
                new PieChart.Data("Alat Tulis Kantor",45),
                new PieChart.Data("Elektronik",23),
                new PieChart.Data("Peralatan Kantor",18),
                new PieChart.Data("Furniture",12)
            ));
        }
        
        chart.setLegendVisible(true); chart.setLabelsVisible(false); chart.setMinHeight(260);
        box.getChildren().add(chart);
        return box;
    }

    private VBox activityCard(){
        VBox box = UIHelpers.card();
        box.getChildren().add(UIHelpers.h3("Aktivitas Terbaru"));
        
        try {
            List<PO> recentPOs = dbManager.getPODAO().findRecentPOs(5);
            if (recentPOs.isEmpty()) {
                Text emptyText = new Text("Belum ada aktivitas");
                emptyText.setFill(Color.web("#6B7280"));
                emptyText.setStyle("-fx-font-size:14px; -fx-font-style: italic;");
                box.getChildren().add(emptyText);
            } else {
                VBox activities = new VBox(8);
                for (PO po : recentPOs) {
                    String title = "PO " + po.getNo();
                    String desc = "Supplier: " + po.getSupplier();
                    String time = po.getCreatedAt() != null ? 
                        po.getCreatedAt().toLocalDate().toString() : "";
                    Color color = getStatusColor(po.getStatus());
                    activities.getChildren().add(activity(title, desc, time, color));
                }
                box.getChildren().add(activities);
            }
        } catch (Exception e) {
            System.err.println("Error loading recent activities: " + e.getMessage());
            Text errorText = new Text("Error loading activities");
            errorText.setFill(Color.web("#EF4444"));
            errorText.setStyle("-fx-font-size:14px; -fx-font-style: italic;");
            box.getChildren().add(errorText);
        }
        
        return box;
    }
    
    private Color getStatusColor(String status) {
        if (status == null) return Color.web("#6B7280");
        switch (status.toLowerCase()) {
            case "pending": return Color.web("#F59E0B");
            case "approved": return Color.web("#10B981");
            case "rejected": return Color.web("#EF4444");
            default: return Color.web("#6B7280");
        }
    }

    private HBox activity(String title,String desc,String time, Color color){
        HBox row = new HBox(12);
        row.setPadding(new Insets(8));
        row.setBackground(new Background(new BackgroundFill(Color.web("#F9FAFB"), new CornerRadii(8), Insets.EMPTY)));
        var dot = new com.mycompany.dindukcapil.components.CircleIcon("•", color, 28);
        VBox texts = new VBox(2);
        var t = new Text(title); t.setFill(Color.web("#111827")); t.setStyle("-fx-font-size:13px;-fx-font-weight:600");
        var d = UIHelpers.mutedText(desc); d.setStyle("-fx-font-size:12px");
        texts.getChildren().addAll(t,d);
        var ts = UIHelpers.mutedText(time); ts.setStyle("-fx-font-size:11px");
        row.getChildren().addAll(dot, texts, UIHelpers.spacer(), ts);
        return row;
    }

    private VBox listCard(String title, String[][] rows){
        VBox box = UIHelpers.card();
        box.getChildren().add(UIHelpers.h3(title));
        VBox list = new VBox(6);
        for(String[] r: rows){
            HBox line = new HBox(8);
            var a = UIHelpers.mutedText(r[0]); a.setStyle("-fx-font-size:12px");
            var b = new Text(r[1]); 
            // Use default color if color not provided
            String color = (r.length > 2 && r[2] != null && !r[2].isEmpty()) ? r[2] : "#111827";
            b.setFill(Color.web(color)); 
            b.setStyle("-fx-font-size:12px;-fx-font-weight:600");
            line.getChildren().addAll(a, UIHelpers.spacer(), b); list.getChildren().add(line);
        }
        box.getChildren().add(list); return box;
    }
    
    private VBox createPlaceholderPieCard() {
        VBox box = UIHelpers.card();
        box.getChildren().add(UIHelpers.h3("Stok Berdasarkan Kategori"));
        
        PieChart chart = new PieChart();
        chart.setData(FXCollections.observableArrayList(
            new PieChart.Data("Loading...", 1)
        ));
        chart.setLegendVisible(true); 
        chart.setLabelsVisible(false); 
        chart.setMinHeight(260);
        box.getChildren().add(chart);
        return box;
    }
    
    private VBox createPlaceholderActivityCard() {
        VBox box = UIHelpers.card();
        box.getChildren().add(UIHelpers.h3("Aktivitas Terbaru"));
        Text loadingText = new Text("Loading activities...");
        loadingText.setFill(Color.web("#6B7280"));
        box.getChildren().add(loadingText);
        return box;
    }
    
    private HBox createQuickActionButtons() {
        VBox quickCard = UIHelpers.card();
        quickCard.getChildren().add(UIHelpers.h3("Aksi Cepat"));
        
        HBox buttonRow1 = new HBox(12);
        buttonRow1.setAlignment(Pos.CENTER);
        
        Button buatPOBtn = UIHelpers.primaryButton("🛒 Buat PO");
        buatPOBtn.setOnAction(e -> navigateToSection("po"));
        
        Button tambahBarangBtn = UIHelpers.successButton("📦 Tambah Barang");
        tambahBarangBtn.setOnAction(e -> navigateToSection("master"));
        
        Button penerimaanBtn = UIHelpers.secondaryButton("🚚 Penerimaan");
        penerimaanBtn.setOnAction(e -> navigateToSection("penerimaan"));
        
        Button pengeluaranBtn = UIHelpers.warnButton("📤 Pengeluaran");
        pengeluaranBtn.setOnAction(e -> navigateToSection("pengeluaran"));
        
        buttonRow1.getChildren().addAll(buatPOBtn, tambahBarangBtn, penerimaanBtn, pengeluaranBtn);
        
        HBox buttonRow2 = new HBox(12);
        buttonRow2.setAlignment(Pos.CENTER);
        
        Button laporanBtn = UIHelpers.dangerButton("📊 Lihat Laporan");
        laporanBtn.setOnAction(e -> navigateToSection("laporan"));
        
        buttonRow2.getChildren().add(laporanBtn);
        
        VBox buttonContainer = new VBox(8, buttonRow1, buttonRow2);
        buttonContainer.setAlignment(Pos.CENTER);
        quickCard.getChildren().add(buttonContainer);
        
        HBox container = new HBox(quickCard);
        container.setAlignment(Pos.CENTER);
        return container;
    }
    
    private void navigateToSection(String sectionId) {
        if (navigationHandler != null) {
            navigationHandler.accept(sectionId);
        } else {
            System.out.println("Navigation to: " + sectionId);
        }
    }
    
    private void loadDataAsync() {
        try {
            System.out.println("Loading dashboard data...");
            
            // Update the dashboard with real data
            root.getChildren().clear();
            
            // Create updated cards with real data
            HBox cards = new HBox(12,
                    stat("Total Barang", getTotalBarang(), Color.web("#3B82F6")),
                    stat("PO Aktif", getPOAktif(), Color.web("#10B981")),
                    stat("Total Supplier", getTotalSupplier(), Color.web("#F59E0B")),
                    stat("Stok Rendah", getStokRendah(), Color.web("#EF4444"))
            );

            HBox row = new HBox(12, pieCard(), activityCard());

            HBox quick = new HBox(12,
                    listCard("Stok Menipis", getStokMenipis()),
                    listCard("Supplier Aktif", getSupplierAktif()),
                    listCard("Kategori Terpopuler", getKategoriTerpopuler())
            );

            root.getChildren().addAll(cards, row, quick);
            
            System.out.println("Dashboard data loading completed");
        } catch (Exception e) {
            System.err.println("Error loading dashboard data: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // Helper methods untuk mengambil data dari database
    private String getTotalBarang() {
        try {
            List<Barang> barangList = dbManager.getBarangDAO().findAll();
            return String.valueOf(barangList.size());
        } catch (Exception e) {
            return "0";
        }
    }
    
    private String getPOAktif() {
        try {
            List<PO> poList = dbManager.getPODAO().findByStatus("Pending");
            return String.valueOf(poList.size());
        } catch (Exception e) {
            return "0";
        }
    }
    
    private String getTotalSupplier() {
        try {
            List<Supplier> supplierList = dbManager.getSupplierDAO().findAll();
            return String.valueOf(supplierList.size());
        } catch (Exception e) {
            return "0";
        }
    }
    
    private String getStokRendah() {
        try {
            List<Barang> lowStockItems = dbManager.getBarangDAO().findLowStock(10);
            return String.valueOf(lowStockItems.size());
        } catch (Exception e) {
            return "0";
        }
    }
    
    private String[][] getStokMenipis() {
        try {
            List<Barang> lowStockItems = dbManager.getBarangDAO().findLowStock(10);
            return lowStockItems.stream()
                .limit(3)
                .map(barang -> new String[]{
                    barang.getNama(),
                    barang.getStok() + " pcs",
                    barang.getStok() < 5 ? "#DC2626" : "#F59E0B"
                })
                .toArray(String[][]::new);
        } catch (Exception e) {
            return new String[][]{{"Tidak ada data","0 pcs","#6B7280"}};
        }
    }
    
    private String[][] getSupplierAktif() {
        try {
            List<Supplier> suppliers = dbManager.getSupplierDAO().findAll();
            return suppliers.stream()
                .limit(3)
                .map(supplier -> new String[]{
                    supplier.getNama(),
                    "Aktif",
                    "#059669"
                })
                .toArray(String[][]::new);
        } catch (Exception e) {
            return new String[][]{{"Tidak ada data","0","#6B7280"}};
        }
    }
    
    private String[][] getKategoriTerpopuler() {
        try {
            List<Barang> barangList = dbManager.getBarangDAO().findAll();
            Map<String, Long> kategoriCount = barangList.stream()
                .collect(Collectors.groupingBy(
                    barang -> barang.getKategori(),
                    Collectors.counting()
                ));
            
            long total = kategoriCount.values().stream().mapToLong(Long::longValue).sum();
            
            return kategoriCount.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(3)
                .map(entry -> new String[]{
                    entry.getKey(),
                    String.format("%.0f%%", (entry.getValue() * 100.0 / total)),
                    "#2563EB"
                })
                .toArray(String[][]::new);
        } catch (Exception e) {
            return new String[][]{{"Tidak ada data","0%","#6B7280"}};
        }
    }
}
