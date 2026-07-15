package com.pos;

import com.pos.view.LoginView;

import javax.swing.*;

/**
 * Entry point aplikasi POS.
 * Menjalankan Look and Feel sistem lalu menampilkan layar Login.
 */
public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> new LoginView().setVisible(true));
    }
}
