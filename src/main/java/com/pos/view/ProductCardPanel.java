/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.pos.view;

import com.pos.model.Product;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.text.NumberFormat;
import java.util.Locale;

/**
 *
 * @author Pongo
 */
public class ProductCardPanel extends JPanel {

    private static final int CARD_W = 120;
    private static final int CARD_H = 140;
    private static final int IMG_H  = 72;
    private final Product product;
    private final Runnable onAdd;

    public ProductCardPanel(Product product, Runnable onAdd) {
        this.product = product;
        this.onAdd   = onAdd;

        setPreferredSize(new Dimension(CARD_W, CARD_H));
        setLayout(new BorderLayout(0, 2));
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true),
            new EmptyBorder(0, 0, 4, 0)
        ));
        setBackground(Color.WHITE);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // --- Gambar produk (atas) ---
        JLabel imgLabel = new JLabel();
        imgLabel.setPreferredSize(new Dimension(CARD_W, IMG_H));
        imgLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imgLabel.setOpaque(true);
        imgLabel.setBackground(new Color(245, 245, 250));

        if (product.getImageData() != null && product.getImageData().length > 0) {
            // Sumber utama sekarang: data gambar (BLOB) yang tersimpan di database
            try {
                BufferedImage img = ImageIO.read(new java.io.ByteArrayInputStream(product.getImageData()));
                if (img != null) {
                    Image scaled = img.getScaledInstance(CARD_W, IMG_H, Image.SCALE_SMOOTH);
                    imgLabel.setIcon(new ImageIcon(scaled));
                } else {
                    imgLabel.setText("📷");
                    imgLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
                }
            } catch (Exception ex) {
                imgLabel.setText("📷");
                imgLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
            }
        } else if (product.getImagePath() != null && !product.getImagePath().isEmpty()) {
            // Fallback: produk lama yang masih pakai path file (belum di-edit ulang
            // sejak fitur BLOB ini ada) -- coba baca dari file seperti sebelumnya.
            try {
                BufferedImage img = ImageIO.read(new File(product.getImagePath()));
                if (img != null) {
                    Image scaled = img.getScaledInstance(CARD_W, IMG_H, Image.SCALE_SMOOTH);
                    imgLabel.setIcon(new ImageIcon(scaled));
                } else {
                    imgLabel.setText("📷");
                    imgLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
                }
            } catch (Exception ex) {
                imgLabel.setText("📷");
                imgLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
            }
        } else {
            imgLabel.setText("📷");
            imgLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        }

        // --- Info teks (bawah) ---
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setOpaque(false);
        infoPanel.setBorder(new EmptyBorder(2, 4, 0, 4));

        JLabel nameLabel  = new JLabel(truncate(product.getName(), 14));
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        nameLabel.setAlignmentX(CENTER_ALIGNMENT);

        String priceStr = "Rp " + NumberFormat.getNumberInstance(new Locale("id", "ID"))
                                              .format(product.getPrice().longValue());
        JLabel priceLabel = new JLabel(priceStr);
        priceLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        priceLabel.setForeground(new Color(34, 139, 34));
        priceLabel.setAlignmentX(CENTER_ALIGNMENT);

        JLabel stockLabel = new JLabel("Stok: " + product.getStock());
        stockLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        stockLabel.setForeground(product.getStock() > 0 ? Color.GRAY : Color.RED);
        stockLabel.setAlignmentX(CENTER_ALIGNMENT);

        infoPanel.add(nameLabel);
        infoPanel.add(priceLabel);
        infoPanel.add(stockLabel);

        add(imgLabel,  BorderLayout.NORTH);
        add(infoPanel, BorderLayout.CENTER);

        // --- Efek hover & klik ---
        addMouseListener(new MouseAdapter() {
            @Override 
            public void mouseEntered(MouseEvent e) {
                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(70, 130, 180), 2, true),
                    new EmptyBorder(0, 0, 4, 0)
                ));
            }
            @Override 
            public void mouseExited(MouseEvent e) {
                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true),
                    new EmptyBorder(0, 0, 4, 0)
                ));
            }
            @Override 
            public void mouseClicked(MouseEvent e) {
                if (product.getStock() > 0) {
                    onAdd.run();
                } else {
                    JOptionPane.showMessageDialog(
                        ProductCardPanel.this, 
                        "Stok " + product.getName() + " habis!", 
                        "Stok Habis",
                        JOptionPane.WARNING_MESSAGE
                    );
                }
            }
        });
    }

    private String truncate(String s, int max) {
        return s.length() > max ? s.substring(0, max) + "…" : s;
    }
}