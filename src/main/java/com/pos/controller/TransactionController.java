/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.pos.controller;

/**
 *
 * @author ridog
 */

import com.pos.dao.TransactionDAO;
import com.pos.model.Transaction;
import com.pos.model.TransactionDetail;
import com.pos.util.SessionManager;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class TransactionController {
    private final TransactionDAO transactionDAO = new TransactionDAO();

    /**
     * Memproses transaksi: validasi pembayaran, generate kode transaksi,
     * lalu menyimpan transaksi beserta detail dan mengurangi stok produk.
     *
     * @return null jika berhasil, atau pesan error jika gagal.
     */
    public String processTransaction(List<TransactionDetail> cart, BigDecimal payment) {
        if (cart == null || cart.isEmpty()) return "Keranjang masih kosong";
        if (payment == null) return "Jumlah pembayaran tidak valid";

        BigDecimal total = BigDecimal.ZERO;
        for (TransactionDetail d : cart) total = total.add(d.getSubtotal());

        if (payment.compareTo(total) < 0) return "Jumlah pembayaran kurang dari total belanja";

        Transaction trx = new Transaction();
        trx.setTransactionCode(generateTransactionCode());
        trx.setUserId(SessionManager.getCurrentUser().getId());
        trx.setTotal(total);
        trx.setPayment(payment);
        trx.setChangeAmount(payment.subtract(total));
        trx.setDetails(cart);

        boolean success = transactionDAO.saveTransaction(trx);
        return success ? null : "Transaksi gagal disimpan, periksa kembali ketersediaan stok produk";
    }

    private String generateTransactionCode() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return "TRX" + timestamp;
    }
}
