package com.expensetracker.dao.impl;

import com.expensetracker.dao.BudgetDAO;
import com.expensetracker.model.Budget;
import com.expensetracker.model.Category;
import com.expensetracker.model.User;
import com.expensetracker.utils.DatabaseManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of BudgetDAO.
 */
public class BudgetDAOImpl implements BudgetDAO {

    private static final Logger logger = LoggerFactory.getLogger(BudgetDAOImpl.class);

    private final Connection connection;
    private final String dbType;

    public BudgetDAOImpl(Connection connection) {
        this.connection = connection;
        this.dbType = DatabaseManager.getInstance().getDbType();
    }

    @Override
    public Budget save(Budget budget) throws Exception {
        String sql = "INSERT INTO budgets (name, amount, category_id, start_date, end_date, user_id, period, active) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, budget.getName());
            stmt.setBigDecimal(2, budget.getAmount());
            if (budget.getCategory() != null) {
                stmt.setLong(3, budget.getCategory().getId());
            } else {
                stmt.setNull(3, Types.BIGINT);
            }
            stmt.setDate(4, budget.getStartDate() != null ? Date.valueOf(budget.getStartDate()) : null);
            stmt.setDate(5, budget.getEndDate() != null ? Date.valueOf(budget.getEndDate()) : null);
            stmt.setLong(6, budget.getUser().getId());
            stmt.setString(7, budget.getPeriod());
            stmt.setBoolean(8, budget.isActive());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating budget failed, no rows affected.");
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    budget.setId(generatedKeys.getLong(1));
                } else {
                    throw new SQLException("Creating budget failed, no ID obtained.");
                }
            }
        } catch (SQLException e) {
            logger.error("Error saving budget", e);
            throw new Exception("Failed to save budget", e);
        }
        return budget;
    }

    @Override
    public Budget findById(Long id) throws Exception {
        String sql = "SELECT b.*, c.name as category_name FROM budgets b LEFT JOIN categories c ON b.category_id = c.id WHERE b.id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToBudget(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding budget by ID", e);
            throw new Exception("Failed to find budget", e);
        }
        return null;
    }

    @Override
    public List<Budget> findAllByUser(User user) throws Exception {
        String sql = "SELECT b.*, c.name as category_name FROM budgets b LEFT JOIN categories c ON b.category_id = c.id WHERE b.user_id = ? ORDER BY b.start_date DESC";
        List<Budget> budgets = new ArrayList<>();
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, user.getId());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    budgets.add(mapResultSetToBudget(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding all budgets by user", e);
            throw new Exception("Failed to find budgets", e);
        }
        return budgets;
    }

    @Override
    public List<Budget> findActiveByUser(User user) throws Exception {
        String sql = "SELECT b.*, c.name as category_name FROM budgets b LEFT JOIN categories c ON b.category_id = c.id WHERE b.user_id = ? AND b.active = true ORDER BY b.start_date DESC";
        List<Budget> budgets = new ArrayList<>();
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, user.getId());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    budgets.add(mapResultSetToBudget(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding active budgets by user", e);
            throw new Exception("Failed to find active budgets", e);
        }
        return budgets;
    }

    @Override
    public List<Budget> findByUserAndDateRange(User user, LocalDate startDate, LocalDate endDate) throws Exception {
        String sql = "SELECT b.*, c.name as category_name FROM budgets b LEFT JOIN categories c ON b.category_id = c.id WHERE b.user_id = ? AND ((b.start_date <= ? AND b.end_date >= ?) OR (b.start_date IS NULL AND b.end_date IS NULL)) ORDER BY b.start_date DESC";
        List<Budget> budgets = new ArrayList<>();
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, user.getId());
            stmt.setDate(2, Date.valueOf(endDate));
            stmt.setDate(3, Date.valueOf(startDate));
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    budgets.add(mapResultSetToBudget(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding budgets by date range", e);
            throw new Exception("Failed to find budgets by date range", e);
        }
        return budgets;
    }

    @Override
    public List<Budget> findByUserAndCategory(User user, Long categoryId) throws Exception {
        String sql = "SELECT b.*, c.name as category_name FROM budgets b LEFT JOIN categories c ON b.category_id = c.id WHERE b.user_id = ? AND b.category_id = ? ORDER BY b.start_date DESC";
        List<Budget> budgets = new ArrayList<>();
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, user.getId());
            stmt.setLong(2, categoryId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    budgets.add(mapResultSetToBudget(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding budgets by category", e);
            throw new Exception("Failed to find budgets by category", e);
        }
        return budgets;
    }

    @Override
    public Budget update(Budget budget) throws Exception {
        String sql = "UPDATE budgets SET name = ?, amount = ?, category_id = ?, start_date = ?, end_date = ?, period = ?, active = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, budget.getName());
            stmt.setBigDecimal(2, budget.getAmount());
            if (budget.getCategory() != null) {
                stmt.setLong(3, budget.getCategory().getId());
            } else {
                stmt.setNull(3, Types.BIGINT);
            }
            stmt.setDate(4, budget.getStartDate() != null ? Date.valueOf(budget.getStartDate()) : null);
            stmt.setDate(5, budget.getEndDate() != null ? Date.valueOf(budget.getEndDate()) : null);
            stmt.setString(6, budget.getPeriod());
            stmt.setBoolean(7, budget.isActive());
            stmt.setLong(8, budget.getId());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Updating budget failed, no rows affected.");
            }
        } catch (SQLException e) {
            logger.error("Error updating budget", e);
            throw new Exception("Failed to update budget", e);
        }
        return budget;
    }

    @Override
    public void deleteById(Long id) throws Exception {
        String sql = "DELETE FROM budgets WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, id);
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Deleting budget failed, no rows affected.");
            }
        } catch (SQLException e) {
            logger.error("Error deleting budget", e);
            throw new Exception("Failed to delete budget", e);
        }
    }

    @Override
    public double getTotalBudgetAmount(User user, LocalDate startDate, LocalDate endDate) throws Exception {
        String sql = "SELECT SUM(amount) as total FROM budgets WHERE user_id = ? AND active = true AND ((start_date <= ? AND end_date >= ?) OR (start_date IS NULL AND end_date IS NULL))";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, user.getId());
            stmt.setDate(2, Date.valueOf(endDate));
            stmt.setDate(3, Date.valueOf(startDate));
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total");
                }
            }
        } catch (SQLException e) {
            logger.error("Error getting total budget amount", e);
            throw new Exception("Failed to get total budget amount", e);
        }
        return 0.0;
    }

    @Override
    public double getBudgetUtilization(Budget budget, LocalDate startDate, LocalDate endDate) throws Exception {
        // Get actual spending for the budget's category during the period
        String sql = "SELECT SUM(e.amount) as spent FROM expenses e WHERE e.user_id = ? AND e.category_id = ? AND e.date BETWEEN ? AND ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, budget.getUser().getId());
            stmt.setLong(2, budget.getCategory().getId());
            stmt.setDate(3, Date.valueOf(startDate));
            stmt.setDate(4, Date.valueOf(endDate));
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    double spent = rs.getDouble("spent");
                    double budgeted = budget.getAmount().doubleValue();
                    return budgeted > 0 ? (spent / budgeted) * 100 : 0;
                }
            }
        } catch (SQLException e) {
            logger.error("Error getting budget utilization", e);
            throw new Exception("Failed to get budget utilization", e);
        }
        return 0.0;
    }

    @Override
    public boolean isBudgetExceeded(User user, Category category, LocalDate startDate, LocalDate endDate) throws Exception {
        List<Budget> budgets = findByUserAndCategory(user, category.getId());
        for (Budget budget : budgets) {
            if (budget.isActive() && isDateInBudgetRange(startDate, endDate, budget)) {
                double utilization = getBudgetUtilization(budget, startDate, endDate);
                if (utilization >= 100) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean isDateInBudgetRange(LocalDate startDate, LocalDate endDate, Budget budget) {
        if (budget.getStartDate() == null || budget.getEndDate() == null) {
            return true; // No date restrictions
        }
        return !(budget.getEndDate().isBefore(startDate) || budget.getStartDate().isAfter(endDate));
    }

    private Budget mapResultSetToBudget(ResultSet rs) throws SQLException {
        Budget budget = new Budget();
        budget.setId(rs.getLong("id"));
        budget.setName(rs.getString("name"));
        budget.setAmount(rs.getBigDecimal("amount"));
        budget.setPeriod(rs.getString("period"));
        budget.setActive(rs.getBoolean("active"));

        // Handle dates
        Date startDate = rs.getDate("start_date");
        if (startDate != null) {
            budget.setStartDate(startDate.toLocalDate());
        }
        Date endDate = rs.getDate("end_date");
        if (endDate != null) {
            budget.setEndDate(endDate.toLocalDate());
        }

        // Set category if present
        String categoryName = rs.getString("category_name");
        if (categoryName != null) {
            Category category = new Category();
            category.setId(rs.getLong("category_id"));
            category.setName(categoryName);
            budget.setCategory(category);
        }

        return budget;
    }
}