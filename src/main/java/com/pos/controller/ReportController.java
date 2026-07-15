package com.pos.controller;

import com.pos.dao.TransactionDAO;
import com.pos.model.Transaction;

import java.math.BigDecimal;
import java.util.List;

/**
 * Controller untuk laporan penjualan.
 */
public class ReportController {

    private final TransactionDAO transactionDAO = new TransactionDAO();

    public List<Transaction> getTransactions(String startDate, String endDate) {
        return transactionDAO.getTransactionsByDateRange(startDate, endDate);
    }

    public BigDecimal getTotalSales(List<Transaction> transactions) {
        BigDecimal total = BigDecimal.ZERO;
        for (Transaction t : transactions) total = total.add(t.getTotal());
        return total;
    }

    public List<Object[]> getBestSellingProducts(String startDate, String endDate) {
        return transactionDAO.getBestSellingProducts(startDate, endDate, 10);
    }
}
