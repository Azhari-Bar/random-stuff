
package com.mycompany.dindukcapil;

import com.mycompany.dindukcapil.components.UIHelpers;
import com.mycompany.dindukcapil.views.*;
import com.mycompany.dindukcapil.models.Barang;
import com.mycompany.dindukcapil.models.Supplier;
import com.mycompany.dindukcapil.dao.BarangDAO;
import com.mycompany.dindukcapil.dao.SupplierDAO;
import com.mycompany.dindukcapil.dao.KodeCounterDAO;
import com.mycompany.dindukcapil.util.DatabaseManager;
import com.mycompany.dindukcapil.service.AuthService;
import jakarta.persistence.EntityManager;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.effect.DropShadow;
import javafx.stage.Stage;

public class App extends Application {
    private StackPane rootStack;
    private BorderPane shell;

    private DashboardView dashboardView;
    private MasterDataView masterDataView;
    private PurchaseOrderView poView;
    private PenerimaanView penerimaanView;
    private PengeluaranView pengeluaranView;
    private LaporanView laporanView;

    private final ToggleGroup navGroup = new ToggleGroup();

    @Override
    public void start(Stage stage) {
        rootStack = new StackPane();
        rootStack.setBackground(new Background(new BackgroundFill(
                new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#1E3A8A")),
                        new Stop(0.5, Color.web("#3B82F6")),
                        new Stop(1, Color.web("#1E40AF"))), CornerRadii.EMPTY, Insets.EMPTY)));

        var login = buildLoginCard();
        shell = buildShell();
        shell.setVisible(false);
        rootStack.getChildren().addAll(shell, login);

