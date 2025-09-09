package com.expensetracker.dao.impl;

import com.expensetracker.dao.ExpenseDAO;
import com.expensetracker.model.Expense;
import com.expensetracker.model.User;
import com.expensetracker.model.Category;
import com.expensetracker.utils.DatabaseManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * JDBC implementation of ExpenseDAO.
 */
public class ExpenseDAOImpl implements ExpenseDAO {

    private static final Logger logger = LoggerFactory.getLogger(ExpenseDAOImpl.class);

    private final Connection connection;
    private final String dbType;

    public ExpenseDAOImpl(Connection connection) {
        this.connection = connection;
        this.dbType = DatabaseManager.getInstance().getDbType();
    }

    @Override
    public Expense save(Expense expense) throws Exception {
        String sql = "INSERT INTO expenses (title, amount, date, category_id, description, location, paid, user_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, expense.getTitle());
            stmt.setBigDecimal(2, expense.getAmount());
            stmt.setDate(3, Date.valueOf(expense.getDate()));
            if (expense.getCategory() != null) {
                stmt.setLong(4, expense.getCategory().getId());
            } else {
                stmt.setNull(4, Types.BIGINT);
            }
            stmt.setString(5, expense.getDescription());
            stmt.setString(6, expense.getLocation());
            stmt.setBoolean(7, expense.isPaid());
            stmt.setLong(8, expense.getUser().getId());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating expense failed, no rows affected.");
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    expense.setId(generatedKeys.getLong(1));
                } else {
                    throw new SQLException("Creating expense failed, no ID obtained.");
                }
            }
        } catch (SQLException e) {
            logger.error("Error saving expense", e);
            throw new Exception("Failed to save expense", e);
        }
        return expense;
    }

    @Override
    public Expense findById(Long id) throws Exception {
        String sql = "SELECT e.*, c.name as category_name FROM expenses e LEFT JOIN categories c ON e.category_id = c.id WHERE e.id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToExpense(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding expense by ID", e);
            throw new Exception("Failed to find expense", e);
        }
        return null;
    }

    @Override
    public List<Expense> findAllByUser(User user) throws Exception {
        String sql = "SELECT e.*, c.name as category_name FROM expenses e LEFT JOIN categories c ON e.category_id = c.id WHERE e.user_id = ? ORDER BY e.date DESC";
        List<Expense> expenses = new ArrayList<>();
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, user.getId());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    expenses.add(mapResultSetToExpense(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding all expenses by user", e);
            throw new Exception("Failed to find expenses", e);
        }
        return expenses;
    }

    @Override
    public List<Expense> findByUserAndDateRange(User user, LocalDate startDate, LocalDate endDate) throws Exception {
        String sql = "SELECT e.*, c.name as category_name FROM expenses e LEFT JOIN categories c ON e.category_id = c.id WHERE e.user_id = ? AND e.date BETWEEN ? AND ? ORDER BY e.date DESC";
        List<Expense> expenses = new ArrayList<>();
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, user.getId());
            stmt.setDate(2, Date.valueOf(startDate));
            stmt.setDate(3, Date.valueOf(endDate));
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    expenses.add(mapResultSetToExpense(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding expenses by date range", e);
            throw new Exception("Failed to find expenses", e);
        }
        return expenses;
    }

    @Override
    public List<Expense> findByUserAndCategory(User user, Long categoryId) throws Exception {
        String sql = "SELECT e.*, c.name as category_name FROM expenses e LEFT JOIN categories c ON e.category_id = c.id WHERE e.user_id = ? AND e.category_id = ? ORDER BY e.date DESC";
        List<Expense> expenses = new ArrayList<>();
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, user.getId());
            stmt.setLong(2, categoryId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    expenses.add(mapResultSetToExpense(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding expenses by category", e);
            throw new Exception("Failed to find expenses", e);
        }
        return expenses;
    }

    @Override
    public Expense update(Expense expense) throws Exception {
        String sql = "UPDATE expenses SET title = ?, amount = ?, date = ?, category_id = ?, description = ?, location = ?, paid = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, expense.getTitle());
            stmt.setBigDecimal(2, expense.getAmount());
            stmt.setDate(3, Date.valueOf(expense.getDate()));
            if (expense.getCategory() != null) {
                stmt.setLong(4, expense.getCategory().getId());
            } else {
                stmt.setNull(4, Types.BIGINT);
            }
            stmt.setString(5, expense.getDescription());
            stmt.setString(6, expense.getLocation());
            stmt.setBoolean(7, expense.isPaid());
            stmt.setLong(8, expense.getId());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Updating expense failed, no rows affected.");
            }
        } catch (SQLException e) {
            logger.error("Error updating expense", e);
            throw new Exception("Failed to update expense", e);
        }
        return expense;
    }

    @Override
    public void deleteById(Long id) throws Exception {
        String sql = "DELETE FROM expenses WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, id);
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Deleting expense failed, no rows affected.");
            }
        } catch (SQLException e) {
            logger.error("Error deleting expense", e);
            throw new Exception("Failed to delete expense", e);
        }
    }

    @Override
    public List<Expense> search(User user, String query) throws Exception {
        String sql = "SELECT e.*, c.name as category_name FROM expenses e LEFT JOIN categories c ON e.category_id = c.id WHERE e.user_id = ? AND (e.title LIKE ? OR e.description LIKE ? OR e.location LIKE ?) ORDER BY e.date DESC";
        List<Expense> expenses = new ArrayList<>();
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            String searchPattern = "%" + query + "%";
            stmt.setLong(1, user.getId());
            stmt.setString(2, searchPattern);
            stmt.setString(3, searchPattern);
            stmt.setString(4, searchPattern);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    expenses.add(mapResultSetToExpense(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error searching expenses", e);
            throw new Exception("Failed to search expenses", e);
        }
        return expenses;
    }

    @Override
    public double getTotalAmount(User user, LocalDate startDate, LocalDate endDate) throws Exception {
        String sql = "SELECT SUM(amount) as total FROM expenses WHERE user_id = ? AND date BETWEEN ? AND ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, user.getId());
            stmt.setDate(2, Date.valueOf(startDate));
            stmt.setDate(3, Date.valueOf(endDate));
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total");
                }
            }
        } catch (SQLException e) {
            logger.error("Error getting total amount", e);
            throw new Exception("Failed to get total amount", e);
        }
        return 0.0;
    }

    @Override
    public Map<String, Double> getExpensesByCategory(User user, LocalDate startDate, LocalDate endDate) throws Exception {
        String sql = "SELECT c.name as category_name, SUM(e.amount) as total FROM expenses e " +
                     "LEFT JOIN categories c ON e.category_id = c.id " +
                     "WHERE e.user_id = ? AND e.date BETWEEN ? AND ? " +
                     "GROUP BY c.name ORDER BY total DESC";
        Map<String, Double> result = new HashMap<>();
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, user.getId());
            stmt.setDate(2, Date.valueOf(startDate));
            stmt.setDate(3, Date.valueOf(endDate));
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String categoryName = rs.getString("category_name");
                    if (categoryName == null) {
                        categoryName = "Uncategorized";
                    }
                    result.put(categoryName, rs.getDouble("total"));
                }
            }
        } catch (SQLException e) {
            logger.error("Error getting expenses by category", e);
            throw new Exception("Failed to get expenses by category", e);
        }
        return result;
    }

    @Override
    public Map<Integer, Double> getMonthlyTotals(User user, int year) throws Exception {
        String sql;
        if ("mysql".equalsIgnoreCase(dbType)) {
            sql = "SELECT MONTH(date) as month, SUM(amount) as total FROM expenses " +
                  "WHERE user_id = ? AND YEAR(date) = ? " +
                  "GROUP BY MONTH(date) ORDER BY month";
        } else {
            sql = "SELECT strftime('%m', date) as month, SUM(amount) as total FROM expenses " +
                  "WHERE user_id = ? AND strftime('%Y', date) = ? " +
                  "GROUP BY strftime('%m', date) ORDER BY month";
        }
        Map<Integer, Double> result = new HashMap<>();
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, user.getId());
            stmt.setInt(2, year);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    int month = rs.getInt("month");
                    result.put(month, rs.getDouble("total"));
                }
            }
        } catch (SQLException e) {
            logger.error("Error getting monthly totals", e);
            throw new Exception("Failed to get monthly totals", e);
        }
        return result;
    }

    @Override
    public Map<Integer, Double> getYearlyTotals(User user, int startYear, int endYear) throws Exception {
        String sql;
        if ("mysql".equalsIgnoreCase(dbType)) {
            sql = "SELECT YEAR(date) as year, SUM(amount) as total FROM expenses " +
                  "WHERE user_id = ? AND YEAR(date) BETWEEN ? AND ? " +
                  "GROUP BY YEAR(date) ORDER BY year";
        } else {
            sql = "SELECT strftime('%Y', date) as year, SUM(amount) as total FROM expenses " +
                  "WHERE user_id = ? AND strftime('%Y', date) BETWEEN ? AND ? " +
                  "GROUP BY strftime('%Y', date) ORDER BY year";
        }
        Map<Integer, Double> result = new HashMap<>();
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, user.getId());
            stmt.setInt(2, startYear);
            stmt.setInt(3, endYear);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    int year = rs.getInt("year");
                    result.put(year, rs.getDouble("total"));
                }
            }
        } catch (SQLException e) {
            logger.error("Error getting yearly totals", e);
            throw new Exception("Failed to get yearly totals", e);
        }
        return result;
    }

    private Expense mapResultSetToExpense(ResultSet rs) throws SQLException {
        Expense expense = new Expense();
        expense.setId(rs.getLong("id"));
        expense.setTitle(rs.getString("title"));
        expense.setAmount(rs.getBigDecimal("amount"));

        // Handle date parsing for both SQLite and MySQL
        try {
            if ("mysql".equalsIgnoreCase(dbType)) {
                expense.setDate(rs.getDate("date").toLocalDate());
            } else {
                // For SQLite, parse the date string manually with multiple format support
                String dateStr = rs.getString("date");
                expense.setDate(parseDateRobustly(dateStr));
            }
        } catch (Exception e) {
            logger.warn("Failed to parse date, using current date", e);
            expense.setDate(LocalDate.now());
        }

        expense.setDescription(rs.getString("description"));
        expense.setLocation(rs.getString("location"));
        expense.setPaid(rs.getBoolean("paid"));

        // Handle created_at date parsing
        try {
            if ("mysql".equalsIgnoreCase(dbType)) {
                expense.setCreatedAt(rs.getDate("created_at").toLocalDate());
            } else {
                // For SQLite, parse the date string manually with robust parsing
                String createdAtStr = rs.getString("created_at");
                if (createdAtStr != null) {
                    expense.setCreatedAt(parseDateRobustly(createdAtStr));
                } else {
                    expense.setCreatedAt(LocalDate.now());
                }
            }
        } catch (Exception e) {
            logger.warn("Failed to parse created_at date, using current date", e);
            expense.setCreatedAt(LocalDate.now());
        }

        // Set category if present
        String categoryName = rs.getString("category_name");
        if (categoryName != null) {
            Category category = new Category();
            category.setId(rs.getLong("category_id"));
            category.setName(categoryName);
            expense.setCategory(category);
        }

        // User is not set here as it's assumed to be known from context
        return expense;
    }

    /**
     * Robustly parse date strings in multiple formats
     */
    private LocalDate parseDateRobustly(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return LocalDate.now();
        }

        // Try different date formats
        try {
            // Format 1: ISO date (yyyy-MM-dd)
            if (dateStr.matches("\\d{4}-\\d{2}-\\d{2}")) {
                return LocalDate.parse(dateStr);
            }

            // Format 2: ISO datetime (yyyy-MM-dd HH:mm:ss) - extract date part
            if (dateStr.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}")) {
                return LocalDate.parse(dateStr.substring(0, 10));
            }

            // Format 3: Unix timestamp (long value)
            try {
                long timestamp = Long.parseLong(dateStr);
                return LocalDate.ofEpochDay(timestamp / (24 * 60 * 60 * 1000));
            } catch (NumberFormatException e) {
                // Not a timestamp, continue to next format
            }

            // Format 4: Try parsing as LocalDate directly (fallback)
            return LocalDate.parse(dateStr);

        } catch (Exception e) {
            logger.warn("Failed to parse date '{}', using current date", dateStr, e);
            return LocalDate.now();
        }
    }
}