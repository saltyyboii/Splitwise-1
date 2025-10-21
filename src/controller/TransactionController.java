package controller;

import model.Transaction;
import util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller for transaction and settlement operations
 */
public class TransactionController {
    private Connection connection;

    public TransactionController() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    /**
     * Get all transactions for a user
     */
    public List<Transaction> getUserTransactions(int userId) {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT t.*, " +
                "u1.name AS from_user_name, " +
                "u2.name AS to_user_name " +
                "FROM transactions t " +
                "JOIN users u1 ON t.from_user_id = u1.id " +
                "JOIN users u2 ON t.to_user_id = u2.id " +
                "WHERE t.from_user_id = ? OR t.to_user_id = ? " +
                "ORDER BY t.transaction_date DESC";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, userId);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Transaction transaction = new Transaction();
                transaction.setId(rs.getInt("id"));
                transaction.setFromUserId(rs.getInt("from_user_id"));
                transaction.setToUserId(rs.getInt("to_user_id"));
                transaction.setAmount(rs.getDouble("amount"));
                transaction.setCurrency(rs.getString("currency"));
                transaction.setTransactionDate(rs.getTimestamp("transaction_date").toLocalDateTime());
                transaction.setPaymentMethod(rs.getString("payment_method"));
                transaction.setNotes(rs.getString("notes"));
                transaction.setStatus(rs.getString("status"));
                transactions.add(transaction);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching transactions: " + e.getMessage());
            e.printStackTrace();
        }

        return transactions;
    }

    /**
     * Get recent activity (expenses + transactions)
     */
    public List<String> getRecentActivity(int userId, int limit) {
        List<String> activities = new ArrayList<>();

        // Get recent expenses
        String expenseSql = "SELECT e.date, e.description, e.amount, e.currency, u.name AS payer_name, " +
                "'EXPENSE' AS type " +
                "FROM expenses e " +
                "JOIN users u ON e.payer_id = u.id " +
                "JOIN expense_participants ep ON e.id = ep.expense_id " +
                "WHERE ep.user_id = ? OR e.payer_id = ? " +
                "UNION ALL " +
                "SELECT t.transaction_date AS date, t.notes AS description, t.amount, t.currency, " +
                "u.name AS payer_name, 'PAYMENT' AS type " +
                "FROM transactions t " +
                "JOIN users u ON t.from_user_id = u.id " +
                "WHERE t.from_user_id = ? OR t.to_user_id = ? " +
                "ORDER BY date DESC " +
                "LIMIT ?";

        try (PreparedStatement stmt = connection.prepareStatement(expenseSql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, userId);
            stmt.setInt(3, userId);
            stmt.setInt(4, userId);
            stmt.setInt(5, limit);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String type = rs.getString("type");
                String description = rs.getString("description");
                double amount = rs.getDouble("amount");
                String currency = rs.getString("currency");
                String payerName = rs.getString("payer_name");

                String activity;
                if ("EXPENSE".equals(type)) {
                    activity = String.format("%s added \"%s\" for %s %.2f",
                            payerName, description, currency, amount);
                } else {
                    activity = String.format("%s paid %s %.2f - %s",
                            payerName, currency, amount, description);
                }

                activities.add(activity);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching recent activity: " + e.getMessage());
            e.printStackTrace();
        }

        return activities;
    }

    /**
     * Get transaction statistics for a period
     */
    public double getTransactionTotal(int userId, String period) {
        String sql = "SELECT COALESCE(SUM(amount), 0) AS total " +
                "FROM transactions " +
                "WHERE (from_user_id = ? OR to_user_id = ?) ";

        if ("THIS_MONTH".equals(period)) {
            sql += "AND MONTH(transaction_date) = MONTH(CURRENT_DATE()) " +
                    "AND YEAR(transaction_date) = YEAR(CURRENT_DATE())";
        } else if ("LAST_MONTH".equals(period)) {
            sql += "AND MONTH(transaction_date) = MONTH(DATE_SUB(CURRENT_DATE(), INTERVAL 1 MONTH)) " +
                    "AND YEAR(transaction_date) = YEAR(DATE_SUB(CURRENT_DATE(), INTERVAL 1 MONTH))";
        }

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getDouble("total");
            }
        } catch (SQLException e) {
            System.err.println("Error calculating transaction total: " + e.getMessage());
        }

        return 0.0;
    }

    /**
     * Create a new transaction
     */
    public boolean createTransaction(Transaction transaction) {
        String sql = "INSERT INTO transactions (from_user_id, to_user_id, amount, currency, " +
                "transaction_date, payment_method, notes, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, transaction.getFromUserId());
            stmt.setInt(2, transaction.getToUserId());
            stmt.setDouble(3, transaction.getAmount());
            stmt.setString(4, transaction.getCurrency());
            stmt.setTimestamp(5, Timestamp.valueOf(transaction.getTransactionDate()));
            stmt.setString(6, transaction.getPaymentMethod());
            stmt.setString(7, transaction.getNotes());
            stmt.setString(8, transaction.getStatus());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error creating transaction: " + e.getMessage());
            return false;
        }
    }

    /**
     * Update transaction status
     */
    public boolean updateTransactionStatus(int transactionId, String status) {
        String sql = "UPDATE transactions SET status = ? WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, transactionId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating transaction status: " + e.getMessage());
            return false;
        }
    }

    /**
     * Get monthly average spending
     */
    public double getMonthlyAverageSpending(int userId) {
        String sql = "SELECT AVG(daily_total) AS avg_daily FROM ( " +
                "    SELECT DATE(e.date) AS expense_date, SUM(ep.amount_owed) AS daily_total " +
                "    FROM expense_participants ep " +
                "    JOIN expenses e ON ep.expense_id = e.id " +
                "    WHERE ep.user_id = ? " +
                "    AND MONTH(e.date) = MONTH(CURRENT_DATE()) " +
                "    AND YEAR(e.date) = YEAR(CURRENT_DATE()) " +
                "    GROUP BY DATE(e.date) " +
                ") AS daily_expenses";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getDouble("avg_daily");
            }
        } catch (SQLException e) {
            System.err.println("Error calculating average: " + e.getMessage());
        }

        return 0.0;
    }
}
