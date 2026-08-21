package com.pos.view;

import com.pos.controller.StoreSettingsController;
import com.pos.model.StoreSettings;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

/**
 * Halaman Pengaturan Toko (admin only) -- di sinilah nama toko, alamat,
 * telepon, catatan footer struk, dan logo diatur. Semua nilai ini yang
 * dipakai secara dinamis di struk transaksi (StrukKasir.jrxml) dan
 * laporan PDF (LaporanProduk.jrxml / LaporanPenjualan.jrxml), jadi tidak
 * perlu lagi hardcode "Kidou Shop" dsb di file report.
 */
public class SettingsView extends JPanel {

    private final StoreSettingsController controller = new StoreSettingsController();

    private final JTextField txtStoreName = new JTextField();
    private final JTextField txtAddress = new JTextField();
    private final JTextField txtPhone = new JTextField();
    private final JTextField txtFooterNote = new JTextField();
    private final JLabel lblLogoPreview = new JLabel();
    private final JLabel lblLogoStatus = new JLabel();

    // Holder karena dipakai di dalam lambda (harus "effectively final")
    private final byte[][] pickedLogoData = new byte[1][];

    public SettingsView() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        setBackground(Color.WHITE);

        JLabel title = new JLabel("Pengaturan Toko");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(0x2C3E50));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        add(title, BorderLayout.NORTH);

        add(buildFormPanel(), BorderLayout.CENTER);

        loadCurrentSettings();
    }

    private JPanel buildFormPanel() {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Color.WHITE);
        form.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.setMaximumSize(new Dimension(520, 700));

        // --- Logo ---
        lblLogoPreview.setPreferredSize(new Dimension(120, 120));
        lblLogoPreview.setMaximumSize(new Dimension(120, 120));
        lblLogoPreview.setHorizontalAlignment(SwingConstants.CENTER);
        lblLogoPreview.setBorder(BorderFactory.createLineBorder(new Color(0xBDC3C7)));
        lblLogoPreview.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnPickLogo = new JButton("Pilih Logo...");
        styleActionButton(btnPickLogo, new Color(0x2C3E50));
        btnPickLogo.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnPickLogo.addActionListener(e -> pickLogo());

        lblLogoStatus.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblLogoStatus.setForeground(Color.GRAY);
        lblLogoStatus.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(sectionLabel("Logo Toko"));
        form.add(Box.createVerticalStrut(6));
        form.add(lblLogoPreview);
        form.add(Box.createVerticalStrut(8));
        form.add(btnPickLogo);
        form.add(Box.createVerticalStrut(4));
        form.add(lblLogoStatus);
        form.add(Box.createVerticalStrut(24));

        // --- Identitas Toko ---
        form.add(fieldRow("Nama Toko", txtStoreName));
        form.add(Box.createVerticalStrut(14));
        form.add(fieldRow("Alamat", txtAddress));
        form.add(Box.createVerticalStrut(14));
        form.add(fieldRow("Telepon", txtPhone));
        form.add(Box.createVerticalStrut(14));
        form.add(fieldRow("Catatan Footer (di bawah struk)", txtFooterNote));
        form.add(Box.createVerticalStrut(24));

        JButton btnSave = new JButton("Simpan Pengaturan");
        styleActionButton(btnSave, new Color(0x1E7E34));
        btnSave.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnSave.addActionListener(e -> saveSettings());
        form.add(btnSave);

        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(Color.WHITE);
        wrapper.add(scroll, BorderLayout.CENTER);
        return wrapper;
    }

    private JLabel sectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(new Color(0x2C3E50));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JPanel fieldRow(String labelText, JTextField field) {
        JPanel row = new JPanel();
        row.setLayout(new BoxLayout(row, BoxLayout.Y_AXIS));
        row.setBackground(Color.WHITE);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(500, 60));

        JLabel lbl = sectionLabel(labelText);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(500, 34));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xBDC3C7)),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));

        row.add(lbl);
        row.add(Box.createVerticalStrut(4));
        row.add(field);
        return row;
    }

    private void styleActionButton(JButton btn, Color bg) {
        // setUI(BasicButtonUI) memaksa tombol digambar "flat" oleh Swing,
        // bukan tema native Windows, supaya warna custom benar-benar terlihat.
        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(true);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(220, 40));
    }

    private void loadCurrentSettings() {
        StoreSettings s = controller.getSettings();
        txtStoreName.setText(s.getStoreName());
        txtAddress.setText(s.getAddress());
        txtPhone.setText(s.getPhone());
        txtFooterNote.setText(s.getFooterNote());
        pickedLogoData[0] = s.getLogo();
        refreshLogoPreview();
    }

    private void refreshLogoPreview() {
        if (pickedLogoData[0] != null) {
            try {
                BufferedImage img = ImageIO.read(new ByteArrayInputStream(pickedLogoData[0]));
                Image scaled = img.getScaledInstance(110, 110, Image.SCALE_SMOOTH);
                lblLogoPreview.setIcon(new ImageIcon(scaled));
                lblLogoPreview.setText(null);
                lblLogoStatus.setText("Logo tersimpan");
            } catch (Exception ex) {
                lblLogoPreview.setIcon(null);
                lblLogoPreview.setText("?");
                lblLogoStatus.setText("Gagal membaca logo tersimpan");
            }
        } else {
            lblLogoPreview.setIcon(null);
            lblLogoPreview.setText("Tidak ada logo");
            lblLogoStatus.setText("Belum ada logo dipasang");
        }
    }

    private void pickLogo() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Gambar (jpg, png)", "jpg", "jpeg", "png"));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        try {
            BufferedImage original = ImageIO.read(fc.getSelectedFile());
            if (original == null) {
                JOptionPane.showMessageDialog(this, "File yang dipilih bukan gambar yang valid", "Gagal", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Perkecil logo kalau lebih besar dari 300px (sisi terpanjang),
            // supaya ukuran datanya wajar buat disimpan & dicetak di struk.
            int maxSide = 300;
            int w = original.getWidth(), h = original.getHeight();
            if (w > maxSide || h > maxSide) {
                double ratio = Math.min((double) maxSide / w, (double) maxSide / h);
                int newW = (int) (w * ratio), newH = (int) (h * ratio);
                Image scaledImg = original.getScaledInstance(newW, newH, Image.SCALE_SMOOTH);
                BufferedImage resized = new BufferedImage(newW, newH, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g2 = resized.createGraphics();
                g2.drawImage(scaledImg, 0, 0, null);
                g2.dispose();
                original = resized;
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(original, "png", baos);
            pickedLogoData[0] = baos.toByteArray();
            refreshLogoPreview();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal membaca gambar: " + ex.getMessage(), "Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveSettings() {
        StoreSettings s = new StoreSettings();
        s.setStoreName(txtStoreName.getText().trim());
        s.setAddress(txtAddress.getText().trim());
        s.setPhone(txtPhone.getText().trim());
        s.setFooterNote(txtFooterNote.getText().trim());
        s.setLogo(pickedLogoData[0]);

        String error = controller.saveSettings(s);
        if (error != null) {
            JOptionPane.showMessageDialog(this, error, "Gagal", JOptionPane.ERROR_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Pengaturan toko berhasil disimpan.\nPerubahan akan otomatis dipakai di struk & laporan berikutnya.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
