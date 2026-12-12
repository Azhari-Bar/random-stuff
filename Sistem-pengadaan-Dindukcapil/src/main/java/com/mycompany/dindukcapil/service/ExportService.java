package com.mycompany.dindukcapil.service;

import com.mycompany.dindukcapil.models.Barang;
import com.mycompany.dindukcapil.models.Kartu;
// PDF imports removed - using text export instead
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ExportService {
    
    public void exportStockToExcel(List<Barang> stockData, Stage parentStage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Simpan Laporan Stok Excel");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Excel Files", "*.xlsx")
        );
        fileChooser.setInitialFileName("laporan_stok_" + 
            LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".xlsx");
        
        File file = fileChooser.showSaveDialog(parentStage);
        if (file == null) return;
        
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Laporan Stok");
            
            // Create header style
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            
            // Create title row
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("LAPORAN STOK BARANG");
            titleCell.setCellStyle(headerStyle);
            
            // Create date row
            Row dateRow = sheet.createRow(1);
            Cell dateCell = dateRow.createCell(0);
            dateCell.setCellValue("Tanggal: " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            
            // Create header row
            Row headerRow = sheet.createRow(3);
            String[] headers = {"No", "Kode", "Nama Barang", "Kategori", "Stok", "Status"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            
            // Add data rows
            int rowNum = 4;
            int no = 1;
            for (Barang barang : stockData) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(no++);
                row.createCell(1).setCellValue(barang.getKode());
                row.createCell(2).setCellValue(barang.getNama());
                row.createCell(3).setCellValue(barang.getKategori().toString());
                row.createCell(4).setCellValue(barang.getStok());
                
                String status = "Aman";
                if (barang.getStok() <= 5) status = "Kritis";
                else if (barang.getStok() <= 10) status = "Menipis";
                row.createCell(5).setCellValue(status);
            }
            
            // Auto-size columns
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            // Write to file
            try (FileOutputStream fileOut = new FileOutputStream(file)) {
                workbook.write(fileOut);
            }
            
        } catch (IOException e) {
            throw new RuntimeException("Error creating Excel file: " + e.getMessage(), e);
        }
    }
    
    public void exportTransactionToExcel(List<Kartu> transactionData, String itemName, Stage parentStage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Simpan Kartu Barang Excel");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Excel Files", "*.xlsx")
        );
        fileChooser.setInitialFileName("kartu_barang_" + itemName.replaceAll("[^a-zA-Z0-9]", "_") + "_" +
            LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".xlsx");
        
        File file = fileChooser.showSaveDialog(parentStage);
        if (file == null) return;
        
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Kartu Barang");
            
            // Create header style
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            
            // Create title row
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("KARTU BARANG: " + itemName);
            titleCell.setCellStyle(headerStyle);
            
            // Create date row
            Row dateRow = sheet.createRow(1);
            Cell dateCell = dateRow.createCell(0);
            dateCell.setCellValue("Tanggal: " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            
            // Create header row
            Row headerRow = sheet.createRow(3);
            String[] headers = {"No", "Tanggal", "Masuk", "Keluar", "Saldo", "Keterangan"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            
            // Add data rows
            int rowNum = 4;
            int no = 1;
            for (Kartu kartu : transactionData) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(no++);
                row.createCell(1).setCellValue(kartu.getTanggal().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
                row.createCell(2).setCellValue(kartu.getMasuk() != null ? kartu.getMasuk() : 0);
                row.createCell(3).setCellValue(kartu.getKeluar() != null ? kartu.getKeluar() : 0);
                row.createCell(4).setCellValue(kartu.getSaldo());
                row.createCell(5).setCellValue(kartu.getKeterangan() != null ? kartu.getKeterangan() : "");
            }
            
            // Auto-size columns
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            // Write to file
            try (FileOutputStream fileOut = new FileOutputStream(file)) {
                workbook.write(fileOut);
            }
            
        } catch (IOException e) {
            throw new RuntimeException("Error creating Excel file: " + e.getMessage(), e);
        }
    }
    
    public void exportStockToPdf(List<Barang> stockData, Stage parentStage) {
        // Untuk sementara, export sebagai text file dengan format yang rapi
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Simpan Laporan Stok");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Text Files", "*.txt")
        );
        fileChooser.setInitialFileName("laporan_stok_" + 
            LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".txt");
        
        File file = fileChooser.showSaveDialog(parentStage);
        if (file == null) return;
        
        try (FileOutputStream fos = new FileOutputStream(file)) {
            StringBuilder content = new StringBuilder();
            content.append("LAPORAN STOK BARANG\n");
            content.append("Tanggal: ").append(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))).append("\n\n");
            content.append(String.format("%-5s %-15s %-30s %-15s %-10s %-10s\n", "No", "Kode", "Nama Barang", "Kategori", "Stok", "Status"));
            content.append("=".repeat(90)).append("\n");
            
            int no = 1;
            for (Barang barang : stockData) {
                String status = "Aman";
                if (barang.getStok() <= 5) status = "Kritis";
                else if (barang.getStok() <= 10) status = "Menipis";
                
                content.append(String.format("%-5d %-15s %-30s %-15s %-10d %-10s\n", 
                    no++, barang.getKode(), barang.getNama(), 
                    barang.getKategori().toString(), barang.getStok(), status));
            }
            
            fos.write(content.toString().getBytes());
        } catch (Exception e) {
            throw new RuntimeException("Error creating file: " + e.getMessage(), e);
        }
    }
    
    public void exportTransactionToPdf(List<Kartu> transactionData, String itemName, Stage parentStage) {
        // Untuk sementara, export sebagai text file dengan format yang rapi
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Simpan Kartu Barang");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Text Files", "*.txt")
        );
        fileChooser.setInitialFileName("kartu_barang_" + itemName.replaceAll("[^a-zA-Z0-9]", "_") + "_" +
            LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".txt");
        
        File file = fileChooser.showSaveDialog(parentStage);
        if (file == null) return;
        
        try (FileOutputStream fos = new FileOutputStream(file)) {
            StringBuilder content = new StringBuilder();
            content.append("KARTU BARANG: ").append(itemName).append("\n");
            content.append("Tanggal: ").append(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))).append("\n\n");
            content.append(String.format("%-5s %-12s %-10s %-10s %-10s %-20s\n", "No", "Tanggal", "Masuk", "Keluar", "Saldo", "Keterangan"));
            content.append("=".repeat(80)).append("\n");
            
            int no = 1;
            for (Kartu kartu : transactionData) {
                content.append(String.format("%-5d %-12s %-10s %-10s %-10d %-20s\n", 
                    no++, 
                    kartu.getTanggal().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    kartu.getMasuk() != null ? kartu.getMasuk().toString() : "-",
                    kartu.getKeluar() != null ? kartu.getKeluar().toString() : "-",
                    kartu.getSaldo(),
                    kartu.getKeterangan() != null ? kartu.getKeterangan() : ""));
            }
            
            fos.write(content.toString().getBytes());
        } catch (Exception e) {
            throw new RuntimeException("Error creating file: " + e.getMessage(), e);
        }
    }
}