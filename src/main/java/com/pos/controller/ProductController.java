/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.pos.controller;

/**
 *
 * @author ridog
 */

import com.pos.dao.CategoryDAO;
import com.pos.dao.ProductDAO;
import com.pos.model.Category;
import com.pos.model.Product;

import java.util.List;

public class ProductController {
    private final ProductDAO productDAO = new ProductDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    public List<Product> getAllProducts() {
        return productDAO.getAllProducts();
    }

    public List<Product> searchProducts(String keyword) {
        return productDAO.searchProducts(keyword);
    }

    public List<Category> getAllCategories() {
        return categoryDAO.getAllCategories();
    }

    public Product getProductByCode(String code) {
        return productDAO.getProductByCode(code);
    }

    /**
     * @return null jika berhasil, atau pesan error jika validasi gagal.
     */
    public String addProduct(Product p) {
        if (p.getCode() == null || p.getCode().isBlank()) return "Kode produk tidak boleh kosong";
        if (p.getName() == null || p.getName().isBlank()) return "Nama produk tidak boleh kosong";
        if (productDAO.getProductByCode(p.getCode()) != null) return "Kode produk sudah digunakan";
        if (p.getPrice() == null || p.getPrice().signum() < 0) return "Harga tidak valid";
        if (p.getStock() < 0) return "Stok tidak boleh negatif";

        return productDAO.addProduct(p) ? null : "Gagal menyimpan produk";
    }

    public String updateProduct(Product p) {
        if (p.getName() == null || p.getName().isBlank()) return "Nama produk tidak boleh kosong";
        if (p.getPrice() == null || p.getPrice().signum() < 0) return "Harga tidak valid";
        if (p.getStock() < 0) return "Stok tidak boleh negatif";

        return productDAO.updateProduct(p) ? null : "Gagal memperbarui produk";
    }

    public boolean deleteProduct(int id) {
        return productDAO.deleteProduct(id);
    }
}