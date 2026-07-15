package com.pos.controller;

import com.pos.dao.UserDAO;
import com.pos.model.User;
import com.pos.util.SessionManager;

/**
 * Controller untuk proses autentikasi/login.
 */
public class LoginController {

    private final UserDAO userDAO = new UserDAO();

    /**
     * @return User jika login berhasil, null jika username/password salah.
     */
    public User login(String username, String password) {
        User user = userDAO.login(username, password);
        if (user != null) {
            SessionManager.setCurrentUser(user);
        }
        return user;
    }
}
