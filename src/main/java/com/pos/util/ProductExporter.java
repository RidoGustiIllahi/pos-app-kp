package com.pos.util;

import com.pos.model.Product;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Utility untuk mengekspor daftar produk (yang sedang tampil/difilter
 * di tabel Manajemen Produk) ke PDF (lewat JasperReports) atau Excel
 * (lewat Apache POI).
 */
public class ProductExporter {

    private static final String REPORT_PATH = "/reports/LaporanProduk.jrxml";

    /** Menampilkan preview laporan PDF (bisa langsung print / save PDF dari toolbar preview). */
    public static void exportToPdf(List<Product> products, JFrame parentFrame) {
        if (products == null || products.isEmpty()) {
            JOptionPane.showMessageDialog(parentFrame, "Tidak ada data untuk dicetak", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try (InputStream jrxmlStream = ProductExporter.class.getResourceAsStream(REPORT_PATH)) {
            if (jrxmlStream == null) {
                throw new RuntimeException("File report tidak ditemukan: " + REPORT_PATH);
            }
            JasperReport jasperReport = JasperCompileManager.compileReport(jrxmlStream);

            com.pos.model.StoreSettings settings = new com.pos.dao.StoreSettingsDAO().getSettings();
            Map<String, Object> params = new HashMap<>();
            params.put("P_SHOP_NAME", settings.getStoreName());
            params.put("P_SHOP_ADDRESS", settings.getAddress());
            params.put("P_SHOP_PHONE", settings.getPhone());
            if (settings.getLogo() != null) {
                params.put("P_LOGO", new java.io.ByteArrayInputStream(settings.getLogo()));
            }
            JasperPrint print = JasperFillManager.fillReport(
                    jasperReport, params, new JRBeanCollectionDataSource(products));

            JRViewer viewer = new JRViewer(print);
            JDialog dialog = new JDialog(parentFrame, "Preview Laporan Produk", true);
            dialog.getContentPane().add(viewer);
            dialog.setSize(720, 800);
            dialog.setLocationRelativeTo(parentFrame);
            dialog.setVisible(true);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(parentFrame, "Gagal membuat PDF: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Menyimpan daftar produk ke file Excel (.xlsx) yang dipilih pengguna. */
    public static void exportToExcel(List<Product> products, JFrame parentFrame) {
        if (products == null || products.isEmpty()) {
            JOptionPane.showMessageDialog(parentFrame, "Tidak ada data untuk diexport", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan Laporan Produk");
        chooser.setSelectedFile(new java.io.File("Laporan_Produk.xlsx"));
        if (chooser.showSaveDialog(parentFrame) != JFileChooser.APPROVE_OPTION) return;

        java.io.File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".xlsx")) {
            file = new java.io.File(file.getParentFile(), file.getName() + ".xlsx");
        }

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Produk");

            CellStyle headerStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_80_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);

            String[] headers = {"No", "Kode", "Nama Produk", "Kategori", "Harga", "Stok"};
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            CellStyle currencyStyle = workbook.createCellStyle();
            currencyStyle.setDataFormat(workbook.createDataFormat().getFormat("#,##0"));

            int rowIdx = 1;
            int no = 1;
            for (Product p : products) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(no++);
                row.createCell(1).setCellValue(p.getCode());
                row.createCell(2).setCellValue(p.getName());
                row.createCell(3).setCellValue(p.getCategoryName());
                Cell priceCell = row.createCell(4);
                priceCell.setCellValue(p.getPrice() != null ? p.getPrice().doubleValue() : 0);
                priceCell.setCellStyle(currencyStyle);
                row.createCell(5).setCellValue(p.getStock());
            }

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
