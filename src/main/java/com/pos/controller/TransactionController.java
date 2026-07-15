package com.pos.controller;

import com.pos.dao.TransactionDAO;
import com.pos.model.Transaction;
import com.pos.model.TransactionDetail;
import com.pos.util.SessionManager;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Controller untuk proses transaksi penjualan (kasir).
 */
public class TransactionController {

    private final TransactionDAO transactionDAO = new TransactionDAO();
    private String lastError;

    public String getLastError() {
        return lastError;
    }

    /**
     * Memproses transaksi: validasi pembayaran, generate kode transaksi,
     * lalu menyimpan transaksi beserta detail dan mengurangi stok produk.
     *
     * @return objek Transaction (berisi kode transaksi, dsb) jika berhasil,
     *         atau null jika gagal — pesan errornya bisa diambil lewat getLastError().
     */
    public Transaction processTransaction(List<TransactionDetail> cart, BigDecimal payment) {
        lastError = null;
        if (cart == null || cart.isEmpty()) {
            lastError = "Keranjang masih kosong";
            return null;
        }
        if (payment == null) {
            lastError = "Jumlah pembayaran tidak valid";
            return null;
        }

        BigDecimal total = BigDecimal.ZERO;
        for (TransactionDetail d : cart) total = total.add(d.getSubtotal());

        if (payment.compareTo(total) < 0) {
            lastError = "Jumlah pembayaran kurang dari total belanja";
            return null;
        }

        Transaction trx = new Transaction();
        trx.setTransactionCode(generateTransactionCode());
        trx.setUserId(SessionManager.getCurrentUser().getId());
        trx.setTotal(total);
        trx.setPayment(payment);
        trx.setChangeAmount(payment.subtract(total));
        trx.setDetails(cart);

        boolean success = transactionDAO.saveTransaction(trx);
        if (!success) {
            lastError = "Transaksi gagal disimpan, periksa kembali ketersediaan stok produk";
            return null;
        }
        return trx;
    }

    private String generateTransactionCode() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return "TRX" + timestamp;
    }
}
