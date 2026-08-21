/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.pos.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import com.pos.controller.ProductController;
import com.pos.controller.TransactionController;
import com.pos.model.Category;
import com.pos.model.Product;
import com.pos.model.Transaction;
import com.pos.model.TransactionDetail;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 *
 * @author Pongo
 */
public class TransactionView extends javax.swing.JPanel {

    /**
     * JPanel biasa akan dipaksa melar mengisi seluruh tinggi viewport
     * oleh JScrollPane saat isinya sedikit (misal cuma 1 baris produk),
     * sehingga kartu produk ikut meregang tinggi. Dengan mengimplementasikan
     * Scrollable dan mengembalikan false pada getScrollableTracksViewportHeight(),
     * tinggi grid ini akan tetap mengikuti kontennya saja (jumlah baris kartu),
     * bukan tinggi viewport — sisa ruang kosong dibiarkan polos di bawahnya.
     */
    private static class ScrollableProductGrid extends javax.swing.JPanel
            implements javax.swing.Scrollable {
        @Override
        public java.awt.Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }
        @Override
        public int getScrollableUnitIncrement(java.awt.Rectangle visibleRect, int orientation, int direction) {
            return 20;
        }
        @Override
        public int getScrollableBlockIncrement(java.awt.Rectangle visibleRect, int orientation, int direction) {
            return orientation == javax.swing.SwingConstants.VERTICAL ? visibleRect.height : visibleRect.width;
        }
        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true; // lebar tetap mengikuti viewport, supaya kolom rapi & bisa wrap
        }
        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false; // tinggi TIDAK dipaksa mengikuti viewport
        }
    }

    /** Border sederhana dengan sudut membulat, dipakai untuk kolom pencarian & Qty. */
    private static class RoundedBorder extends javax.swing.border.AbstractBorder {
        private final Color color;
        private final int radius;

        RoundedBorder(Color color, int radius) {
            this.color = color;
            this.radius = radius;
        }

        @Override
        public void paintBorder(Component c, java.awt.Graphics g, int x, int y, int width, int height) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2.dispose();
        }

        @Override
        public java.awt.Insets getBorderInsets(Component c) {
            return new java.awt.Insets(3, 8, 3, 8);
        }
    }

    private final ProductController productController = new ProductController();
    private final TransactionController transactionController = new TransactionController();
    private final List<TransactionDetail> cart = new ArrayList<>();
    private DefaultTableModel cartModel;
    private List<Product> allProducts = new ArrayList<>();
    private boolean searchShowingPlaceholder = false;
    /**
     * Creates new form TransactionView
     */
    public TransactionView() {
        initComponents();

        // ============================================================
        // CATATAN PENTING:
        // Semua kode di bawah ini (dan method applyFlexibleLayoutFixes(),
        // setupSearchPlaceholder()) SENGAJA diletakkan di LUAR initComponents().
        // initComponents() akan selalu ditimpa ulang oleh NetBeans setiap
        // kali tab Design dibuka, jadi perbaikan layout & fitur apa pun
        // harus ditaruh di sini (di constructor / method lain) supaya
        // tidak hilang lagi jika tab Design tidak sengaja terbuka.
        // ============================================================
        applyFlexibleLayoutFixes();
        setupSearchPlaceholder();
        styleCartArea();

        productGrid.setLayout(new GridLayout(0, 3, 8, 8));
        productGrid.setBackground(Color.WHITE);
        
        // --- Setup model tabel keranjang ---
        cartModel = new DefaultTableModel(
                new String[]{"Produk", "Harga", "Qty", "Subtotal"}, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        cartTable.setModel(cartModel);
        cartTable.setRowHeight(24);
        cartTable.getTableHeader().setReorderingAllowed(false);

        // --- Split pane --- (dividerLocation dinaikkan & resizeWeight diperbesar
        // supaya panel kanan/keranjang lebih ramping, tidak makan tempat berlebihan)
        splitPane.setDividerLocation(600);
        splitPane.setResizeWeight(0.7);

        // --- Search listener ---
        txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                filterProducts();
            }

            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                filterProducts();
            }

            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                filterProducts();
            }
        });
        
            // --- Listener untuk txtBayar (real-time) ---
        txtBayar.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                updateKembalian();
            }
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                updateKembalian();
            }
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                updateKembalian();
            }
        });

        // --- Muat semua produk ---
        loadAllProducts();
        buildCategoryButtons();
    }

    /**
     * Menata ulang ukuran splitPane, scrollCart, dan posisi panel Total/Bayar
     * supaya FLEKSIBEL mengikuti ukuran window (tidak kaku seperti hasil
     * default Form Editor). Dipanggil dari constructor, DI LUAR initComponents(),
     * supaya tidak hilang saat initComponents() diregenerasi ulang oleh NetBeans.
     */
    private void applyFlexibleLayoutFixes() {
        // Ganti productGrid dengan versi Scrollable-aware, supaya grid tidak
        // dipaksa melar tinggi oleh JScrollPane saat produk yang tampil sedikit.
        productGrid = new ScrollableProductGrid();
        scrollProducts.setViewportView(productGrid);

        // --- 1) Panel utama (this): splitPane ikut melar mengisi ruang ---
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(37, 37, 37)
                        .addComponent(lblTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 181, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(14, 14, 14)
                        .addComponent(splitPane, javax.swing.GroupLayout.DEFAULT_SIZE, 869, Short.MAX_VALUE)))
                .addContainerGap(17, 17))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(lblTitle)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(splitPane, javax.swing.GroupLayout.DEFAULT_SIZE, 408, Short.MAX_VALUE)
                .addContainerGap(14, 14))
        );

        // --- 2) rightPanel: TOTAL di paling atas, scrollCart melar, kotak Bayar nempel bawah ---
        javax.swing.GroupLayout rightPanelLayout = new javax.swing.GroupLayout(rightPanel);
        rightPanel.setLayout(rightPanelLayout);
        rightPanelLayout.setHorizontalGroup(
            rightPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(rightPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(rightPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTotal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(scrollCart, javax.swing.GroupLayout.DEFAULT_SIZE, 0, Short.MAX_VALUE)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        rightPanelLayout.setVerticalGroup(
            rightPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(rightPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblTotal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scrollCart, javax.swing.GroupLayout.DEFAULT_SIZE, 256, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(14, 14))
        );

        // --- 3) jPanel1 (kotak Bayar/tombol -- TOTAL sudah dipindah ke atas, TIDAK lagi di sini): konten di-CENTER ---
        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap(0, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtBayar, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblKembalian, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(btnPay, javax.swing.GroupLayout.PREFERRED_SIZE, 320, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(btnRemove, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnClear, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(0, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap(16, 16)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(txtBayar, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblKembalian))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 16, 16)
                .addComponent(btnPay, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED, 14, 14)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnRemove, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnClear, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(16, Short.MAX_VALUE))
        );
    }

    /**
     * Mempercantik area keranjang & pembayaran: tabel keranjang (header gelap,
     * padding rapi), kolom Bayar dengan sudut melengkung, dan tombol
     * Bayar/Hapus Item/Kosongkan dengan sudut melengkung + ukuran lebih besar.
     */
    private void styleCartArea() {
        // --- Kolom Bayar: sudut melengkung + padding lega ---
        txtBayar.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        txtBayar.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                new RoundedBorder(new Color(0xBDC3C7), 10),
                javax.swing.BorderFactory.createEmptyBorder(4, 10, 4, 10)));

        // --- Tombol Bayar/Hapus Item/Kosongkan: sudut melengkung ---
        applyRoundedButton(btnPay, 14);
        applyRoundedButton(btnRemove, 12);
        applyRoundedButton(btnClear, 12);

        // --- Tabel keranjang: header gelap, baris rapi dengan padding ---
        cartTable.setRowHeight(26);
        cartTable.setShowGrid(false);
        cartTable.setIntercellSpacing(new Dimension(0, 0));
        cartTable.setSelectionBackground(new Color(0xD6EAF8));
        cartTable.setSelectionForeground(Color.BLACK);
        cartTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cartTable.setFillsViewportHeight(true);

        javax.swing.table.JTableHeader header = cartTable.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setPreferredSize(new Dimension(header.getWidth(), 32));
        header.setDefaultRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(javax.swing.JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                javax.swing.JLabel c = (javax.swing.JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                c.setBackground(new Color(0x26272B));
                c.setForeground(Color.WHITE);
                c.setHorizontalAlignment(column == 0 ? javax.swing.SwingConstants.LEFT : javax.swing.SwingConstants.CENTER);
                c.setOpaque(true);
                c.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 8, 4, 8));
                return c;
            }
        });

        javax.swing.table.DefaultTableCellRenderer stripedRenderer = new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(javax.swing.JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(0xF4F6F7));
                }
                setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 8, 0, 8));
                setHorizontalAlignment(column == 0 ? javax.swing.SwingConstants.LEFT : javax.swing.SwingConstants.RIGHT);
                return c;
            }
        };
        for (int i = 0; i < cartTable.getColumnCount(); i++) {
            cartTable.getColumnModel().getColumn(i).setCellRenderer(stripedRenderer);
        }
    }

    /** Membuat tombol tampil dengan sudut membulat (tetap pakai warna latar aslinya). */
    private void applyRoundedButton(javax.swing.JButton btn, int radius) {
        Color bg = btn.getBackground();
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setUI(new RoundedButtonUI(bg, radius));
    }

    /** ButtonUI kustom yang menggambar latar tombol sebagai persegi bersudut membulat. */
    private static class RoundedButtonUI extends javax.swing.plaf.basic.BasicButtonUI {
        private final Color bg;
        private final int radius;

        RoundedButtonUI(Color bg, int radius) {
            this.bg = bg;
            this.radius = radius;
        }

        @Override
        public void paint(java.awt.Graphics g, javax.swing.JComponent c) {
            javax.swing.AbstractButton b = (javax.swing.AbstractButton) c;
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            Color fill = b.getModel().isPressed() ? bg.darker()
                    : (b.getModel().isRollover() ? brighten(bg) : bg);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, radius, radius);
            g2.setColor(new Color(0xBDC3C7));
            g2.drawRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, radius, radius);
            g2.dispose();
            super.paint(g, c);
        }

        private Color brighten(Color c) {
            int r = Math.min(255, c.getRed() + 15);
            int g = Math.min(255, c.getGreen() + 15);
            int b = Math.min(255, c.getBlue() + 15);
            return new Color(r, g, b);
        }
    }

    /**
     * Menampilkan teks placeholder "Cari produk..." pada txtSearch saat
     * kolom kosong & belum difokus, mirip placeholder di form HTML.
     * Teks placeholder otomatis hilang saat field difokus, dan muncul lagi
     * saat field kehilangan fokus dalam keadaan kosong. searchShowingPlaceholder
     * dipakai sebagai penanda supaya filterProducts() tidak ikut memakai
     * teks placeholder tersebut sebagai kata kunci pencarian.
     */
    private void setupSearchPlaceholder() {
        final String placeholderText = "\uD83D\uDD0D  Cari produk...";
        final Color placeholderColor = Color.GRAY;
        final Color normalColor = txtSearch.getForeground();

        // --- Ukuran kolom pencarian disamakan dengan kolom Qty (sebelumnya
        // terlalu besar), dengan sudut melengkung supaya lebih modern ---
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        txtSearch.setPreferredSize(new Dimension(txtSearch.getPreferredSize().width, 34));
        txtSearch.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                new RoundedBorder(new Color(0xBDC3C7), 12),
                javax.swing.BorderFactory.createEmptyBorder(3, 10, 3, 10)));

        // Samakan ukuran label "Qty :" dan kolom qty-nya biar sejajar & seimbang
        jLabel2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        txtQtyInput.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        txtQtyInput.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        txtQtyInput.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                new RoundedBorder(new Color(0xBDC3C7), 12),
                javax.swing.BorderFactory.createEmptyBorder(3, 6, 3, 6)));

        // Tampilkan placeholder di awal (field masih kosong & belum fokus)
        searchShowingPlaceholder = true;
        txtSearch.setForeground(placeholderColor);
        txtSearch.setText(placeholderText);

        txtSearch.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if (searchShowingPlaceholder) {
                    searchShowingPlaceholder = false;
                    txtSearch.setText("");
                    txtSearch.setForeground(normalColor);
                }
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                if (txtSearch.getText().isEmpty()) {
                    searchShowingPlaceholder = true;
                    txtSearch.setForeground(placeholderColor);
                    txtSearch.setText(placeholderText);
                }
            }
        });
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitle = new javax.swing.JLabel();
        splitPane = new javax.swing.JSplitPane();
        leftPanel = new javax.swing.JPanel();
        txtSearch = new javax.swing.JTextField();
        categoryPanel = new javax.swing.JPanel();
        btnAll = new javax.swing.JButton();
        btnFood = new javax.swing.JButton();
        btnDrink = new javax.swing.JButton();
        btnOther = new javax.swing.JButton();
        scrollProducts = new javax.swing.JScrollPane();
        productGrid = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        txtQtyInput = new javax.swing.JTextField();
        rightPanel = new javax.swing.JPanel();
        lblTotal = new javax.swing.JLabel();
        scrollCart = new javax.swing.JScrollPane();
        cartTable = new javax.swing.JTable();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        txtBayar = new javax.swing.JTextField();
        lblKembalian = new javax.swing.JLabel();
        btnPay = new javax.swing.JButton();
        btnRemove = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();

        setBackground(new java.awt.Color(45, 52, 71));

        lblTitle.setBackground(new java.awt.Color(153, 255, 255));
        lblTitle.setFont(new java.awt.Font("Serif", 1, 18)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(0, 255, 102));
        lblTitle.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTitle.setText("Transaksi Penjualan");

        splitPane.setDividerLocation(480);

        leftPanel.setBackground(new java.awt.Color(0, 255, 102));

        txtSearch.addActionListener(this::txtSearchActionPerformed);

        btnAll.setIcon(new javax.swing.ImageIcon("C:\\Users\\Pongo\\Downloads\\icon\\icons8-select-all-20.png")); // NOI18N
        btnAll.setText("Semua");
        btnAll.addActionListener(this::btnAllActionPerformed);
        categoryPanel.add(btnAll);

        btnFood.setIcon(new javax.swing.ImageIcon("C:\\Users\\Pongo\\Downloads\\icon\\icons8-food-bar-20.png")); // NOI18N
        btnFood.setText("Makanan");
        btnFood.addActionListener(this::btnFoodActionPerformed);
        categoryPanel.add(btnFood);

        btnDrink.setIcon(new javax.swing.ImageIcon("C:\\Users\\Pongo\\Downloads\\icon\\icons8-drink-20 (1).png")); // NOI18N
        btnDrink.setText("Minuman");
        btnDrink.setToolTipText("");
        btnDrink.addActionListener(this::btnDrinkActionPerformed);
        categoryPanel.add(btnDrink);

        btnOther.setText("Lainnya");
        btnOther.addActionListener(this::btnOtherActionPerformed);
        categoryPanel.add(btnOther);

        scrollProducts.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollProducts.setViewportView(productGrid);

        jLabel2.setText("Qty :");

        txtQtyInput.setText("1");
        txtQtyInput.addActionListener(this::txtQtyInputActionPerformed);

        javax.swing.GroupLayout leftPanelLayout = new javax.swing.GroupLayout(leftPanel);
        leftPanel.setLayout(leftPanelLayout);
        leftPanelLayout.setHorizontalGroup(
            leftPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(leftPanelLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(leftPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(categoryPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(scrollProducts)
                    .addGroup(leftPanelLayout.createSequentialGroup()
                        .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 282, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(txtQtyInput, javax.swing.GroupLayout.PREFERRED_SIZE, 64, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(24, 24, 24))
        );
        leftPanelLayout.setVerticalGroup(
            leftPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(leftPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(leftPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2)
                    .addComponent(txtQtyInput, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(categoryPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scrollProducts, javax.swing.GroupLayout.DEFAULT_SIZE, 327, Short.MAX_VALUE)
                .addContainerGap())
        );

        splitPane.setLeftComponent(leftPanel);

        rightPanel.setBackground(new java.awt.Color(0, 255, 102));
        rightPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTotal.setFont(new java.awt.Font("Serif", 1, 24)); // NOI18N
        lblTotal.setForeground(new java.awt.Color(255, 0, 0));
        lblTotal.setText("TOTAL: Rp 0 (0 item)");
        rightPanel.add(lblTotal, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 20, 370, -1));

        cartTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        scrollCart.setViewportView(cartTable);

        rightPanel.add(scrollCart, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 73, 372, 188));

        jPanel1.setBackground(new java.awt.Color(102, 255, 153));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Serif", 1, 13)); // NOI18N
        jLabel1.setText("Bayar :");
        jPanel1.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 20, 46, -1));

        txtBayar.addActionListener(this::txtBayarActionPerformed);
        jPanel1.add(txtBayar, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 20, 124, -1));

        lblKembalian.setFont(new java.awt.Font("Serif", 1, 13)); // NOI18N
        lblKembalian.setText("Kembalian: Rp 0");
        jPanel1.add(lblKembalian, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 20, 156, -1));

        btnPay.setFont(new java.awt.Font("Serif", 1, 14)); // NOI18N
        btnPay.setText("Bayar");
        btnPay.addActionListener(this::btnPayActionPerformed);
        jPanel1.add(btnPay, new org.netbeans.lib.awtextra.AbsoluteConstraints(37, 59, 303, -1));

        btnRemove.setFont(new java.awt.Font("Serif", 1, 14)); // NOI18N
        btnRemove.setText("Hapus Item");
        btnRemove.addActionListener(this::btnRemoveActionPerformed);
        jPanel1.add(btnRemove, new org.netbeans.lib.awtextra.AbsoluteConstraints(37, 97, 147, -1));

        btnClear.setFont(new java.awt.Font("Serif", 1, 14)); // NOI18N
        btnClear.setText("Kosongkan");
        btnClear.addActionListener(this::btnClearActionPerformed);
        jPanel1.add(btnClear, new org.netbeans.lib.awtextra.AbsoluteConstraints(196, 97, 147, -1));

        rightPanel.add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 273, 372, -1));

        splitPane.setRightComponent(rightPanel);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(37, 37, 37)
                        .addComponent(lblTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 181, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(14, 14, 14)
                        .addComponent(splitPane, javax.swing.GroupLayout.PREFERRED_SIZE, 869, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(17, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(lblTitle)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(splitPane, javax.swing.GroupLayout.PREFERRED_SIZE, 408, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(54, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

        // </editor-fold>                        

    // ============================================================
    // LOAD & FILTER PRODUK (LANGKAH 4)
    // ============================================================
    private void loadAllProducts() {
        allProducts = productController.getAllProducts();
        renderProductGrid(allProducts);
    }

    private void filterProducts() {
        String keyword = searchShowingPlaceholder ? "" : txtSearch.getText().trim().toLowerCase();
        String category = getSelectedCategory();

        List<Product> filtered = new ArrayList<>();
        for (Product p : allProducts) {
            boolean matchKw = keyword.isEmpty()
                    || p.getName().toLowerCase().contains(keyword)
                    || p.getCode().toLowerCase().contains(keyword);
            boolean matchCat = category.equals("Semua")
                    || p.getCategoryName().equalsIgnoreCase(category);
            if (matchKw && matchCat) {
                filtered.add(p);
            }
        }
        renderProductGrid(filtered);
    }

    private String getSelectedCategory() {
        for (Component c : categoryPanel.getComponents()) {
            if (c instanceof JButton) {
                JButton btn = (JButton) c;
                if (btn.getBackground().equals(new Color(52, 120, 200))) {
                    return btn.getText();
                }
            }
        }
        return "Semua";
    }

    private void buildCategoryButtons() {
    //========Mengatur tampilan GRID produk 
    // Scroll vertikal saja, tidak perlu horizontal
    scrollProducts.setHorizontalScrollBarPolicy(
        JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
    scrollProducts.getVerticalScrollBar().setUnitIncrement(20);

    // Kolom grid produk selalu tetap 3, tidak berubah walau window di-resize.
    // (Dulu di sini ada listener yang menghitung ulang jumlah kolom
    //  berdasarkan lebar viewport, sehingga saat panel sempit kolomnya
    //  ikut menyusut jadi 2. Sekarang dikunci 3 kolom.)
    scrollProducts.getViewport().addComponentListener(
        new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                if (productGrid.getLayout() instanceof java.awt.GridLayout) {
                    ((java.awt.GridLayout) productGrid.getLayout()).setColumns(3);
                    productGrid.revalidate();
                    productGrid.repaint();
                }
            }
        });
        
// -------------------------------------------------------
// FIX: rekonfigurasi leftPanel layout supaya txtSearch,
// jLabel2 (Qty:), dan txtQtyInput tampil dalam satu baris
// -------------------------------------------------------
    javax.swing.GroupLayout lpLayout = new javax.swing.GroupLayout(leftPanel);
    leftPanel.setLayout(lpLayout);
    lpLayout.setAutoCreateGaps(false);
    lpLayout.setAutoCreateContainerGaps(false);

    lpLayout.setHorizontalGroup(
        lpLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
        .addGroup(lpLayout.createSequentialGroup()
            .addGap(10)
            .addGroup(lpLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                // Baris 1: [txtSearch] [Qty:] [txtQtyInput]
                .addGroup(lpLayout.createSequentialGroup()
                    .addComponent(txtSearch, 0, 310, Short.MAX_VALUE)
                    .addGap(6)
                    .addComponent(jLabel2)
                    .addGap(4)
                    .addComponent(txtQtyInput, 55, 65, 65))
                // Baris 2: category pills
                .addComponent(categoryPanel, javax.swing.GroupLayout.DEFAULT_SIZE,
                              javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                // Baris 3: grid produk
                .addComponent(scrollProducts, javax.swing.GroupLayout.DEFAULT_SIZE,
                              javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGap(10))
    );

    lpLayout.setVerticalGroup(
        lpLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
        .addGroup(lpLayout.createSequentialGroup()
            .addGap(10)
            // Baris 1 — sejajarkan txtSearch, jLabel2, txtQtyInput secara vertikal (BASELINE)
            .addGroup(lpLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE,
                              javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(jLabel2)
                .addComponent(txtQtyInput, javax.swing.GroupLayout.PREFERRED_SIZE,
                              javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGap(8)
            // Baris 2 — category pills
            .addComponent(categoryPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 35,
                          javax.swing.GroupLayout.PREFERRED_SIZE)
            .addGap(6)
            // Baris 3 — grid produk (fleksibel, mengisi sisa ruang)
            .addComponent(scrollProducts, javax.swing.GroupLayout.DEFAULT_SIZE, 0, Short.MAX_VALUE)
            .addGap(8))
    );
// -------------------------------------------------------
        categoryPanel.removeAll();

        List<Category> cats = productController.getAllCategories();
        List<String> labels = new ArrayList<>();
        labels.add("Semua");
        for (Category cat : cats) {
            labels.add(cat.getName());
        }

        Color activeColor = new Color(52, 120, 200);
        Color inactiveColor = new Color(230, 230, 235);

        for (String label : labels) {
            JButton btn = new JButton(label);
            btn.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            btn.setBorderPainted(false);
            btn.setFocusPainted(false);
            btn.setBackground(label.equals("Semua") ? activeColor : inactiveColor);
            btn.setForeground(label.equals("Semua") ? Color.WHITE : Color.DARK_GRAY);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.addActionListener(e -> {
                for (Component c : categoryPanel.getComponents()) {
                    if (c instanceof JButton) {
                        JButton b = (JButton) c;
                        b.setBackground(inactiveColor);
                        b.setForeground(Color.DARK_GRAY);
                    }
                }
                btn.setBackground(activeColor);
                btn.setForeground(Color.WHITE);
                filterProducts();
            });
            categoryPanel.add(btn);
        }
        categoryPanel.revalidate();
        categoryPanel.repaint();
    }

    private void renderProductGrid(List<Product> products) {
        productGrid.removeAll();

        // Hitung jumlah kolom berdasarkan lebar viewport saat ini
        // Kalau belum ada ukurannya (pertama kali), pakai 3 kolom
//        int viewW = scrollProducts.getViewport().getWidth();
//        int cols  = (viewW > 0) ? Math.max(3, viewW / 145) : 3;  // ← MINIMAL 3
        int cols = 3;  // ← LANGSUNG SET 3
        // GridLayout(0, cols) = baris otomatis sebanyak yang diperlukan
//        productGrid.setLayout(new java.awt.GridLayout(0, cols, 8, 8));
        productGrid.setBorder(
            javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));

        if (products.isEmpty()) {
            JLabel empty = new JLabel(
                "Produk tidak ditemukan", SwingConstants.CENTER);
            empty.setFont(new Font("Segoe UI", Font.ITALIC, 13));
            empty.setForeground(Color.GRAY);
            productGrid.add(empty);
        } else {
            for (Product p : products) {
                productGrid.add(new ProductCardPanel(p, () -> addToCart(p)));
            }
        }

        productGrid.revalidate();
        productGrid.repaint();
    }

    // ============================================================
    // KERANJANG (LANGKAH 4)
    // ============================================================
    private void addToCart(Product product) {
        int qty = 1;
        try {
            qty = Integer.parseInt(txtQtyInput.getText().trim());
            if (qty <= 0) qty = 1;
        } catch (NumberFormatException ex) {
            qty = 1;
        }
        addToCartWithQty(product, qty);
    }
    
    private void addToCartWithQty(Product product, int qty) {
    if (qty <= 0) {
        JOptionPane.showMessageDialog(this,
            "Qty harus lebih dari 0", "Validasi", JOptionPane.WARNING_MESSAGE);
        return;
    }

    // Kalau produk sudah ada di keranjang — tambah qty-nya
    for (TransactionDetail existing : cart) {
        if (existing.getProductId() == product.getId()) {
            int newQty = existing.getQuantity() + qty;
            if (newQty > product.getStock()) {
                JOptionPane.showMessageDialog(this,
                    "Stok tidak cukup!\nTersisa: " + product.getStock()
                    + "\nSudah di keranjang: " + existing.getQuantity(),
                    "Stok Habis", JOptionPane.WARNING_MESSAGE);
                return;
            }
            existing.setQuantity(newQty);
            existing.setSubtotal(product.getPrice().multiply(BigDecimal.valueOf(newQty)));
            refreshCartTable();
            return;
        }
    }

    // Produk belum ada di keranjang
    if (qty > product.getStock()) {
        JOptionPane.showMessageDialog(this,
            "Stok tidak cukup! Tersisa: " + product.getStock(),
            "Stok Habis", JOptionPane.WARNING_MESSAGE);
        return;
    }

    TransactionDetail detail = new TransactionDetail();
    detail.setProductId(product.getId());
    detail.setProductName(product.getName());
    detail.setQuantity(qty);
    detail.setPrice(product.getPrice());
    detail.setSubtotal(product.getPrice().multiply(BigDecimal.valueOf(qty)));
    cart.add(detail);
    refreshCartTable();
}
    
    //Method ini yang dipanggil saat user tekan Enter 
    private void addToCartBySearch() {
    String keyword = txtSearch.getText().trim();
    if (keyword.isEmpty()) return;

    int qty = 1;
    try {
        qty = Integer.parseInt(txtQtyInput.getText().trim());
        if (qty <= 0) qty = 1;
    } catch (NumberFormatException ex) {
        qty = 1;
    }

    // Dukungan format "10*<kode/barcode>" -- ketik angka qty, tanda bintang (*),
    // lalu scan/ketik kode atau barcode produknya. Kalau formatnya cocok,
    // qty dari sini MENIMPA qty dari kolom "Qty" di sebelah kolom pencarian.
    // Cocok juga dipakai lewat scanner: scan barcode yang sudah di-print
    // dengan awalan "10*" (banyak scanner bisa dikonfigurasi begini),
    // atau kasir ketik manual "10*" lalu scan barcode-nya.
    java.util.regex.Matcher qtyMatcher = java.util.regex.Pattern.compile("^(\\d+)\\*(.+)$").matcher(keyword);
    if (qtyMatcher.matches()) {
        int parsedQty = Integer.parseInt(qtyMatcher.group(1));
        if (parsedQty > 0) {
            qty = parsedQty;
        }
        keyword = qtyMatcher.group(2).trim();
    }

    // Cari exact match dulu lewat KODE PRODUK atau BARCODE (lebih cepat untuk kasir,
    // dan ini juga jalur yang dipakai saat scan barcode -- scanner USB/Bluetooth
    // bekerja seperti keyboard: dia "mengetik" digit barcode ke txtSearch lalu
    // otomatis menekan Enter, yang memicu method ini).
    Product found = null;
    for (Product p : allProducts) {
        if (p.getCode().equalsIgnoreCase(keyword)
                || (p.getBarcode() != null && p.getBarcode().equalsIgnoreCase(keyword))) {
            found = p;
            break;
        }
    }

    // Kalau tidak ketemu lewat kode, cari lewat nama
    if (found == null) {
        List<Product> matches = new ArrayList<>();
        for (Product p : allProducts) {
            if (p.getName().toLowerCase().contains(keyword.toLowerCase())) {
                matches.add(p);
            }
        }

        if (matches.size() == 1) {
            // Tepat 1 produk cocok → langsung tambah
            found = matches.get(0);

        } else if (matches.size() > 1) {
            // Lebih dari 1 produk cocok → tampilkan di grid, minta user klik
            renderProductGrid(matches);
            JOptionPane.showMessageDialog(this,
                matches.size() + " produk ditemukan untuk \"" + keyword + "\".\n"
                + "Silakan klik kartu produk yang sesuai.",
                "Beberapa Produk Ditemukan", JOptionPane.INFORMATION_MESSAGE);
            return;

        } else {
            // Tidak ditemukan sama sekali
            JOptionPane.showMessageDialog(this,
                "Produk \"" + keyword + "\" tidak ditemukan.",
                "Tidak Ditemukan", JOptionPane.WARNING_MESSAGE);
            return;
        }
    }

    // Tambahkan ke keranjang
    addToCartWithQty(found, qty);

    // Reset field setelah berhasil tambah
    txtSearch.setText("");
    txtQtyInput.setText("1");
    txtSearch.requestFocus();
    filterProducts(); // kembalikan grid ke tampilan penuh
}
    
 //##################################################################
    //METODE PRODUCT LAMA
    //    private void addToCart(Product product) {
//        // Cek apakah produk sudah ada di keranjang
//        for (int i = 0; i < cart.size(); i++) {
//            if (cart.get(i).getProductId() == product.getId()) {
//                TransactionDetail existing = cart.get(i);
//                int newQty = existing.getQuantity() + 1;
//                if (newQty > product.getStock()) {
//                    JOptionPane.showMessageDialog(this,
//                            "Stok tidak cukup! Tersisa: " + product.getStock(), "Stok Habis",
//                            JOptionPane.WARNING_MESSAGE);
//                    return;
//                }
//                existing.setQuantity(newQty);
//                existing.setSubtotal(product.getPrice().multiply(BigDecimal.valueOf(newQty)));
//                refreshCartTable();
//                return;
//            }
//        }
//        // Produk baru
//        TransactionDetail detail = new TransactionDetail();
//        detail.setProductId(product.getId());
//        detail.setProductName(product.getName());
//        detail.setQuantity(1);
//        detail.setPrice(product.getPrice());
//        detail.setSubtotal(product.getPrice());
//        cart.add(detail);
//        refreshCartTable();
//    }

    private void refreshCartTable() {
        cartModel.setRowCount(0);
        NumberFormat fmt = NumberFormat.getNumberInstance(new Locale("id", "ID"));
        BigDecimal total = BigDecimal.ZERO;
        for (TransactionDetail d : cart) {
            cartModel.addRow(new Object[]{
                d.getProductName(),
                "Rp " + fmt.format(d.getPrice().longValue()),
                d.getQuantity(),
                "Rp " + fmt.format(d.getSubtotal().longValue())
            });
            total = total.add(d.getSubtotal());
        }
        lblTotal.setText("TOTAL: Rp " + fmt.format(total.longValue()));

        // Update label kembalian otomatis jika sudah ada input bayar
        updateKembalian();
    }

    private void updateKembalian() {
        try {
            String bayarStr = txtBayar.getText().replaceAll("[^0-9]", "");
            if (bayarStr.isEmpty()) {
                lblKembalian.setText("Kembalian: -");
                return;
            }
            BigDecimal bayar = new BigDecimal(bayarStr);
            BigDecimal total = getTotal();
            BigDecimal kembali = bayar.subtract(total);
            NumberFormat fmt = NumberFormat.getNumberInstance(new Locale("id", "ID"));
            if (kembali.compareTo(BigDecimal.ZERO) >= 0) {
                lblKembalian.setText("Kembalian: Rp " + fmt.format(kembali.longValue()));
                lblKembalian.setForeground(new Color(34, 139, 34));
            } else {
                lblKembalian.setText("Kurang: Rp " + fmt.format(kembali.abs().longValue()));
                lblKembalian.setForeground(Color.RED);
            }
        } catch (Exception ex) {
            lblKembalian.setText("Kembalian: -");
        }
    }

    private BigDecimal getTotal() {
        return cart.stream().map(TransactionDetail::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void removeFromCart() {
        int row = cartTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih item yang ingin dihapus");
            return;
        }
        cart.remove(row);
        refreshCartTable();
    }

    private void clearCart() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Kosongkan semua item?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            cart.clear();
            refreshCartTable();
        }
    }

    private void processPayment() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Keranjang masih kosong");
            return;
        }
        String bayarStr = txtBayar.getText().replaceAll("[^0-9]", "");
        if (bayarStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Masukkan jumlah pembayaran dulu");
            return;
        }
        BigDecimal bayar = new BigDecimal(bayarStr);
        BigDecimal total = getTotal();
        BigDecimal kembali = bayar.subtract(total);

        if (kembali.compareTo(BigDecimal.ZERO) < 0) {
            JOptionPane.showMessageDialog(this, "Pembayaran kurang!", "Gagal",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        Transaction trx = transactionController.processTransaction(cart, bayar);
        if (trx == null) {
            JOptionPane.showMessageDialog(this, transactionController.getLastError(), "Gagal", JOptionPane.ERROR_MESSAGE);
        } else {
            NumberFormat fmt = NumberFormat.getNumberInstance(new Locale("id", "ID"));
            JOptionPane.showMessageDialog(this,
                    "Transaksi berhasil!\nKembalian: Rp " + fmt.format(kembali.longValue()),
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
            cart.clear();
            txtBayar.setText("");
            lblKembalian.setText("Kembalian: -");
            refreshCartTable();
            loadAllProducts(); // refresh stok di grid

            // Tampilkan preview struk & cetak
            java.awt.Window w = javax.swing.SwingUtilities.getWindowAncestor(this);
            com.pos.util.ReceiptPrinter.showPreview(
                    trx.getTransactionCode(),
                    (w instanceof javax.swing.JFrame) ? (javax.swing.JFrame) w : null);
        }
    }

    // ============================================================
    // EVENT HANDLER (di sini)
    // ============================================================
    
    private void txtSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSearchActionPerformed
        addToCartBySearch();
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSearchActionPerformed

    private void btnAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAllActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnAllActionPerformed

    private void btnFoodActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFoodActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnFoodActionPerformed

    private void btnDrinkActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDrinkActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnDrinkActionPerformed

    private void btnOtherActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnOtherActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnOtherActionPerformed

    private void btnRemoveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRemoveActionPerformed
        removeFromCart();
        // TODO add your handling code here:
    }//GEN-LAST:event_btnRemoveActionPerformed

    private void btnPayActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPayActionPerformed
        processPayment();
        // TODO add your handling code here:
    }//GEN-LAST:event_btnPayActionPerformed

    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
        clearCart();
        // TODO add your handling code here:
    }//GEN-LAST:event_btnClearActionPerformed

    private void txtBayarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBayarActionPerformed
        updateKembalian();
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBayarActionPerformed

    private void txtQtyInputActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtQtyInputActionPerformed
        addToCartBySearch();
        // TODO add your handling code here:
    }//GEN-LAST:event_txtQtyInputActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAll;
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnDrink;
    private javax.swing.JButton btnFood;
    private javax.swing.JButton btnOther;
    private javax.swing.JButton btnPay;
    private javax.swing.JButton btnRemove;
    private javax.swing.JTable cartTable;
    private javax.swing.JPanel categoryPanel;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JLabel lblKembalian;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JPanel leftPanel;
    private javax.swing.JPanel productGrid;
    private javax.swing.JPanel rightPanel;
    private javax.swing.JScrollPane scrollCart;
    private javax.swing.JScrollPane scrollProducts;
    private javax.swing.JSplitPane splitPane;
    private javax.swing.JTextField txtBayar;
    private javax.swing.JTextField txtQtyInput;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables
 
}
