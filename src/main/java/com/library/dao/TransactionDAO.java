package com.library.dao;

import com.library.model.Transaction;
import com.library.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    public void issueBook(int bookId, int memberId) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Start transaction

            // 1. Insert transaction
            String insertTxQuery = "INSERT INTO transactions (book_id, member_id, issue_date, status) VALUES (?, ?, CURDATE(), 'ISSUED')";
            try (PreparedStatement pstmt = conn.prepareStatement(insertTxQuery)) {
                pstmt.setInt(1, bookId);
                pstmt.setInt(2, memberId);
                pstmt.executeUpdate();
            }

            // 2. Decrement book availability
            String updateBookQuery = "UPDATE books SET available_copies = available_copies - 1 WHERE id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(updateBookQuery)) {
                pstmt.setInt(1, bookId);
                pstmt.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public void returnBook(int transactionId, int bookId) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Start transaction

            // 1. Update transaction
            String updateTxQuery = "UPDATE transactions SET return_date = CURDATE(), status = 'RETURNED' WHERE id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(updateTxQuery)) {
                pstmt.setInt(1, transactionId);
                pstmt.executeUpdate();
            }

            // 2. Increment book availability
            String updateBookQuery = "UPDATE books SET available_copies = available_copies + 1 WHERE id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(updateBookQuery)) {
                pstmt.setInt(1, bookId);
                pstmt.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public List<Transaction> getAllTransactions() throws SQLException {
        List<Transaction> transactions = new ArrayList<>();
        String query = "SELECT * FROM transactions ORDER BY id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                Transaction transaction = new Transaction(
                        rs.getInt("id"),
                        rs.getInt("book_id"),
                        rs.getInt("member_id"),
                        rs.getDate("issue_date"),
                        rs.getDate("return_date"),
                        rs.getString("status")
                );
                transactions.add(transaction);
            }
        }
        return transactions;
    }
    
    public List<Transaction> getActiveTransactions() throws SQLException {
        List<Transaction> transactions = new ArrayList<>();
        String query = "SELECT * FROM transactions WHERE status = 'ISSUED' ORDER BY id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                Transaction transaction = new Transaction(
                        rs.getInt("id"),
                        rs.getInt("book_id"),
                        rs.getInt("member_id"),
                        rs.getDate("issue_date"),
                        rs.getDate("return_date"),
                        rs.getString("status")
                );
                transactions.add(transaction);
            }
        }
        return transactions;
    }
}
