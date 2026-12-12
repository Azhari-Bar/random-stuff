package com.mycompany.dindukcapil.service;

import com.mycompany.dindukcapil.dao.*;
import com.mycompany.dindukcapil.models.*;
import com.mycompany.dindukcapil.models.Laporan.JenisLaporan;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import java.math.BigDecimal;

public class LaporanService {
    private final EntityManager entityManager;
    private final BarangDAO barangDAO;
    private final PODAO poDAO;
    private final StokDAO stokDAO;
    private final KartuDAO kartuDAO;
    private final SupplierDAO supplierDAO;
    private final LaporanDAO laporanDAO;
    private final HistoriAktivitasDAO historiAktivitasDAO;
    
    public LaporanService(EntityManager entityManager, KodeCounterDAO kodeCounterDAO) {
        this.entityManager = entityManager;
        this.barangDAO = new BarangDAO(entityManager, kodeCounterDAO);
        this.poDAO = new PODAO(entityManager, kodeCounterDAO);
        this.stokDAO = new StokDAO(entityManager);
        this.kartuDAO = new KartuDAO(entityManager);
        this.supplierDAO = new SupplierDAO(entityManager, kodeCounterDAO);
        this.laporanDAO = new LaporanDAO(entityManager);
        this.historiAktivitasDAO = new HistoriAktivitasDAO(entityManager);
    }
    
    /**
     * Generate laporan stok barang
     */
    public Laporan generateLaporanStok(LocalDate periodeAwal, LocalDate periodeAkhir, String createdBy) {
        List<Barang> barangList = barangDAO.findAll();
        StringBuilder dataLaporan = new StringBuilder();
        
        dataLaporan.append("LAPORAN STOK BARANG\n");
        dataLaporan.append("Periode: ").append(periodeAwal).append(" s/d ").append(periodeAkhir).append("\n\n");
        
        // Group by kategori
        Map<String, List<Barang>> groupedByKategori = barangList.stream()
            .collect(Collectors.groupingBy(Barang::getKategori));
        
        int totalBarang = 0;
        int totalStok = 0;
        
        for (Map.Entry<String, List<Barang>> entry : groupedByKategori.entrySet()) {
            dataLaporan.append("Kategori: ").append(entry.getKey()).append("\n");
            dataLaporan.append("=".repeat(50)).append("\n");
            
            for (Barang barang : entry.getValue()) {
                dataLaporan.append(String.format("%-15s %-30s %10d\n", 
                    barang.getKode(), barang.getNama(), barang.getStok()));
                totalStok += barang.getStok();
                totalBarang++;
            }
            dataLaporan.append("\n");
        }
        
        dataLaporan.append("RINGKASAN:\n");
        dataLaporan.append("Total Jenis Barang: ").append(totalBarang).append("\n");
        dataLaporan.append("Total Stok: ").append(totalStok).append("\n");
        
        Laporan laporan = new Laporan(JenisLaporan.STOK, periodeAwal, periodeAkhir, dataLaporan.toString(), createdBy);
        return laporanDAO.save(laporan);
    }
    
    /**
     * Generate laporan purchase order
     */
    public Laporan generateLaporanPO(LocalDate periodeAwal, LocalDate periodeAkhir, String createdBy) {
        List<PO> poList = poDAO.findByDateRange(periodeAwal, periodeAkhir);
        StringBuilder dataLaporan = new StringBuilder();
        
        dataLaporan.append("LAPORAN PURCHASE ORDER\n");
        dataLaporan.append("Periode: ").append(periodeAwal).append(" s/d ").append(periodeAkhir).append("\n\n");
        
        // Group by status
        Map<String, List<PO>> groupedByStatus = poList.stream()
            .collect(Collectors.groupingBy(PO::getStatus));
        
        BigDecimal totalNilai = BigDecimal.ZERO;
        int totalPO = poList.size();
        
        for (Map.Entry<String, List<PO>> entry : groupedByStatus.entrySet()) {
            dataLaporan.append("Status: ").append(entry.getKey()).append("\n");
            dataLaporan.append("=".repeat(50)).append("\n");
            
            BigDecimal subtotal = BigDecimal.ZERO;
            for (PO po : entry.getValue()) {
                dataLaporan.append(String.format("%-15s %-15s %-20s %15s\n", 
                    po.getNo(), po.getTanggal(), po.getSupplier(), 
                    "Rp " + String.format("%,.2f", po.getTotal())));
                subtotal = subtotal.add(po.getTotal());
                totalNilai = totalNilai.add(po.getTotal());
            }
            dataLaporan.append("Subtotal: Rp ").append(String.format("%,.2f", subtotal)).append("\n\n");
        }
        
        dataLaporan.append("RINGKASAN:\n");
        dataLaporan.append("Total PO: ").append(totalPO).append("\n");
        dataLaporan.append("Total Nilai: Rp ").append(String.format("%,.2f", totalNilai)).append("\n");
        
        Laporan laporan = new Laporan(JenisLaporan.PEMBELIAN, periodeAwal, periodeAkhir, dataLaporan.toString(), createdBy);
        return laporanDAO.save(laporan);
    }
    
