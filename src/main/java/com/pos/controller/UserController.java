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

import java.util.List;

public class UserController {
    private final UserDAO userDAO = new UserDAO();

    public List<User> getAllUsers() {
        return userDAO.getAllUsers();
    }

    public String addUser(User user) {
        if (user.getUsername() == null || user.getUsername().isBlank()) return "Username tidak boleh kosong";
        if (userDAO.usernameExists(user.getUsername())) return "Username sudah digunakan";
        if (user.getPassword() == null || user.getPassword().length() < 4) return "Password minimal 4 karakter";
        if (user.getFullName() == null || user.getFullName().isBlank()) return "Nama lengkap tidak boleh kosong";

        return userDAO.addUser(user) ? null : "Gagal menambahkan user";
    }

    public String updateUser(User user, boolean changePassword) {
        if (user.getFullName() == null || user.getFullName().isBlank()) return "Nama lengkap tidak boleh kosong";
        if (changePassword && user.getPassword().length() < 4) return "Password minimal 4 karakter";

        return userDAO.updateUser(user, changePassword) ? null : "Gagal memperbarui user";
    }

    public boolean deleteUser(int id) {
        return userDAO.deleteUser(id);
    }
}
