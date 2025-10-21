package controller;

import model.Balance;
import util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller for balance-related operations
 */
public class BalanceController {
    private Connection connection;

    public BalanceController() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    /**
     * Get all balances for a user (what they owe and are owed)
     */
    public List<Balance> getUserBalances(int userId) {
        List<Balance> balances = new ArrayList<>();
        Map<String, Balance> balanceMap = new HashMap<>();

        String sql = "SELECT " +
                "    ep.user_id AS debtor_id, " +
                "    u1.name AS debtor_name, " +
                "    e.payer_id AS creditor_id, " +
                "    u2.name AS creditor_name, " +
                "    SUM(ep.amount_owed) AS total_amount, " +
                "    e.currency " +
                "FROM expense_participants ep " +
                "JOIN expenses e ON ep.expense_id = e.id " +
                "JOIN users u1 ON ep.user_id = u1.id " +
                "JOIN users u2 ON e.payer_id = u2.id " +
                "WHERE (ep.user_id = ? OR e.payer_id = ?) " +
                "  AND e.is_settled = FALSE " +
                "  AND ep.user_id != e.payer_id " +
                "GROUP BY ep.user_id, e.payer_id, e.currency " +
                "HAVING total_amount > 0 " +
                "ORDER BY total_amount DESC";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, userId);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                int debtorId = rs.getInt("debtor_id");
                String debtorName = rs.getString("debtor_name");
                int creditorId = rs.getInt("creditor_id");
                String creditorName = rs.getString("creditor_name");
                double amount = rs.getDouble("total_amount");
                String currency = rs.getString("currency");

                Balance balance = new Balance();
                balance.setCurrency(currency);
                balance.setAmount(amount);

                // If current user is the debtor
                if (debtorId == userId) {
                    balance.setUserId(creditorId);
                    balance.setUserName(creditorName);
                    balance.setOwedByCurrentUser(true);
                }
                // If current user is the creditor
                else {
                    balance.setUserId(debtorId);
                    balance.setUserName(debtorName);
                    balance.setOwedByCurrentUser(false);
                }

