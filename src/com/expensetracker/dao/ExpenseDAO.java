package com.expensetracker.dao;

import com.expensetracker.model.Expense;
import com.expensetracker.util.DBConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Data Access Object for Expense operations.
 * Handles full CRUD plus filtering, searching, and dashboard aggregations.
 */
public class ExpenseDAO {

    // ========================
    //  CRUD OPERATIONS
    // ========================

    /**
     * Adds a new expense for a user.
     */
    public boolean addExpense(Expense expense) {
        String sql = "INSERT INTO expenses (user_id, title, amount, category, expense_date, notes) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, expense.getUserId());
            ps.setString(2, expense.getTitle());
            ps.setBigDecimal(3, expense.getAmount());
            ps.setString(4, expense.getCategory());
            ps.setDate(5, expense.getExpenseDate());
            ps.setString(6, expense.getNotes());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Updates an existing expense (only if it belongs to the given user).
     */
    public boolean updateExpense(Expense expense) {
        String sql = "UPDATE expenses SET title=?, amount=?, category=?, expense_date=?, notes=? WHERE id=? AND user_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, expense.getTitle());
            ps.setBigDecimal(2, expense.getAmount());
            ps.setString(3, expense.getCategory());
            ps.setDate(4, expense.getExpenseDate());
            ps.setString(5, expense.getNotes());
            ps.setInt(6, expense.getId());
            ps.setInt(7, expense.getUserId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Deletes an expense by ID (only if it belongs to the given user).
     */
    public boolean deleteExpense(int expenseId, int userId) {
        String sql = "DELETE FROM expenses WHERE id=? AND user_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, expenseId);
            ps.setInt(2, userId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Retrieves a single expense by ID for the given user.
     */
    public Expense getExpenseById(int expenseId, int userId) {
        String sql = "SELECT * FROM expenses WHERE id=? AND user_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, expenseId);
            ps.setInt(2, userId);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapExpense(rs);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // ========================
    //  LIST & FILTER
    // ========================

    /**
     * Gets all expenses for a user, sorted by date (newest first).
     */
    public List<Expense> getAllExpenses(int userId) {
        String sql = "SELECT * FROM expenses WHERE user_id=? ORDER BY expense_date DESC, created_at DESC";
        return executeQuery(sql, userId);
    }

    /**
     * Gets the most recent N expenses for a user.
     */
    public List<Expense> getRecentExpenses(int userId, int limit) {
        String sql = "SELECT * FROM expenses WHERE user_id=? ORDER BY expense_date DESC, created_at DESC LIMIT ?";
        List<Expense> expenses = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, limit);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                expenses.add(mapExpense(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return expenses;
    }

    /**
     * Filters expenses by date range.
     */
    public List<Expense> getExpensesByDateRange(int userId, Date startDate, Date endDate) {
        String sql = "SELECT * FROM expenses WHERE user_id=? AND expense_date BETWEEN ? AND ? ORDER BY expense_date DESC";
        List<Expense> expenses = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setDate(2, startDate);
            ps.setDate(3, endDate);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                expenses.add(mapExpense(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return expenses;
    }

    /**
     * Filters expenses by category.
     */
    public List<Expense> getExpensesByCategory(int userId, String category) {
        String sql = "SELECT * FROM expenses WHERE user_id=? AND category=? ORDER BY expense_date DESC";
        List<Expense> expenses = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, category);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                expenses.add(mapExpense(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return expenses;
    }

    /**
     * Searches expenses by title keyword.
     */
    public List<Expense> searchExpenses(int userId, String keyword) {
        String sql = "SELECT * FROM expenses WHERE user_id=? AND title LIKE ? ORDER BY expense_date DESC";
        List<Expense> expenses = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, "%" + keyword + "%");

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                expenses.add(mapExpense(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return expenses;
    }

    /**
     * Combined filter: supports date range, category, and keyword search together.
     */
    public List<Expense> filterExpenses(int userId, Date startDate, Date endDate, String category, String keyword) {
        StringBuilder sql = new StringBuilder("SELECT * FROM expenses WHERE user_id=?");
        List<Object> params = new ArrayList<>();
        params.add(userId);

        if (startDate != null && endDate != null) {
            sql.append(" AND expense_date BETWEEN ? AND ?");
            params.add(startDate);
            params.add(endDate);
        }
        if (category != null && !category.isEmpty()) {
            sql.append(" AND category=?");
            params.add(category);
        }
        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND title LIKE ?");
            params.add("%" + keyword + "%");
        }

        sql.append(" ORDER BY expense_date DESC");

        List<Expense> expenses = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                Object param = params.get(i);
                if (param instanceof Integer) {
                    ps.setInt(i + 1, (Integer) param);
                } else if (param instanceof Date) {
                    ps.setDate(i + 1, (Date) param);
                } else if (param instanceof String) {
                    ps.setString(i + 1, (String) param);
                }
            }

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                expenses.add(mapExpense(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return expenses;
    }

    // ========================
    //  DASHBOARD AGGREGATIONS
    // ========================

    /**
     * Gets the total expenses for today.
     */
    public BigDecimal getTodayTotal(int userId) {
        String sql = "SELECT COALESCE(SUM(amount), 0) AS total FROM expenses WHERE user_id=? AND expense_date = CURDATE()";
        return getTotal(sql, userId);
    }

    /**
     * Gets the total expenses for the current month.
     */
    public BigDecimal getMonthTotal(int userId) {
        String sql = "SELECT COALESCE(SUM(amount), 0) AS total FROM expenses WHERE user_id=? AND MONTH(expense_date) = MONTH(CURDATE()) AND YEAR(expense_date) = YEAR(CURDATE())";
        return getTotal(sql, userId);
    }

    /**
     * Gets the category-wise breakdown for the current month.
     * @return Map of category name to total amount.
     */
    public Map<String, BigDecimal> getCategoryBreakdown(int userId) {
        String sql = "SELECT category, SUM(amount) AS total FROM expenses WHERE user_id=? AND MONTH(expense_date) = MONTH(CURDATE()) AND YEAR(expense_date) = YEAR(CURDATE()) GROUP BY category ORDER BY total DESC";
        Map<String, BigDecimal> breakdown = new LinkedHashMap<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                breakdown.put(rs.getString("category"), rs.getBigDecimal("total"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return breakdown;
    }

    // ========================
    //  HELPERS
    // ========================

    private BigDecimal getTotal(String sql, int userId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getBigDecimal("total");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return BigDecimal.ZERO;
    }

    private List<Expense> executeQuery(String sql, int userId) {
        List<Expense> expenses = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                expenses.add(mapExpense(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return expenses;
    }

    private Expense mapExpense(ResultSet rs) throws SQLException {
        return new Expense(
            rs.getInt("id"),
            rs.getInt("user_id"),
            rs.getString("title"),
            rs.getBigDecimal("amount"),
            rs.getString("category"),
            rs.getDate("expense_date"),
            rs.getString("notes"),
            rs.getTimestamp("created_at")
        );
    }
}
