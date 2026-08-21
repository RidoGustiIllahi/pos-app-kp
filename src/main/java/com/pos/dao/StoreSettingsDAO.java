package com.pos.dao;

import com.pos.database.DatabaseConnection;
import com.pos.model.StoreSettings;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Data Access Object untuk tabel `store_settings` (selalu cuma 1 baris, id=1).
 */
public class StoreSettingsDAO {

    /** @return pengaturan toko yang tersimpan, atau nilai default kalau baris id=1 belum ada. */
    public StoreSettings getSettings() {
        String sql = "SELECT * FROM store_settings WHERE id = 1";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                StoreSettings s = new StoreSettings();
                s.setId(rs.getInt("id"));
                s.setStoreName(rs.getString("store_name"));
                s.setAddress(rs.getString("address"));
                s.setPhone(rs.getString("phone"));
                s.setFooterNote(rs.getString("footer_note"));
                s.setLogo(rs.getBytes("logo"));
                return s;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        // Fallback kalau baris id=1 belum pernah ada (mis. lupa jalankan migrasi)
        StoreSettings fallback = new StoreSettings();
        fallback.setStoreName("Nama Toko");
        fallback.setAddress("Alamat toko belum diatur");
        fallback.setPhone("-");
        fallback.setFooterNote("Terima kasih telah berbelanja");
        return fallback;
    }

    /** UPSERT: kalau baris id=1 belum ada, dibuat; kalau sudah ada, diperbarui. */
    public boolean saveSettings(StoreSettings s) {
        String sql = "INSERT INTO store_settings (id, store_name, address, phone, footer_note, logo) " +
                     "VALUES (1, ?, ?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE store_name=VALUES(store_name), address=VALUES(address), " +
                     "phone=VALUES(phone), footer_note=VALUES(footer_note), logo=VALUES(logo)";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, s.getStoreName());
            ps.setString(2, s.getAddress());
            ps.setString(3, s.getPhone());
            ps.setString(4, s.getFooterNote());
            if (s.getLogo() != null) {
                ps.setBytes(5, s.getLogo());
            } else {
                ps.setNull(5, java.sql.Types.LONGVARBINARY);
            }
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