    /**
     * Generate laporan kartu barang
     */
    public Laporan generateLaporanKartuBarang(String kodeBarang, LocalDate periodeAwal, LocalDate periodeAkhir, String createdBy) {
        List<Kartu> kartuList = kartuDAO.findByKodeBarang(kodeBarang);
        Barang barang = barangDAO.findById(kodeBarang);
        
        StringBuilder dataLaporan = new StringBuilder();
        
        dataLaporan.append("LAPORAN KARTU BARANG\n");
        dataLaporan.append("Kode Barang: ").append(kodeBarang).append("\n");
        if (barang != null) {
            dataLaporan.append("Nama Barang: ").append(barang.getNama()).append("\n");
            dataLaporan.append("Kategori: ").append(barang.getKategori()).append("\n");
        }
        dataLaporan.append("Periode: ").append(periodeAwal).append(" s/d ").append(periodeAkhir).append("\n\n");
        
        dataLaporan.append(String.format("%-12s %-10s %-10s %-10s %-20s\n", 
            "Tanggal", "Masuk", "Keluar", "Saldo", "Keterangan"));
        dataLaporan.append("=".repeat(70)).append("\n");
        
        int totalMasuk = 0;
        int totalKeluar = 0;
        
        for (Kartu kartu : kartuList) {
            dataLaporan.append(String.format("%-12s %-10s %-10s %-10s %-20s\n", 
                kartu.getTanggal(), 
                kartu.getMasuk() != null ? kartu.getMasuk().toString() : "-",
                kartu.getKeluar() != null ? kartu.getKeluar().toString() : "-",
                kartu.getSaldo(),
                kartu.getKeterangan() != null ? kartu.getKeterangan() : ""));
            
            if (kartu.getMasuk() != null) totalMasuk += kartu.getMasuk();
            if (kartu.getKeluar() != null) totalKeluar += kartu.getKeluar();
        }
        
        dataLaporan.append("\nRINGKASAN:\n");
        dataLaporan.append("Total Masuk: ").append(totalMasuk).append("\n");
        dataLaporan.append("Total Keluar: ").append(totalKeluar).append("\n");
        dataLaporan.append("Saldo Akhir: ").append(totalMasuk - totalKeluar).append("\n");
        
        Laporan laporan = new Laporan(JenisLaporan.STOK, periodeAwal, periodeAkhir, dataLaporan.toString(), createdBy);
        return laporanDAO.save(laporan);
    }
    
