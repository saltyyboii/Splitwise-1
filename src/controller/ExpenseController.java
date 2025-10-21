package controller;

import model.*;
import util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Controller for expense-related operations including balance calculations
 */
public class ExpenseController {
    private Connection connection;

    public ExpenseController() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    /**
     * Add a new expense with participants
     */
    public int addExpense(Expense expense, List<Integer> participantIds, Map<Integer, Double> customAmounts) {
        String expenseSql = "INSERT INTO expenses (group_id, payer_id, amount, category, description, date, currency, split_type, is_settled) "
                +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String participantSql = "INSERT INTO expense_participants (expense_id, user_id, amount_owed) VALUES (?, ?, ?)";

        try {
            connection.setAutoCommit(false);

            // Insert expense
            PreparedStatement expenseStmt = connection.prepareStatement(expenseSql, Statement.RETURN_GENERATED_KEYS);
            expenseStmt.setObject(1, expense.getGroupId());
            expenseStmt.setInt(2, expense.getPayerId());
            expenseStmt.setDouble(3, expense.getAmount());
            expenseStmt.setString(4, expense.getCategory());
            expenseStmt.setString(5, expense.getDescription());
            expenseStmt.setTimestamp(6, Timestamp.valueOf(expense.getDate()));
            expenseStmt.setString(7, expense.getCurrency());
            expenseStmt.setString(8, expense.getSplitType().name());
            expenseStmt.setBoolean(9, false);

            expenseStmt.executeUpdate();
            ResultSet rs = expenseStmt.getGeneratedKeys();
            int expenseId = 0;
            if (rs.next()) {
                expenseId = rs.getInt(1);
            }

            // Insert participants with their shares
            PreparedStatement participantStmt = connection.prepareStatement(participantSql);
            for (int userId : participantIds) {
                if (userId != expense.getPayerId()) { // Don't add payer as participant
                    double amountOwed = customAmounts.getOrDefault(userId,
                            expense.getAmount() / (participantIds.size() + 1)); // +1 for payer

                    participantStmt.setInt(1, expenseId);
                    participantStmt.setInt(2, userId);
                    participantStmt.setDouble(3, amountOwed);
                    participantStmt.addBatch();
                }
            }
            participantStmt.executeBatch();

            connection.commit();
            return expenseId;

        } catch (SQLException e) {
            try {
                connection.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.err.println("Error adding expense: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return -1;
    }

    /**
     * Get all expenses for a user
     */
    public List<Expense> getUserExpenses(int userId) {
        List<Expense> expenses = new ArrayList<>();
        String sql = "SELECT * FROM expenses WHERE payer_id = ? OR id IN " +
                "(SELECT expense_id FROM expense_participants WHERE user_id = ?) " +
                "ORDER BY date DESC";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, userId);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                expenses.add(extractExpenseFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting user expenses: " + e.getMessage());
        }
        return expenses;
    }

    /**
     * Calculate balances for a user
     */
    public List<Balance> getUserBalances(int userId) {
        List<Balance> balances = new ArrayList<>();
        Map<Integer, Double> netBalances = new HashMap<>();

        // Get all expenses where user is payer
        String paidSql = "SELECT ep.user_id, SUM(ep.amount_owed) as total " +
                "FROM expense_participants ep " +
                "INNER JOIN expenses e ON ep.expense_id = e.id " +
                "WHERE e.payer_id = ? AND e.currency = ? " +
                "GROUP BY ep.user_id";

        // Get all expenses where user owes money
        String owedSql = "SELECT e.payer_id, SUM(ep.amount_owed) as total " +
                "FROM expense_participants ep " +
                "INNER JOIN expenses e ON ep.expense_id = e.id " +
                "WHERE ep.user_id = ? AND e.currency = ? " +
                "GROUP BY e.payer_id";

        // Get all settlements
        String settlementSql = "SELECT from_user_id, to_user_id, amount " +
                "FROM settlements " +
                "WHERE (from_user_id = ? OR to_user_id = ?) AND currency = ? AND status = 'COMPLETED'";

        try {
            // Get user's currency preference
            String currencySql = "SELECT currency_preference FROM users WHERE id = ?";
            PreparedStatement currencyStmt = connection.prepareStatement(currencySql);
            currencyStmt.setInt(1, userId);
            ResultSet currencyRs = currencyStmt.executeQuery();
            String currency = "INR";
            if (currencyRs.next()) {
                currency = currencyRs.getString("currency_preference");
            }

            // Calculate money owed to user
            PreparedStatement paidStmt = connection.prepareStatement(paidSql);
            paidStmt.setInt(1, userId);
            paidStmt.setString(2, currency);
            ResultSet paidRs = paidStmt.executeQuery();

            while (paidRs.next()) {
                int otherUserId = paidRs.getInt("user_id");
                double amount = paidRs.getDouble("total");
                netBalances.put(otherUserId, netBalances.getOrDefault(otherUserId, 0.0) + amount);
            }

            // Calculate money user owes
            PreparedStatement owedStmt = connection.prepareStatement(owedSql);
            owedStmt.setInt(1, userId);
            owedStmt.setString(2, currency);
            ResultSet owedRs = owedStmt.executeQuery();

            while (owedRs.next()) {
                int otherUserId = owedRs.getInt("payer_id");
                double amount = owedRs.getDouble("total");
                netBalances.put(otherUserId, netBalances.getOrDefault(otherUserId, 0.0) - amount);
            }

            // Apply settlements
            PreparedStatement settlementStmt = connection.prepareStatement(settlementSql);
            settlementStmt.setInt(1, userId);
            settlementStmt.setInt(2, userId);
            settlementStmt.setString(3, currency);
            ResultSet settlementRs = settlementStmt.executeQuery();

            while (settlementRs.next()) {
                int fromUser = settlementRs.getInt("from_user_id");
                int toUser = settlementRs.getInt("to_user_id");
                double amount = settlementRs.getDouble("amount");

                if (fromUser == userId) {
                    netBalances.put(toUser, netBalances.getOrDefault(toUser, 0.0) + amount);
                } else {
                    netBalances.put(fromUser, netBalances.getOrDefault(fromUser, 0.0) - amount);
                }
            }

            // Convert to Balance objects
            for (Map.Entry<Integer, Double> entry : netBalances.entrySet()) {
                if (Math.abs(entry.getValue()) > 0.01) { // Ignore very small amounts
                    Balance balance = new Balance(userId, entry.getKey(), entry.getValue(), currency);

                    // Get user names
                    String nameSql = "SELECT name FROM users WHERE id = ?";
                    PreparedStatement nameStmt = connection.prepareStatement(nameSql);
                    nameStmt.setInt(1, entry.getKey());
                    ResultSet nameRs = nameStmt.executeQuery();
                    if (nameRs.next()) {
                        balance.setUserName2(nameRs.getString("name"));
                    }

                    balances.add(balance);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error calculating balances: " + e.getMessage());
            e.printStackTrace();
        }

        return balances;
    }

    /**
     * Record a settlement between users
     */
    public boolean recordSettlement(Settlement settlement) {
        String sql = "INSERT INTO settlements (from_user_id, to_user_id, amount, date, status, group_id, currency, description) "
                +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, settlement.getFromUserId());
            stmt.setInt(2, settlement.getToUserId());
            stmt.setDouble(3, settlement.getAmount());
            stmt.setTimestamp(4, Timestamp.valueOf(settlement.getDate()));
            stmt.setString(5, settlement.getStatus());
            stmt.setObject(6, settlement.getGroupId());
            stmt.setString(7, settlement.getCurrency());
            stmt.setString(8, settlement.getDescription());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error recording settlement: " + e.getMessage());
        }
        return false;
    }

    /**
     * Get expense by ID
     */
    public Expense getExpenseById(int expenseId) {
        String sql = "SELECT * FROM expenses WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, expenseId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return extractExpenseFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error getting expense: " + e.getMessage());
        }
        return null;
    }

