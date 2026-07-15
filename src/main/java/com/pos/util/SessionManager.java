package com.pos.util;

import com.pos.model.User;

/**
 * Menyimpan informasi user yang sedang login selama aplikasi berjalan.
 * Digunakan untuk pengecekan role (admin/kasir) di seluruh aplikasi.
 */
public class SessionManager {

    private static User currentUser;

    private SessionManager() {
    }

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void logout() {
        currentUser = null;
    }
}
