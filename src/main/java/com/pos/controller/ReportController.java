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

import java.math.BigDecimal;
import java.util.List;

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