    /**
     * Get participants for an expense
     */
    public Map<Integer, Double> getExpenseParticipants(int expenseId) {
        Map<Integer, Double> participants = new HashMap<>();
        String sql = "SELECT user_id, amount_owed FROM expense_participants WHERE expense_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, expenseId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                participants.put(rs.getInt("user_id"), rs.getDouble("amount_owed"));
            }
        } catch (SQLException e) {
            System.err.println("Error getting participants: " + e.getMessage());
        }
        return participants;
    }

    /**
     * Get expense statistics for analytics
     */
    public Map<String, Double> getExpensesByCategory(int userId) {
        Map<String, Double> categoryExpenses = new HashMap<>();
        String sql = "SELECT category, SUM(amount) as total FROM expenses " +
                "WHERE payer_id = ? GROUP BY category";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                categoryExpenses.put(rs.getString("category"), rs.getDouble("total"));
            }
        } catch (SQLException e) {
            System.err.println("Error getting category expenses: " + e.getMessage());
        }
        return categoryExpenses;
    }

    /**
     * Extract Expense from ResultSet
     */
    private Expense extractExpenseFromResultSet(ResultSet rs) throws SQLException {
        Expense expense = new Expense();
        expense.setId(rs.getInt("id"));
        expense.setGroupId((Integer) rs.getObject("group_id"));
        expense.setPayerId(rs.getInt("payer_id"));
        expense.setAmount(rs.getDouble("amount"));
        expense.setCategory(rs.getString("category"));
        expense.setDescription(rs.getString("description"));
        expense.setCurrency(rs.getString("currency"));
        expense.setSplitType(Expense.SplitType.valueOf(rs.getString("split_type")));
        expense.setSettled(rs.getBoolean("is_settled"));

        Timestamp date = rs.getTimestamp("date");
        if (date != null) {
            expense.setDate(date.toLocalDateTime());
        }

        return expense;
    }

    /**
     * Get total expenses for user in current month
     */
    public double getMonthlyTotal(int userId) {
        String sql = "SELECT COALESCE(SUM(ep.amount_owed), 0) + " +
                "COALESCE((SELECT SUM(e2.amount) FROM expenses e2 " +
                "WHERE e2.payer_id = ? AND MONTH(e2.date) = MONTH(CURRENT_DATE()) " +
                "AND YEAR(e2.date) = YEAR(CURRENT_DATE())), 0) AS total " +
                "FROM expense_participants ep " +
                "JOIN expenses e ON ep.expense_id = e.id " +
                "WHERE ep.user_id = ? " +
                "AND MONTH(e.date) = MONTH(CURRENT_DATE()) " +
                "AND YEAR(e.date) = YEAR(CURRENT_DATE())";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getDouble("total");
            }
        } catch (SQLException e) {
            System.err.println("Error calculating monthly total: " + e.getMessage());
        }
        return 0.0;
    }

    /**
     * Get expense history with filters
     */
    public List<Expense> getFilteredExpenses(int userId, String period, String category) {
        List<Expense> expenses = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT DISTINCT e.* FROM expenses e " +
                        "LEFT JOIN expense_participants ep ON e.id = ep.expense_id " +
                        "WHERE (e.payer_id = ? OR ep.user_id = ?) ");

        // Add period filter
        if ("THIS_MONTH".equals(period)) {
            sql.append("AND MONTH(e.date) = MONTH(CURRENT_DATE()) AND YEAR(e.date) = YEAR(CURRENT_DATE()) ");
        } else if ("LAST_MONTH".equals(period)) {
            sql.append("AND MONTH(e.date) = MONTH(DATE_SUB(CURRENT_DATE(), INTERVAL 1 MONTH)) " +
                    "AND YEAR(e.date) = YEAR(DATE_SUB(CURRENT_DATE(), INTERVAL 1 MONTH)) ");
        } else if ("THIS_YEAR".equals(period)) {
            sql.append("AND YEAR(e.date) = YEAR(CURRENT_DATE()) ");
        }

        // Add category filter
        if (category != null && !category.isEmpty() && !"All Categories".equals(category)) {
            sql.append("AND e.category = ? ");
        }

        sql.append("ORDER BY e.date DESC");

        try (PreparedStatement stmt = connection.prepareStatement(sql.toString())) {
            stmt.setInt(1, userId);
            stmt.setInt(2, userId);

            if (category != null && !category.isEmpty() && !"All Categories".equals(category)) {
                stmt.setString(3, category);
            }

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                expenses.add(extractExpenseFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting filtered expenses: " + e.getMessage());
            e.printStackTrace();
        }

        return expenses;
    }

    /**
     * Get expense count and total for period
     */
    public Map<String, Object> getExpenseStats(int userId, String period) {
        Map<String, Object> stats = new HashMap<>();

        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(DISTINCT e.id) as count, COALESCE(SUM(e.amount), 0) as total " +
                        "FROM expenses e " +
                        "LEFT JOIN expense_participants ep ON e.id = ep.expense_id " +
                        "WHERE (e.payer_id = ? OR ep.user_id = ?) ");

        if ("THIS_MONTH".equals(period)) {
            sql.append("AND MONTH(e.date) = MONTH(CURRENT_DATE()) AND YEAR(e.date) = YEAR(CURRENT_DATE())");
        }

        try (PreparedStatement stmt = connection.prepareStatement(sql.toString())) {
            stmt.setInt(1, userId);
            stmt.setInt(2, userId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                stats.put("count", rs.getInt("count"));
                stats.put("total", rs.getDouble("total"));
            }
        } catch (SQLException e) {
            System.err.println("Error getting expense stats: " + e.getMessage());
        }

        return stats;
    }

    /**
     * Delete an expense
     */
    public boolean deleteExpense(int expenseId) {
        String sql = "DELETE FROM expenses WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, expenseId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting expense: " + e.getMessage());
            return false;
        }
    }

    /**
     * Get all unique categories
     */
    public List<String> getAllCategories() {
        List<String> categories = new ArrayList<>();
        String sql = "SELECT DISTINCT category FROM expenses ORDER BY category";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                categories.add(rs.getString("category"));
            }
        } catch (SQLException e) {
            System.err.println("Error getting categories: " + e.getMessage());
        }

        return categories;
    }
}
