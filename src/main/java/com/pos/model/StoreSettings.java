package com.pos.model;

/**
 * Model StoreSettings - merepresentasikan tabel `store_settings`.
 * Selalu cuma ada 1 baris (id = 1) -- dipakai untuk mengisi identitas
 * toko (nama, alamat, telepon, logo, catatan footer) secara dinamis
 * di struk transaksi maupun laporan PDF, supaya tidak perlu di-hardcode
 * di file .jrxml lagi.
 */
public class StoreSettings {
    private int id = 1;
    private String storeName;
    private String address;
    private String phone;
    private String footerNote;
    private byte[] logo;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getStoreName() {
        return storeName;
    }

    public void setStoreName(String storeName) {
        this.storeName = storeName;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getFooterNote() {
        return footerNote;
    }

    public void setFooterNote(String footerNote) {
        this.footerNote = footerNote;
    }

    public byte[] getLogo() {
        return logo;
    }

    public void setLogo(byte[] logo) {
        this.logo = logo;
    }
}
