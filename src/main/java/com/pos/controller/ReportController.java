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

    public List<Transaction> getAllTransactions() {
        return transactionDAO.getAllTransactions();
    }

    public List<Transaction> getTransactions(String startDate, String endDate) {
        return transactionDAO.getTransactionsByDateRange(startDate, endDate);
    }

    public List<Transaction> getTransactionsByMonth(int year, int month) {
        return transactionDAO.getTransactionsByMonth(year, month);
    }

    public List<Transaction> getTransactionsByYear(int year) {
        return transactionDAO.getTransactionsByYear(year);
    }

    public BigDecimal getTotalSales(List<Transaction> transactions) {
        BigDecimal total = BigDecimal.ZERO;
        for (Transaction t : transactions) total = total.add(t.getTotal());
        return total;
    }

    public List<Object[]> getBestSellingProducts(String startDate, String endDate) {
        return transactionDAO.getBestSellingProducts(startDate, endDate, 10);
    }

    public List<Object[]> getBestSellingProductsAll() {
        return transactionDAO.getBestSellingProducts(null, null, 10);
    }

    public List<Object[]> getWorstSellingProducts(String startDate, String endDate) {
        return transactionDAO.getWorstSellingProducts(startDate, endDate, 10);
    }

    public List<Object[]> getWorstSellingProductsAll() {
        return transactionDAO.getWorstSellingProducts(null, null, 10);
    }
}
