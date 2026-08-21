package com.pos.controller;

import com.pos.dao.CategoryDAO;
import com.pos.dao.ProductDAO;
import com.pos.model.Category;
import com.pos.model.Product;

import java.util.List;

/**
 * Controller untuk manajemen produk: validasi data sebelum disimpan ke database.
 */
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

    /** Dipakai saat scan barcode di Transaksi Penjualan. */
    public Product getProductByBarcode(String barcode) {
        return productDAO.getProductByBarcode(barcode);
    }

    /**
     * @return null jika berhasil, atau pesan error jika validasi gagal.
     */
    public String addProduct(Product p) {
        if (p.getCode() == null || p.getCode().isBlank()) return "Kode produk tidak boleh kosong";
        if (p.getName() == null || p.getName().isBlank()) return "Nama produk tidak boleh kosong";
        if (productDAO.getProductByCode(p.getCode()) != null) return "Kode produk sudah digunakan";
        if (p.getBarcode() != null && !p.getBarcode().isBlank() && productDAO.getProductByBarcode(p.getBarcode()) != null) {
            return "Barcode ini sudah terdaftar untuk produk lain";
        }
        if (p.getPrice() == null || p.getPrice().signum() < 0) return "Harga tidak valid";
        if (p.getStock() < 0) return "Stok tidak boleh negatif";

        return productDAO.addProduct(p) ? null : "Gagal menyimpan produk";
    }

    public String updateProduct(Product p) {
        if (p.getName() == null || p.getName().isBlank()) return "Nama produk tidak boleh kosong";
        if (p.getBarcode() != null && !p.getBarcode().isBlank()
                && productDAO.getProductByBarcodeExcludingId(p.getBarcode(), p.getId()) != null) {
            return "Barcode ini sudah terdaftar untuk produk lain";
        }
        if (p.getPrice() == null || p.getPrice().signum() < 0) return "Harga tidak valid";
        if (p.getStock() < 0) return "Stok tidak boleh negatif";

        return productDAO.updateProduct(p) ? null : "Gagal memperbarui produk";
    }

    public boolean deleteProduct(int id) {
        return productDAO.deleteProduct(id);
    }
}
