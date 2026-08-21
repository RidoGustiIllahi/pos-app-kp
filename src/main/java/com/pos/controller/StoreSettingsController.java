package com.pos.controller;

import com.pos.dao.StoreSettingsDAO;
import com.pos.model.StoreSettings;

/**
 * Controller untuk Pengaturan Toko.
 */
public class StoreSettingsController {

    private final StoreSettingsDAO storeSettingsDAO = new StoreSettingsDAO();

    public StoreSettings getSettings() {
        return storeSettingsDAO.getSettings();
    }

    /**
     * @return null jika berhasil, atau pesan error jika validasi gagal.
     */
    public String saveSettings(StoreSettings s) {
        if (s.getStoreName() == null || s.getStoreName().isBlank()) {
            return "Nama toko tidak boleh kosong";
        }
        return storeSettingsDAO.saveSettings(s) ? null : "Gagal menyimpan pengaturan toko";
    }
}
