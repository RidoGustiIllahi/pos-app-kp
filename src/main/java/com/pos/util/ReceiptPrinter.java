package com.pos.util;

import com.pos.database.DatabaseConnection;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.swing.JRViewer;

import javax.swing.JDialog;
import javax.swing.JFrame;
import java.io.InputStream;
import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;

/**
 * Utility untuk mencetak struk kasir memakai JasperReports.
 * Report (.jrxml) disimpan di src/main/resources/reports/StrukKasir.jrxml
 * dan di-compile on-the-fly setiap dipanggil (praktis untuk development;
 * lihat catatan di bawah untuk versi production yang lebih cepat).
 */
public class ReceiptPrinter {

    private static final String REPORT_PATH = "/reports/StrukKasir.jrxml";

    /**
     * Menampilkan preview struk (JRViewer) untuk transaksi dengan kode
     * tertentu. Dari jendela preview ini pengguna bisa langsung menekan
     * tombol print (termasuk ke printer thermal) atau menyimpan sebagai PDF.
     *
     * @param transactionCode kode transaksi, mis. "TRX20260710103015"
     * @param parentFrame     frame pemanggil (boleh null), dipakai supaya
     *                        dialog preview muncul di tengah window utama
     */
    public static void showPreview(String transactionCode, JFrame parentFrame) {
        try {
            JasperPrint print = fillReport(transactionCode);

            JRViewer viewer = new JRViewer(print);
            JDialog dialog = new JDialog(parentFrame, "Preview Struk - " + transactionCode, true);
            dialog.getContentPane().add(viewer);
            dialog.setSize(420, 650);
            dialog.setLocationRelativeTo(parentFrame);
            dialog.setVisible(true);
        } catch (Exception e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(parentFrame,
                    "Gagal mencetak struk: " + e.getMessage(),
                    "Error Cetak Struk", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Alternatif: langsung kirim ke printer default TANPA menampilkan
     * jendela preview (cocok kalau printer thermal sudah di-set sebagai
     * printer default di Windows). Gunakan ini kalau tidak ingin ada
     * dialog preview yang harus diklik setiap transaksi.
     */
    public static void printSilently(String transactionCode) throws Exception {
        JasperPrint print = fillReport(transactionCode);
        net.sf.jasperreports.engine.JasperPrintManager.printReport(print, false);
    }

    private static JasperPrint fillReport(String transactionCode) throws Exception {
        try (InputStream jrxmlStream = ReceiptPrinter.class.getResourceAsStream(REPORT_PATH)) {
            if (jrxmlStream == null) {
                throw new RuntimeException("File report tidak ditemukan di classpath: " + REPORT_PATH);
            }
            JasperReport jasperReport = JasperCompileManager.compileReport(jrxmlStream);

            Map<String, Object> params = new HashMap<>();
            params.put("P_TRANSACTION_CODE", transactionCode);

            Connection conn = DatabaseConnection.getConnection();
            return JasperFillManager.fillReport(jasperReport, params, conn);
        }
    }
}