        Scene scene = new Scene(rootStack, 1200, 800);
        stage.setTitle("Sistem Pengadaan Barang");
        stage.setScene(scene);
        stage.setResizable(true);
        stage.centerOnScreen();
        stage.setAlwaysOnTop(true);
        stage.show();
        stage.toFront();
        stage.requestFocus();
        stage.setAlwaysOnTop(false);
    }

    private Pane buildLoginCard() {
        VBox card = new VBox(16);
        card.setPadding(new Insets(24));
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(420);
        card.setBackground(UIHelpers.cardBg());
        card.setBorder(UIHelpers.cardBorder());
        card.setEffect(UIHelpers.cardShadow());

        var icon = new com.mycompany.dindukcapil.components.CircleIcon("📦", Color.web("#1E40AF"), 64);
        var title = UIHelpers.titleText("Sistem Pengadaan", 22);
        var subtitle = UIHelpers.mutedText("Silakan masuk dengan akun Anda");

        var user = UIHelpers.inputText("Masukkan username");
        var pass = UIHelpers.inputPassword("Masukkan password");
        var btn = UIHelpers.primaryButton("Masuk");
        btn.setMaxWidth(Double.MAX_VALUE);
        
        // Update login action untuk menggunakan AuthService
        btn.setOnAction(e -> {
            String username = user.getText();
            String password = pass.getText();
            
            // Validasi input
            if (username.trim().isEmpty() || password.trim().isEmpty()) {
                UIHelpers.error("Error", "Username dan password harus diisi!");
                return;
            }
            
            // Disable button sementara
            btn.setDisable(true);
            btn.setText("Memproses...");
            
            try {
                // Lakukan autentikasi
                AuthService authService = AuthService.getInstance();
                boolean loginSuccess = authService.login(username, password);
                
                if (loginSuccess) {
                    // Login berhasil
                    shell.setVisible(true);
                    rootStack.getChildren().get(1).setVisible(false);
                    showSection("dashboard");
                    
                    // Reset form
                    user.clear();
                    pass.clear();
                } else {
                    // Login gagal
                    UIHelpers.error("Login Gagal", "Username atau password salah!\nSilakan coba lagi.");
                }
            } catch (Exception ex) {
                UIHelpers.error("Error", "Terjadi kesalahan saat login:\n" + ex.getMessage());
                ex.printStackTrace();
            } finally {
                // Enable button kembali
                btn.setDisable(false);
                btn.setText("Masuk");
            }
        });

        VBox form = new VBox(12, UIHelpers.label("Username"), user, UIHelpers.label("Password"), pass, btn);
        card.getChildren().addAll(icon, title, subtitle, form);
        VBox container = new VBox(card);
        container.setAlignment(Pos.CENTER);
        container.setPadding(new Insets(32));
        return container;
    }

    private BorderPane buildShell() {
        BorderPane bp = new BorderPane();
        bp.setTop(buildHeader());
        HBox main = new HBox();
        Node sidebar = buildSidebar();
        Node content = buildContent();
        HBox.setHgrow(content, Priority.ALWAYS);
        main.getChildren().addAll(sidebar, content);
        bp.setCenter(main);
        return bp;
    }

    private Node buildHeader() {
        HBox left = new HBox(10);
        left.setAlignment(Pos.CENTER_LEFT);
        var appIcon = new com.mycompany.dindukcapil.components.SquareIcon("📦", Color.web("#1E40AF"), 40);
        var title = UIHelpers.titleText("Sistem Pengadaan Barang", 18);
        left.getChildren().addAll(appIcon, title);

        HBox right = new HBox(10);
        right.setAlignment(Pos.CENTER_RIGHT);
        var userPill = UIHelpers.pill("Admin", Color.web("#1E40AF"), Color.web("#DBEAFE"));
        Button logout = UIHelpers.ghostDanger("Keluar");
        logout.setOnAction(e -> { shell.setVisible(false); rootStack.getChildren().get(1).setVisible(true); });
        right.getChildren().addAll(userPill, logout);

        HBox header = new HBox(16, left, new Pane(), right);
        HBox.setHgrow(header.getChildren().get(1), Priority.ALWAYS);
        header.setPadding(new Insets(12, 24, 12, 24));
        header.setBackground(new Background(new BackgroundFill(
                new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#FFFFFF")),
                        new Stop(1, Color.web("#F8FAFC"))), CornerRadii.EMPTY, Insets.EMPTY)));
        header.setBorder(new Border(new BorderStroke(Color.web("#E2E8F0"), BorderStrokeStyle.SOLID, CornerRadii.EMPTY, new BorderWidths(0,0,1,0))));
        header.setEffect(new DropShadow(4, Color.rgb(0,0,0,0.05)));
        return header;
    }

    private Node buildSidebar() {
       VBox nav = new VBox(4);
        nav.setPadding(new Insets(20));
        nav.setPrefWidth(240);
        nav.setBackground(new Background(new BackgroundFill(
                new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#1E40AF")),
                        new Stop(0.5, Color.web("#3B82F6")),
                        new Stop(1, Color.web("#1D4ED8"))), CornerRadii.EMPTY, Insets.EMPTY)));
        nav.setBorder(UIHelpers.rightBorder());

        nav.getChildren().addAll(
                navButton("Dashboard", "dashboard", "🛠"),
                navButton("Master Data", "master", "💾"),
                navButton("Purchase Order", "po", "🛒"),
                navButton("Penerimaan Barang", "penerimaan", "🚚"),
                navButton("Pengeluaran Barang", "pengeluaran", "📦"),
                navButton("Laporan", "laporan", "📊")
        );
        return nav;
    }

    private ToggleButton navButton(String label, String sectionId, String emoji) {
        ToggleButton b = new ToggleButton(emoji + "  " + label);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setToggleGroup(navGroup);
        b.setAlignment(Pos.CENTER_LEFT);
        b.setPadding(new Insets(12,16,12,16));
        b.setBackground(new Background(new BackgroundFill(Color.TRANSPARENT, new CornerRadii(10), Insets.EMPTY)));
        b.setTextFill(Color.web("#E2E8F0")); // Set text color
        b.setStyle("-fx-font-size: 14px; -fx-font-weight: 500; -fx-cursor: hand;"); // Set font styling
        b.setOnAction(e -> showSection(sectionId));
        b.selectedProperty().addListener((o, ov, nv) -> {
            if (nv) {
                 b.setBackground(new Background(new BackgroundFill(Color.web("#FFFFFF"), new CornerRadii(10), Insets.EMPTY)));
                 b.setTextFill(Color.web("#1E40AF"));
                 b.setStyle("-fx-font-size: 14px; -fx-font-weight: 600; -fx-cursor: hand;");
             } else {
                 b.setBackground(UIHelpers.transparentBg());
                 b.setTextFill(Color.web("#E2E8F0"));
                 b.setStyle("-fx-font-size: 14px; -fx-font-weight: 500; -fx-cursor: hand;");
             }
        });
        if (sectionId.equals("dashboard")) b.setSelected(true);
        return b;
    }

    private VBox container;
    private ScrollPane scrollPane;
    
    private Node buildContent() {
        container = new VBox();
        container.setPadding(new Insets(24));
        container.setBackground(new Background(new BackgroundFill(Color.web("#FFFFFF"), CornerRadii.EMPTY, Insets.EMPTY)));

        // Initialize DatabaseManager once at startup
        try {
            com.mycompany.dindukcapil.util.DatabaseManager dbManager = com.mycompany.dindukcapil.util.DatabaseManager.getInstance();
            System.out.println("DatabaseManager initialized successfully");
            
            // Sample data initialization removed - only user-added data will be shown
        } catch (Exception e) {
            System.err.println("Failed to initialize DatabaseManager: " + e.getMessage());
            e.printStackTrace();
        }

        // Initialize only dashboard view initially
        dashboardView = new DashboardView();
        container.getChildren().add(dashboardView.getRoot());
        
        scrollPane = new ScrollPane(container);
        return scrollPane;
    }

    private void showSection(String id) {
        // Clear container and add only the selected view
        container.getChildren().clear();
        
        switch (id) {
            case "dashboard" -> {
                if (dashboardView == null) {
                    dashboardView = new DashboardView();
                    // Set navigation handler untuk quick action buttons
                    dashboardView.setNavigationHandler(this::showSection);
                }
                // Refresh dashboard data setiap kali dibuka
                refreshDashboard();
                container.getChildren().add(dashboardView.getRoot());
            }
            case "master" -> {
                if (masterDataView == null) masterDataView = new MasterDataView();
                // Refresh master data setiap kali dibuka
                refreshMasterData();
                container.getChildren().add(masterDataView.getRoot());
            }
            case "po" -> {
                if (poView == null) {
                    poView = new PurchaseOrderView();
                    // Setup callback untuk refresh PO list di penerimaan view ketika status berubah
                    poView.setOnStatusChanged(() -> refreshPenerimaanView());
                }
                container.getChildren().add(poView.getRoot());
            }
            case "penerimaan" -> {
                if (penerimaanView == null) {
                    penerimaanView = new PenerimaanView();
                    // Setup callback untuk real-time refresh master data
                    penerimaanView.setOnTransactionComplete(() -> refreshMasterDataFromTransaction());
                }
                container.getChildren().add(penerimaanView.getRoot());
            }
            case "pengeluaran" -> {
                if (pengeluaranView == null) {
                    pengeluaranView = new PengeluaranView();
                    // Setup callback untuk real-time refresh master data
                    pengeluaranView.setOnTransactionComplete(() -> refreshMasterDataFromTransaction());
                }
                container.getChildren().add(pengeluaranView.getRoot());
            }
            case "laporan" -> {
                if (laporanView == null) {
                    laporanView = new LaporanView();
                    // Setup callback untuk real-time refresh laporan data
                    laporanView.setOnTransactionComplete(() -> refreshMasterDataFromTransaction());
                }
                container.getChildren().add(laporanView.getRoot());
            }
        }
        
        // Reset scroll position to top
        scrollPane.setVvalue(0);
    }
    
    private void refreshDashboard() {
        if (dashboardView != null) {
            System.out.println("Refreshing dashboard data...");
            dashboardView.refreshData();
        }
    }
    
    private void refreshMasterData() {
        if (masterDataView != null) {
            System.out.println("Refreshing master data...");
            masterDataView.refreshAllData();
        }
    }
    
    // Method untuk refresh master data dari halaman lain (dipanggil setelah transaksi)
    public void refreshMasterDataFromTransaction() {
        refreshMasterData();
        refreshDashboard(); // Refresh dashboard juga karena stok berubah
        refreshPenerimaanView(); // Refresh PO list di penerimaan view
        refreshLaporanView(); // Refresh laporan view untuk data stok terbaru
    }
    
    private void refreshPenerimaanView() {
        if (penerimaanView != null) {
            System.out.println("Refreshing penerimaan view PO list...");
            penerimaanView.refreshPOList();
        }
    }
    
    private void refreshLaporanView() {
        if (laporanView != null) {
            System.out.println("Refreshing laporan view data...");
            laporanView.refreshAllData();
        }
    }



    public static void main(String[] args) {
        // Check if cleanup argument is provided
        if (args.length > 0 && "--clean-podetails".equals(args[0])) {
            cleanPODetails();
            return;
        }
        launch(args);
    }
    
    private static void cleanPODetails() {
        try {
            System.out.println("Starting PODetail cleanup...");
            
            DatabaseManager dbManager = DatabaseManager.getInstance();
            
            // Show current PODetail count
            java.util.List<com.mycompany.dindukcapil.models.PODetail> allPODetails = dbManager.getPoDetailDAO().findAll();
            System.out.println("Current PODetail records: " + allPODetails.size());
            
            if (allPODetails.size() > 0) {
                System.out.println("\nCurrent PODetail records:");
                for (com.mycompany.dindukcapil.models.PODetail detail : allPODetails) {
                    System.out.println("- PO: " + detail.getPoNo() + ", Item: " + detail.getNamaBarang() + ", Qty: " + detail.getJumlah());
                }
                
                // Clean all PODetail data
                com.mycompany.dindukcapil.util.DatabaseCleaner cleaner = new com.mycompany.dindukcapil.util.DatabaseCleaner();
                cleaner.cleanAllPODetails();
                
                // Verify cleanup
                java.util.List<com.mycompany.dindukcapil.models.PODetail> remainingPODetails = dbManager.getPoDetailDAO().findAll();
                System.out.println("\nRemaining PODetail records after cleanup: " + remainingPODetails.size());
                
                if (remainingPODetails.size() == 0) {
                    System.out.println("✓ All PODetail data successfully cleaned!");
                } else {
                    System.out.println("⚠ Some PODetail records still remain:");
                    for (com.mycompany.dindukcapil.models.PODetail detail : remainingPODetails) {
                        System.out.println("- PO: " + detail.getPoNo() + ", Item: " + detail.getNamaBarang());
                    }
                }
            } else {
                System.out.println("No PODetail records found. Database is already clean.");
            }
            
        } catch (Exception e) {
            System.err.println("Error during cleanup: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