    /**
     * Generate laporan aktivitas user
     */
    public Laporan generateLaporanAktivitas(String userId, LocalDate periodeAwal, LocalDate periodeAkhir, String createdBy) {
        LocalDateTime startDateTime = periodeAwal.atStartOfDay();
        LocalDateTime endDateTime = periodeAkhir.atTime(23, 59, 59);
        
        List<HistoriAktivitas> aktivitasList = historiAktivitasDAO.findByUserIdAndDateRange(userId, startDateTime, endDateTime);
        
        StringBuilder dataLaporan = new StringBuilder();
        
        dataLaporan.append("LAPORAN AKTIVITAS USER\n");
        dataLaporan.append("User ID: ").append(userId).append("\n");
        dataLaporan.append("Periode: ").append(periodeAwal).append(" s/d ").append(periodeAkhir).append("\n\n");
        
        // Group by aktivitas
        Map<String, List<HistoriAktivitas>> groupedByAktivitas = aktivitasList.stream()
            .collect(Collectors.groupingBy(HistoriAktivitas::getAktivitas));
        
        int totalAktivitas = aktivitasList.size();
        
        for (Map.Entry<String, List<HistoriAktivitas>> entry : groupedByAktivitas.entrySet()) {
            dataLaporan.append("Aktivitas: ").append(entry.getKey()).append(" (").append(entry.getValue().size()).append(" kali)\n");
            dataLaporan.append("-".repeat(50)).append("\n");
            
            for (HistoriAktivitas aktivitas : entry.getValue()) {
                dataLaporan.append(String.format("%-20s %-15s %s\n", 
                    aktivitas.getTimestamp().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                    aktivitas.getTabelTerkait() != null ? aktivitas.getTabelTerkait() : "-",
                    aktivitas.getDetail() != null ? aktivitas.getDetail() : ""));
            }
            dataLaporan.append("\n");
        }
        
        dataLaporan.append("RINGKASAN:\n");
        dataLaporan.append("Total Aktivitas: ").append(totalAktivitas).append("\n");
        dataLaporan.append("Jenis Aktivitas: ").append(groupedByAktivitas.size()).append("\n");
        
        Laporan laporan = new Laporan(JenisLaporan.MUTASI, periodeAwal, periodeAkhir, dataLaporan.toString(), createdBy);
        return laporanDAO.save(laporan);
    }
    
    /**
     * Generate dashboard analytics
     */
    public Map<String, Object> generateDashboardAnalytics() {
        Map<String, Object> analytics = new HashMap<>();
        
        // Total barang
        List<Barang> allBarang = barangDAO.findAll();
        analytics.put("totalBarang", allBarang.size());
        
        // Total stok
        int totalStok = allBarang.stream().mapToInt(Barang::getStok).sum();
        analytics.put("totalStok", totalStok);
        
        // Stok rendah (< 10)
        long stokRendah = allBarang.stream().filter(b -> b.getStok() < 10).count();
        analytics.put("stokRendah", stokRendah);
        
        // Total PO
        List<PO> allPO = poDAO.findAll();
        analytics.put("totalPO", allPO.size());
        
        // PO pending
        long poPending = allPO.stream().filter(po -> "PENDING".equals(po.getStatus())).count();
        analytics.put("poPending", poPending);
        
        // Total supplier
        List<Supplier> allSupplier = supplierDAO.findAll();
        analytics.put("totalSupplier", allSupplier.size());
        
        // Kategori terpopuler
        Map<String, Long> kategoriCount = allBarang.stream()
            .collect(Collectors.groupingBy(Barang::getKategori, Collectors.counting()));
        analytics.put("kategoriTerpopuler", kategoriCount);
        
        // Total nilai PO
        BigDecimal totalNilaiPO = allPO.stream()
            .map(PO::getTotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        analytics.put("totalNilaiPO", totalNilaiPO);
        
        return analytics;
    }
    
    /**
     * Log aktivitas user
     */
    public void logAktivitas(String userId, String aktivitas, String detail, String tabelTerkait, String idRecord) {
        HistoriAktivitas histori = new HistoriAktivitas(userId, aktivitas, detail, tabelTerkait, idRecord);
        historiAktivitasDAO.save(histori);
    }
    
    /**
     * Get laporan by jenis
     */
    public List<Laporan> getLaporanByJenis(JenisLaporan jenisLaporan) {
        return laporanDAO.findByJenisLaporan(jenisLaporan);
    }
    
    /**
     * Get recent activities
     */
    public List<HistoriAktivitas> getRecentActivities(int limit) {
        return historiAktivitasDAO.findLatestActivities(limit);
    }
    
    /**
     * Export laporan to CSV format
     */
    public String exportToCSV(Laporan laporan) {
        StringBuilder csv = new StringBuilder();
        csv.append("Jenis Laporan,Periode Awal,Periode Akhir,Dibuat Oleh,Tanggal Dibuat\n");
        csv.append(laporan.getJenisLaporan()).append(",");
        csv.append(laporan.getPeriodeAwal()).append(",");
        csv.append(laporan.getPeriodeAkhir()).append(",");
        csv.append(laporan.getCreatedBy()).append(",");
        csv.append(laporan.getCreatedAt()).append("\n\n");
        csv.append("Data Laporan:\n");
        csv.append(laporan.getDataLaporan());
        return csv.toString();
    }
}