                // Aggregate balances for same user
                String key = balance.getUserId() + "_" + currency + "_" + balance.isOwedByCurrentUser();
                if (balanceMap.containsKey(key)) {
                    Balance existing = balanceMap.get(key);
                    existing.setAmount(existing.getAmount() + amount);
                } else {
                    balanceMap.put(key, balance);
                }
            }

            balances.addAll(balanceMap.values());
        } catch (SQLException e) {
            System.err.println("Error fetching user balances: " + e.getMessage());
            e.printStackTrace();
        }

        return balances;
    }

    /**
     * Get total amount user owes to others
     */
    public double getTotalOwedByUser(int userId) {
        String sql = "SELECT COALESCE(SUM(ep.amount_owed), 0) AS total " +
                "FROM expense_participants ep " +
                "JOIN expenses e ON ep.expense_id = e.id " +
                "WHERE ep.user_id = ? AND e.is_settled = FALSE";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getDouble("total");
            }
        } catch (SQLException e) {
            System.err.println("Error calculating owed amount: " + e.getMessage());
        }
        return 0.0;
    }

    /**
     * Get total amount owed to user by others
     */
    public double getTotalOwedToUser(int userId) {
        String sql = "SELECT COALESCE(SUM(ep.amount_owed), 0) AS total " +
                "FROM expense_participants ep " +
                "JOIN expenses e ON ep.expense_id = e.id " +
                "WHERE e.payer_id = ? AND e.is_settled = FALSE AND ep.user_id != ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getDouble("total");
            }
        } catch (SQLException e) {
            System.err.println("Error calculating owed to amount: " + e.getMessage());
        }
        return 0.0;
    }

    /**
     * Get net balance for user (positive = owed to user, negative = user owes)
     */
    public double getNetBalance(int userId) {
        return getTotalOwedToUser(userId) - getTotalOwedByUser(userId);
    }

    /**
     * Get balance summary statistics
     */
    public Map<String, Double> getBalanceSummary(int userId) {
        Map<String, Double> summary = new HashMap<>();
        summary.put("totalOwed", getTotalOwedByUser(userId));
        summary.put("totalOwedTo", getTotalOwedToUser(userId));
        summary.put("netBalance", getNetBalance(userId));
        return summary;
    }

    /**
     * Get filtered balances (you owe or you're owed)
     */
    public List<Balance> getFilteredBalances(int userId, String filter) {
        List<Balance> allBalances = getUserBalances(userId);
        List<Balance> filtered = new ArrayList<>();

        for (Balance balance : allBalances) {
            if ("You Owe".equals(filter) && balance.isOwedByCurrentUser()) {
                filtered.add(balance);
            } else if ("You're Owed".equals(filter) && !balance.isOwedByCurrentUser()) {
                filtered.add(balance);
            } else if ("All".equals(filter) || "Settled".equals(filter)) {
                filtered.add(balance);
            }
        }

        return filtered;
    }

    /**
     * Settle balance between two users
     */
    public boolean settleBalance(int payerId, int receiverId, double amount, String currency, String notes) {
        String settlementSql = "INSERT INTO settlements (payer_id, receiver_id, amount, currency, settlement_date, notes) "
                +
                "VALUES (?, ?, ?, ?, NOW(), ?)";

        String transactionSql = "INSERT INTO transactions (from_user_id, to_user_id, amount, currency, transaction_date, "
                +
                "payment_method, notes, status) VALUES (?, ?, ?, ?, NOW(), 'UPI', ?, 'COMPLETED')";

        try {
            connection.setAutoCommit(false);

            // Insert settlement record
            PreparedStatement settlementStmt = connection.prepareStatement(settlementSql);
            settlementStmt.setInt(1, payerId);
            settlementStmt.setInt(2, receiverId);
            settlementStmt.setDouble(3, amount);
            settlementStmt.setString(4, currency);
            settlementStmt.setString(5, notes);
            settlementStmt.executeUpdate();

            // Insert transaction record
            PreparedStatement transactionStmt = connection.prepareStatement(transactionSql);
            transactionStmt.setInt(1, payerId);
            transactionStmt.setInt(2, receiverId);
            transactionStmt.setDouble(3, amount);
            transactionStmt.setString(4, currency);
            transactionStmt.setString(5, notes);
            transactionStmt.executeUpdate();

            // Update expense participants to mark as settled (if applicable)
            String updateExpensesSql = "UPDATE expenses e " +
                    "SET e.is_settled = TRUE " +
                    "WHERE e.payer_id = ? " +
                    "AND NOT EXISTS ( " +
                    "    SELECT 1 FROM expense_participants ep " +
                    "    WHERE ep.expense_id = e.id " +
                    "    AND ep.user_id = ? " +
                    "    AND ep.amount_owed > ? " +
                    ")";

            PreparedStatement updateStmt = connection.prepareStatement(updateExpensesSql);
            updateStmt.setInt(1, receiverId);
            updateStmt.setInt(2, payerId);
            updateStmt.setDouble(3, amount);
            updateStmt.executeUpdate();

            connection.commit();
            return true;

        } catch (SQLException e) {
            try {
                connection.rollback();
            } catch (SQLException ex) {
                System.err.println("Error rolling back transaction: " + ex.getMessage());
            }
            System.err.println("Error settling balance: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                System.err.println("Error resetting auto-commit: " + e.getMessage());
            }
        }
    }

    /**
     * Settle all balances for user
     */
    public boolean settleAllBalances(int userId) {
        List<Balance> balances = getUserBalances(userId);
        boolean allSettled = true;

        for (Balance balance : balances) {
            if (balance.isOwedByCurrentUser()) {
                boolean settled = settleBalance(
                        userId,
                        balance.getUserId(),
                        balance.getAmount(),
                        balance.getCurrency(),
                        "Settled all balances");
                if (!settled) {
                    allSettled = false;
                }
            }
        }

        return allSettled;
    }
}
