package com.mycompany.dindukcapil.util;

import com.mycompany.dindukcapil.models.PO;
import com.mycompany.dindukcapil.models.PODetail;
import com.mycompany.dindukcapil.models.Kartu;
import com.mycompany.dindukcapil.models.Barang;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.util.CellRangeAddress;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.awt.Desktop;

public class ExcelTemplateManager {
    
    public static void exportPOToExcel(PO po, List<PODetail> poDetails) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Simpan PO sebagai Excel");
        fileChooser.setInitialFileName("PO_" + po.getNo() + ".xlsx");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Excel Files", "*.xlsx")
        );
        
        File file = fileChooser.showSaveDialog(new Stage());
        if (file != null) {
            try {
                createExcelFromTemplate(po, poDetails, file);
                
                // Open file automatically
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(file);
                }
                
                System.out.println("Excel file created successfully: " + file.getName());
            } catch (Exception e) {
                System.err.println("Error creating Excel file: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
    
    private static void createExcelFromTemplate(PO po, List<PODetail> poDetails, File file) throws IOException {
        // Load template from resources
        InputStream templateStream = ExcelTemplateManager.class.getResourceAsStream("/templates/template_po.xlsx");
        if (templateStream == null) {
            throw new IOException("Template file not found: /templates/template_po.xlsx");
        }
        
        Workbook workbook = new XSSFWorkbook(templateStream);
        Sheet sheet = workbook.getSheetAt(0); // Use first sheet from template
        
        // Add current date with Purwokerto to row 2 column D (3 in 0-indexed)
         fillCellValue(sheet, 1, 3, "Purwokerto, " + new java.text.SimpleDateFormat("dd/MM/yyyy").format(new java.util.Date()));
        
        // Find where to insert data in template
        // Look for specific cells or patterns in template to fill data
        
        // Fill item data starting from row 14 (13 in 0-indexed) based on updated template
        int dataStartRow = 13; // Row 14 (0-indexed)
        for (int i = 0; i < poDetails.size(); i++) {
            PODetail detail = poDetails.get(i);
            int currentRow = dataStartRow + i;
            
            fillCellValue(sheet, currentRow, 0, String.valueOf(i + 1)); // No at column A
            fillCellValue(sheet, currentRow, 1, detail.getNamaBarang()); // Nama Barang at column B
            fillCellValue(sheet, currentRow, 2, detail.getSatuan() != null ? detail.getSatuan() : "Unit"); // Satuan at column C
            fillCellValue(sheet, currentRow, 3, String.valueOf(detail.getJumlah())); // Jumlah Permintaan at column D
            // Column E (Jumlah yang disetujui) dibiarkan kosong sesuai instruksi
        }
         
         // Close template stream
         templateStream.close();
        
        // Write to file
        try (FileOutputStream fileOut = new FileOutputStream(file)) {
            workbook.write(fileOut);
        }
        
        workbook.close();
    }
    
    public static void exportPenerimaanToExcel(List<Kartu> penerimaanData, String kodeBarang, Barang barang) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Simpan Laporan Penerimaan sebagai Excel");
        fileChooser.setInitialFileName("Penerimaan_" + kodeBarang + ".xlsx");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Excel Files", "*.xlsx")
        );
        
        File file = fileChooser.showSaveDialog(new Stage());
        if (file != null) {
            try {
                createPenerimaanExcelFromTemplate(penerimaanData, kodeBarang, barang, file);
                
                // Open file automatically
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(file);
                }
                
                System.out.println("Excel file created successfully: " + file.getName());
            } catch (Exception e) {
                System.err.println("Error creating Excel file: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
    
    public static void exportPengeluaranToExcel(List<Kartu> pengeluaranData, String kodeBarang, Barang barang) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Simpan Laporan Pengeluaran sebagai Excel");
        fileChooser.setInitialFileName("Pengeluaran_" + kodeBarang + ".xlsx");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Excel Files", "*.xlsx")
        );
        
        File file = fileChooser.showSaveDialog(new Stage());
        if (file != null) {
            try {
                createPengeluaranExcelFromTemplate(pengeluaranData, kodeBarang, barang, file);
                
                // Open file automatically
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(file);
                }
                
                System.out.println("Excel file created successfully: " + file.getName());
            } catch (Exception e) {
                System.err.println("Error creating Excel file: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
    
    private static void createPenerimaanExcelFromTemplate(List<Kartu> penerimaanData, String kodeBarang, Barang barang, File file) throws IOException {
        // Load template from resources
        InputStream templateStream = ExcelTemplateManager.class.getResourceAsStream("/templates/template_penerimaan.xlsx");
        if (templateStream == null) {
            throw new IOException("Template file not found: /templates/template_penerimaan.xlsx");
        }
        
        Workbook workbook = new XSSFWorkbook(templateStream);
        Sheet sheet = workbook.getSheetAt(0); // Use first sheet from template
        
        // Add current date with Purwokerto to row 2 column D (3 in 0-indexed)
        fillCellValue(sheet, 1, 3, "Purwokerto, " + new java.text.SimpleDateFormat("dd/MM/yyyy").format(new java.util.Date()));
        
        // Fill header information if needed
        // You can add code here to fill header data like kode barang, nama barang, etc.
        
        // Fill item data starting from row 14 (13 in 0-indexed)
        int dataStartRow = 13; // Row 14 (0-indexed)
        int rowIndex = 0;
        for (int i = 0; i < penerimaanData.size(); i++) {
            Kartu kartu = penerimaanData.get(i);
            if (kartu.getMasuk() != null && kartu.getMasuk() > 0) { // Only penerimaan records
                int currentRow = dataStartRow + rowIndex;
                
                // Get barang name from database using kode barang from kartu
                String namaBarang = "";
                if (kartu.getKodeBarang() != null) {
                    try {
                        var dbManager = com.mycompany.dindukcapil.util.DatabaseManager.getInstance();
                        var barangFromDB = dbManager.getBarangDAO().findByKode(kartu.getKodeBarang());
                        if (barangFromDB != null) {
                            namaBarang = barangFromDB.getNama();
                        }
                    } catch (Exception e) {
                        System.err.println("Error getting barang name: " + e.getMessage());
                    }
                }
                
                fillCellValue(sheet, currentRow, 0, String.valueOf(rowIndex + 1)); // No
                fillCellValue(sheet, currentRow, 1, namaBarang); // Nama Barang
                fillCellValue(sheet, currentRow, 2, "Unit"); // Satuan
                fillCellValue(sheet, currentRow, 3, String.valueOf(kartu.getMasuk())); // Jumlah Masuk
                rowIndex++;
            }
        }
         
         // Close template stream
         templateStream.close();
        
        // Write to file
        try (FileOutputStream fileOut = new FileOutputStream(file)) {
            workbook.write(fileOut);
        }
        
        workbook.close();
    }
    
    private static void createPengeluaranExcelFromTemplate(List<Kartu> pengeluaranData, String kodeBarang, Barang barang, File file) throws IOException {
        // Load template from resources
        InputStream templateStream = ExcelTemplateManager.class.getResourceAsStream("/templates/template_pengeluaran.xlsx");
        if (templateStream == null) {
            throw new IOException("Template file not found: /templates/template_pengeluaran.xlsx");
        }
        
        Workbook workbook = new XSSFWorkbook(templateStream);
        Sheet sheet = workbook.getSheetAt(0); // Use first sheet from template
        
        // Add current date with Purwokerto to row 2 column D (3 in 0-indexed)
        fillCellValue(sheet, 1, 3, "Purwokerto, " + new java.text.SimpleDateFormat("dd/MM/yyyy").format(new java.util.Date()));
        
        // Fill header information if needed
        // You can add code here to fill header data like kode barang, nama barang, etc.
        
        // Fill item data starting from row 14 (13 in 0-indexed)
        int dataStartRow = 13; // Row 14 (0-indexed)
        int rowIndex = 0;
        for (int i = 0; i < pengeluaranData.size(); i++) {
            Kartu kartu = pengeluaranData.get(i);
            if (kartu.getKeluar() != null && kartu.getKeluar() > 0) { // Only pengeluaran records
                int currentRow = dataStartRow + rowIndex;
                
                // Get barang name from database using kode barang from kartu
                String namaBarang = "";
                if (kartu.getKodeBarang() != null) {
                    try {
                        var dbManager = com.mycompany.dindukcapil.util.DatabaseManager.getInstance();
                        var barangFromDB = dbManager.getBarangDAO().findByKode(kartu.getKodeBarang());
                        if (barangFromDB != null) {
                            namaBarang = barangFromDB.getNama();
                        }
                    } catch (Exception e) {
                        System.err.println("Error getting barang name: " + e.getMessage());
                    }
                }
                
                fillCellValue(sheet, currentRow, 0, String.valueOf(rowIndex + 1)); // No
                fillCellValue(sheet, currentRow, 1, namaBarang); // Nama Barang
                fillCellValue(sheet, currentRow, 2, "Unit"); // Satuan
                fillCellValue(sheet, currentRow, 3, String.valueOf(kartu.getKeluar())); // Jumlah Keluar
                rowIndex++;
            }
        }
         
         // Close template stream
         templateStream.close();
        
        // Write to file
        try (FileOutputStream fileOut = new FileOutputStream(file)) {
            workbook.write(fileOut);
        }
        
        workbook.close();
    }
    
    private static void fillCellValue(Sheet sheet, int rowIndex, int columnIndex, String value) {
        Row row = sheet.getRow(rowIndex);
        if (row == null) {
            row = sheet.createRow(rowIndex);
        }
        
        Cell cell = row.getCell(columnIndex);
        if (cell == null) {
            cell = row.createCell(columnIndex);
        }
        
        cell.setCellValue(value);
    }
}