package com.pos.view;

import com.pos.model.User;
import com.pos.util.SessionManager;

import javax.swing.*;
import java.awt.*;

/**
 * Dashboard utama setelah login. Sidebar menu ditampilkan berbeda
 * tergantung role: admin melihat semua menu, kasir hanya melihat
 * menu Transaksi dan Laporan.
 */
public class MainView extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    public MainView() {
        User user = SessionManager.getCurrentUser();

        setTitle("Aplikasi POS - " + user.getFullName() + " (" + user.getRole().toUpperCase() + ")");
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        contentPanel.add(new TransactionView(), "transaksi");
        contentPanel.add(new ReportView(), "laporan");
        if (user.isAdmin()) {
            contentPanel.add(new ProductView(), "produk");
            contentPanel.add(new UserManagementView(), "user");
            contentPanel.add(new SettingsView(), "pengaturan");
        }

        SidebarPanel sidebarPanel = new SidebarPanel();
        sidebarPanel.configure(user,
        () -> cardLayout.show(contentPanel, "transaksi"),
        () -> cardLayout.show(contentPanel, "produk"),
        () -> cardLayout.show(contentPanel, "user"),
        () -> cardLayout.show(contentPanel, "pengaturan"),
        () -> cardLayout.show(contentPanel, "laporan"),
        this::doLogout
);
add(sidebarPanel, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        cardLayout.show(contentPanel, "transaksi");
    }

    private JPanel buildSidebar(User user) {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(210, 0));
        sidebar.setBackground(new Color(45, 52, 71));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));

        JLabel lblUser = new JLabel(user.getFullName());
        lblUser.setForeground(Color.WHITE);
        lblUser.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblUser.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblRole = new JLabel("(" + user.getRole().toUpperCase() + ")");
        lblRole.setForeground(Color.LIGHT_GRAY);
        lblRole.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(lblUser);
        sidebar.add(lblRole);
        sidebar.add(Box.createVerticalStrut(25));

        sidebar.add(menuButton("Transaksi Penjualan", () -> cardLayout.show(contentPanel, "transaksi")));
        sidebar.add(Box.createVerticalStrut(8));

        if (user.isAdmin()) {
            sidebar.add(menuButton("Manajemen Produk", () -> cardLayout.show(contentPanel, "produk")));
            sidebar.add(Box.createVerticalStrut(8));
            sidebar.add(menuButton("Manajemen User", () -> cardLayout.show(contentPanel, "user")));
            sidebar.add(Box.createVerticalStrut(8));
        }

        sidebar.add(menuButton("Laporan Penjualan", () -> cardLayout.show(contentPanel, "laporan")));

        sidebar.add(Box.createVerticalGlue());
        sidebar.add(menuButton("Logout", this::doLogout));

        return sidebar;
    }

    private JButton menuButton(String text, Runnable action) {
        JButton btn = new JButton(text);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(190, 36));
        btn.setFocusPainted(false);
        btn.addActionListener(e -> action.run());
        return btn;
    }

    private void doLogout() {
        int confirm = JOptionPane.showConfirmDialog(this, "Yakin ingin logout?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            SessionManager.logout();
            dispose();
            SwingUtilities.invokeLater(() -> new LoginView().setVisible(true));
        }
    }
}
