package com.pos.util;

import com.pos.model.Transaction;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.swing.JRViewer;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import javax.swing.*;
import java.awt.*;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Utility untuk mengekspor daftar transaksi (hasil filter yang sedang
 * tampil di Laporan Penjualan) ke PDF (JasperReports) atau Excel (Apache POI).
 */
public class ReportExporter {

    private static final String REPORT_PATH = "/reports/LaporanPenjualan.jrxml";
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    public static void exportToPdf(List<Transaction> transactions, String periodLabel,
                                    BigDecimal totalSales, JFrame parentFrame) {
        if (transactions == null || transactions.isEmpty()) {
            JOptionPane.showMessageDialog(parentFrame, "Tidak ada data untuk dicetak", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try (InputStream jrxmlStream = ReportExporter.class.getResourceAsStream(REPORT_PATH)) {
            if (jrxmlStream == null) {
                throw new RuntimeException("File report tidak ditemukan: " + REPORT_PATH);
            }
            JasperReport jasperReport = JasperCompileManager.compileReport(jrxmlStream);

            Map<String, Object> params = new HashMap<>();
            params.put("P_PERIOD_LABEL", periodLabel);
            params.put("P_TOTAL_PENJUALAN", totalSales);
            params.put("P_SHOP_NAME", new com.pos.dao.StoreSettingsDAO().getSettings().getStoreName());

            JasperPrint print = JasperFillManager.fillReport(
                    jasperReport, params, new JRBeanCollectionDataSource(transactions));

            JRViewer viewer = new JRViewer(print);
            JDialog dialog = new JDialog(parentFrame, "Preview Laporan Penjualan", true);
            dialog.getContentPane().add(viewer);
            dialog.setSize(900, 700);
            dialog.setLocationRelativeTo(parentFrame);
            dialog.setVisible(true);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(parentFrame, "Gagal membuat PDF: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void exportToExcel(List<Transaction> transactions, String periodLabel,
                                      BigDecimal totalSales, JFrame parentFrame) {
        if (transactions == null || transactions.isEmpty()) {
            JOptionPane.showMessageDialog(parentFrame, "Tidak ada data untuk diexport", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan Laporan Penjualan");
        chooser.setSelectedFile(new java.io.File("Laporan_Penjualan.xlsx"));
        if (chooser.showSaveDialog(parentFrame) != JFileChooser.APPROVE_OPTION) return;

        java.io.File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".xlsx")) {
            file = new java.io.File(file.getParentFile(), file.getName() + ".xlsx");
        }

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Penjualan");

            CellStyle titleStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 13);
            titleStyle.setFont(titleFont);

            Row titleRow = sheet.createRow(0);
            titleRow.createCell(0).setCellValue("Laporan Penjualan - Periode: " + periodLabel);
            titleRow.getCell(0).setCellStyle(titleStyle);

            CellStyle headerStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_80_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);

            String[] headers = {"Kode Transaksi", "Kasir", "Total", "Bayar", "Kembalian", "Tanggal"};
            Row headerRow = sheet.createRow(2);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            CellStyle currencyStyle = workbook.createCellStyle();
            currencyStyle.setDataFormat(workbook.createDataFormat().getFormat("#,##0"));

            int rowIdx = 3;
            for (Transaction t : transactions) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(t.getTransactionCode());
                row.createCell(1).setCellValue(t.getUsername());
                Cell totalCell = row.createCell(2);
                totalCell.setCellValue(t.getTotal() != null ? t.getTotal().doubleValue() : 0);
                totalCell.setCellStyle(currencyStyle);
                Cell payCell = row.createCell(3);
                payCell.setCellValue(t.getPayment() != null ? t.getPayment().doubleValue() : 0);
                payCell.setCellStyle(currencyStyle);
                Cell changeCell = row.createCell(4);
                changeCell.setCellValue(t.getChangeAmount() != null ? t.getChangeAmount().doubleValue() : 0);
                changeCell.setCellStyle(currencyStyle);
                row.createCell(5).setCellValue(t.getTransactionDate() != null ? t.getTransactionDate().format(DATE_FMT) : "");
            }

            CellStyle totalStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font totalFont = workbook.createFont();
            totalFont.setBold(true);
            totalStyle.setFont(totalFont);
            totalStyle.setDataFormat(workbook.createDataFormat().getFormat("#,##0"));

            Row totalRow = sheet.createRow(rowIdx + 1);
            Cell labelCell = totalRow.createCell(1);
            labelCell.setCellValue("TOTAL PENJUALAN");
            labelCell.setCellStyle(totalStyle);
            Cell grandTotalCell = totalRow.createCell(2);
            grandTotalCell.setCellValue(totalSales != null ? totalSales.doubleValue() : 0);
            grandTotalCell.setCellStyle(totalStyle);

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            try (FileOutputStream fos = new FileOutputStream(file)) {
                workbook.write(fos);
            }

            int openNow = JOptionPane.showConfirmDialog(parentFrame,
                    "Berhasil disimpan ke:\n" + file.getAbsolutePath() + "\n\nBuka file sekarang?",
                    "Export Excel Berhasil", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);
            if (openNow == JOptionPane.YES_OPTION && Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(file);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(parentFrame, "Gagal export Excel: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
