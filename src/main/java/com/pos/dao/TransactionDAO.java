package com.pos.dao;

import com.pos.database.DatabaseConnection;
import com.pos.model.Transaction;
import com.pos.model.TransactionDetail;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object untuk tabel `transactions` dan `transaction_details`.
 * Proses penyimpanan transaksi menggunakan JDBC transaction (commit/rollback)
 * agar data header, detail, dan pengurangan stok selalu konsisten (atomic).
 */
public class TransactionDAO {

    public boolean saveTransaction(Transaction trx) {
        Connection conn = DatabaseConnection.getConnection();
        String sqlTrx = "INSERT INTO transactions (transaction_code, user_id, total, payment, change_amount) VALUES (?, ?, ?, ?, ?)";
        String sqlDetail = "INSERT INTO transaction_details (transaction_id, product_id, product_name, quantity, price, subtotal) VALUES (?, ?, ?, ?, ?, ?)";
        String sqlStock = "UPDATE products SET stock = stock - ? WHERE id = ? AND stock >= ?";

        try {
            conn.setAutoCommit(false);

            int transactionId;
            try (PreparedStatement ps = conn.prepareStatement(sqlTrx, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, trx.getTransactionCode());
                ps.setInt(2, trx.getUserId());
                ps.setBigDecimal(3, trx.getTotal());
                ps.setBigDecimal(4, trx.getPayment());
                ps.setBigDecimal(5, trx.getChangeAmount());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) throw new SQLException("Gagal mendapatkan ID transaksi");
                    transactionId = keys.getInt(1);
                }
            }

            for (TransactionDetail d : trx.getDetails()) {
                try (PreparedStatement ps = conn.prepareStatement(sqlDetail)) {
                    ps.setInt(1, transactionId);
                    ps.setInt(2, d.getProductId());
                    ps.setString(3, d.getProductName());
                    ps.setInt(4, d.getQuantity());
                    ps.setBigDecimal(5, d.getPrice());
                    ps.setBigDecimal(6, d.getSubtotal());
                    ps.executeUpdate();
                }

                // Kurangi stok produk, hanya berhasil jika stok masih cukup
                try (PreparedStatement ps = conn.prepareStatement(sqlStock)) {
                    ps.setInt(1, d.getQuantity());
                    ps.setInt(2, d.getProductId());
                    ps.setInt(3, d.getQuantity());
                    int rows = ps.executeUpdate();
                    if (rows == 0) {
                        throw new SQLException("Stok tidak cukup untuk produk: " + d.getProductName());
                    }
                }
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            return false;
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public List<Transaction> getTransactionsByDateRange(String startDate, String endDate) {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT t.*, u.full_name AS cashier_name FROM transactions t " +
                     "JOIN users u ON t.user_id = u.id " +
                     "WHERE DATE(t.transaction_date) BETWEEN ? AND ? " +
                     "ORDER BY t.transaction_date DESC";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, startDate);
            ps.setString(2, endDate);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Transaction t = new Transaction();
                    t.setId(rs.getInt("id"));
                    t.setTransactionCode(rs.getString("transaction_code"));
                    t.setUserId(rs.getInt("user_id"));
                    t.setUsername(rs.getString("cashier_name"));
                    t.setTotal(rs.getBigDecimal("total"));
                    t.setPayment(rs.getBigDecimal("payment"));
                    t.setChangeAmount(rs.getBigDecimal("change_amount"));
                    Timestamp ts = rs.getTimestamp("transaction_date");
                    t.setTransactionDate(ts != null ? ts.toLocalDateTime() : null);
                    list.add(t);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<TransactionDetail> getDetailsByTransactionId(int transactionId) {
        List<TransactionDetail> list = new ArrayList<>();
        String sql = "SELECT * FROM transaction_details WHERE transaction_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, transactionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TransactionDetail d = new TransactionDetail();
                    d.setId(rs.getInt("id"));
                    d.setTransactionId(rs.getInt("transaction_id"));
                    d.setProductId(rs.getInt("product_id"));
                    d.setProductName(rs.getString("product_name"));
                    d.setQuantity(rs.getInt("quantity"));
                    d.setPrice(rs.getBigDecimal("price"));
                    d.setSubtotal(rs.getBigDecimal("subtotal"));
                    list.add(d);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Object[]> getBestSellingProducts(String startDate, String endDate, int limit) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT td.product_name, SUM(td.quantity) AS total_qty, SUM(td.subtotal) AS total_sales " +
                     "FROM transaction_details td " +
                     "JOIN transactions t ON td.transaction_id = t.id " +
                     "WHERE DATE(t.transaction_date) BETWEEN ? AND ? " +
                     "GROUP BY td.product_name ORDER BY total_qty DESC LIMIT ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, startDate);
            ps.setString(2, endDate);
            ps.setInt(3, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                            rs.getString("product_name"),
                            rs.getInt("total_qty"),
                            rs.getBigDecimal("total_sales")
                    });
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public BigDecimal getTotalSalesByDate(String date) {
        String sql = "SELECT SUM(total) AS total FROM transactions WHERE DATE(transaction_date) = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, date);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getBigDecimal("total") != null) {
                    return rs.getBigDecimal("total");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return BigDecimal.ZERO;
    }
}
