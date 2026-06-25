/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.pos.controller;

/**
 *
 * @author ridog
 */

import com.pos.dao.UserDAO;
import com.pos.model.User;
import com.pos.util.SessionManager;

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
