package com.expensetracker.dao.impl;

import com.expensetracker.dao.CategoryDAO;
import com.expensetracker.model.Category;
import com.expensetracker.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of CategoryDAO.
 */
public class CategoryDAOImpl implements CategoryDAO {

    private static final Logger logger = LoggerFactory.getLogger(CategoryDAOImpl.class);

    private final Connection connection;

    public CategoryDAOImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public Category save(Category category) throws Exception {
        String sql = "INSERT INTO categories (name, user_id) VALUES (?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, category.getName());
            if (category.getUser() != null) {
                stmt.setLong(2, category.getUser().getId());
            } else {
                stmt.setNull(2, Types.BIGINT);
            }

            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating category failed, no rows affected.");
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    category.setId(generatedKeys.getLong(1));
                } else {
                    throw new SQLException("Creating category failed, no ID obtained.");
                }
            }
        } catch (SQLException e) {
            logger.error("Error saving category", e);
            throw new Exception("Failed to save category", e);
        }
        return category;
    }

    @Override
    public Category findById(Long id) throws Exception {
        String sql = "SELECT * FROM categories WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToCategory(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding category by ID", e);
            throw new Exception("Failed to find category", e);
        }
        return null;
    }

    @Override
    public List<Category> findByUser(User user) throws Exception {
        String sql;
        PreparedStatement stmt;

        if (user == null) {
            sql = "SELECT * FROM categories WHERE user_id IS NULL ORDER BY name";
            stmt = connection.prepareStatement(sql);
        } else {
            sql = "SELECT * FROM categories WHERE user_id = ? OR user_id IS NULL ORDER BY name";
            stmt = connection.prepareStatement(sql);
            stmt.setLong(1, user.getId());
        }

        List<Category> categories = new ArrayList<>();
        try (PreparedStatement preparedStmt = stmt) {
            try (ResultSet rs = preparedStmt.executeQuery()) {
                while (rs.next()) {
                    categories.add(mapResultSetToCategory(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding categories by user", e);
            throw new Exception("Failed to find categories", e);
        }
        return categories;
    }

    @Override
    public List<Category> findDefaultCategories() throws Exception {
        return findByUser(null);
    }

    @Override
    public Category update(Category category) throws Exception {
        String sql = "UPDATE categories SET name = ?, user_id = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, category.getName());
            if (category.getUser() != null) {
                stmt.setLong(2, category.getUser().getId());
            } else {
                stmt.setNull(2, Types.BIGINT);
            }
            stmt.setLong(3, category.getId());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Updating category failed, no rows affected.");
            }
        } catch (SQLException e) {
            logger.error("Error updating category", e);
            throw new Exception("Failed to update category", e);
        }
        return category;
    }

    @Override
    public void deleteById(Long id) throws Exception {
        String sql = "DELETE FROM categories WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, id);
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Deleting category failed, no rows affected.");
            }
        } catch (SQLException e) {
            logger.error("Error deleting category", e);
            throw new Exception("Failed to delete category", e);
        }
    }

    @Override
    public Category findByNameAndUser(String name, User user) throws Exception {
        String sql;
        PreparedStatement stmt;

        if (user == null) {
            sql = "SELECT * FROM categories WHERE name = ? AND user_id IS NULL";
            stmt = connection.prepareStatement(sql);
            stmt.setString(1, name);
        } else {
            sql = "SELECT * FROM categories WHERE name = ? AND user_id = ?";
            stmt = connection.prepareStatement(sql);
            stmt.setString(1, name);
            stmt.setLong(2, user.getId());
        }

        try (PreparedStatement preparedStmt = stmt) {
            try (ResultSet rs = preparedStmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToCategory(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding category by name and user", e);
            throw new Exception("Failed to find category", e);
        }
        return null;
    }

    private Category mapResultSetToCategory(ResultSet rs) throws SQLException {
        Category category = new Category();
        category.setId(rs.getLong("id"));
        category.setName(rs.getString("name"));

        // User will be set by the calling service if needed
        return category;
    }
}