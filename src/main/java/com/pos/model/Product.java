package com.pos.model;

import java.math.BigDecimal;

/**
 * Model Product - merepresentasikan tabel `products`.
 */
public class Product {
    private int id;
    private String code;
    private String barcode;
    private String name;
    private int categoryId;
    private String categoryName; // hasil join, hanya untuk tampilan
    private BigDecimal price;
    private int stock;
    private String imagePath;
    private byte[] imageData;

    public Product() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }
    
    public String getImagePath() { 
        return imagePath; 
    }
    
    public void setImagePath(String imagePath) {
        this.imagePath = imagePath; 
    }

    public byte[] getImageData() {
        return imageData;
    }

    public void setImageData(byte[] imageData) {
        this.imageData = imageData;
    }

    @Override
    public String toString() {
        return code + " - " + name;
    }
}
