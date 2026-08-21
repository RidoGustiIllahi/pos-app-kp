package com.pos.util;

import com.pos.database.DatabaseConnection;
import com.pos.dao.StoreSettingsDAO;
import com.pos.model.StoreSettings;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.design.JasperDesign;
import net.sf.jasperreports.engine.xml.JRXmlLoader;
import net.sf.jasperreports.swing.JRViewer;

import javax.swing.JDialog;
import javax.swing.JFrame;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;

/**
 * Utility untuk mencetak struk kasir memakai JasperReports.
 * Report (.jrxml) disimpan di src/main/resources/reports/StrukKasir.jrxml
 * dan di-compile on-the-fly setiap dipanggil (praktis untuk development;
 * lihat catatan di bawah untuk versi production yang lebih cepat).
 *
 * Identitas toko (nama, alamat, telepon, logo, catatan footer) diambil
 * dari tabel store_settings (diatur lewat menu "Pengaturan Toko"), bukan
 * di-hardcode lagi di file .jrxml.
 *
 * Tinggi halaman struk DIHITUNG DINAMIS berdasarkan jumlah item transaksi
 * (lihat calculatePageHeight()), supaya saat dicetak ke printer thermal
 * (kertas roll/continuous), kertas hanya terpakai sepanjang isi struknya
 * saja -- tidak ikut memanjang kosong seperti sebelumnya (dulu tinggi
 * halaman di-set tetap 842, setara A4, untuk jaga-jaga item banyak).
 */
public class ReceiptPrinter {

    private static final String REPORT_PATH = "/reports/StrukKasir.jrxml";
    private static final StoreSettingsDAO storeSettingsDAO = new StoreSettingsDAO();

    // Nilai-nilai ini HARUS selalu sinkron dengan tinggi band di StrukKasir.jrxml
    // (title height, detail height per item, summary height). Kalau desain
    // struknya diubah lagi nanti (baris ditambah/dikurangi), angka di sini
    // juga perlu disesuaikan supaya perhitungan tinggi kertas tetap akurat.
    private static final int TITLE_BAND_HEIGHT = 108;
    private static final int DETAIL_BAND_HEIGHT = 26;   // per item produk
    private static final int SUMMARY_BAND_HEIGHT = 140;
    private static final int MARGIN_TOP = 10;
    private static final int MARGIN_BOTTOM = 10;
    private static final int SAFETY_BUFFER = 10;         // sedikit ruang ekstra jaga-jaga pembulatan font
    private static final int MIN_PAGE_HEIGHT = 300;       // batas bawah wajar (struk 1 item pun tetap muat)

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
        int itemCount = countTransactionItems(transactionCode);
        int pageHeight = calculatePageHeight(itemCount);

        try (InputStream jrxmlStream = ReceiptPrinter.class.getResourceAsStream(REPORT_PATH)) {
            if (jrxmlStream == null) {
                throw new RuntimeException("File report tidak ditemukan di classpath: " + REPORT_PATH);
            }

            // Load sebagai JasperDesign dulu (bukan langsung compile dari InputStream),
            // supaya tinggi halamannya bisa diubah dulu sebelum di-compile.
            JasperDesign jasperDesign = JRXmlLoader.load(jrxmlStream);
            jasperDesign.setPageHeight(pageHeight);
            JasperReport jasperReport = JasperCompileManager.compileReport(jasperDesign);

            StoreSettings settings = storeSettingsDAO.getSettings();

            Map<String, Object> params = new HashMap<>();
            params.put("P_TRANSACTION_CODE", transactionCode);
            params.put("P_SHOP_NAME", settings.getStoreName());
            params.put("P_SHOP_ADDRESS", settings.getAddress());
            params.put("P_SHOP_PHONE", settings.getPhone());
            params.put("P_FOOTER_NOTE", settings.getFooterNote());
            if (settings.getLogo() != null) {
                params.put("P_LOGO", new ByteArrayInputStream(settings.getLogo()));
            }

            Connection conn = DatabaseConnection.getConnection();
            return JasperFillManager.fillReport(jasperReport, params, conn);
        }
    }

    /** Hitung tinggi halaman (dalam satuan point Jasper) supaya pas dengan jumlah item -- tidak lebih, tidak kurang. */
    private static int calculatePageHeight(int itemCount) {
        int content = TITLE_BAND_HEIGHT + (itemCount * DETAIL_BAND_HEIGHT) + SUMMARY_BAND_HEIGHT;
        int total = MARGIN_TOP + MARGIN_BOTTOM + content + SAFETY_BUFFER;
        return Math.max(total, MIN_PAGE_HEIGHT);
    }

    /** Jumlah baris item pada transaksi, dipakai untuk menghitung tinggi halaman. */
    private static int countTransactionItems(String transactionCode) {
        String sql = "SELECT COUNT(*) FROM transaction_details d " +
                     "JOIN transactions t ON d.transaction_id = t.id " +
                     "WHERE t.transaction_code = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, transactionCode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 5; // fallback wajar kalau query gagal, supaya tetap bisa cetak
    }
}
