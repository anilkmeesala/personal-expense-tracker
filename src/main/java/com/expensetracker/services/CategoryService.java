package com.expensetracker.services;

import com.expensetracker.dao.CategoryDAO;
import com.expensetracker.dao.impl.CategoryDAOImpl;
import com.expensetracker.model.Category;
import com.expensetracker.model.User;
import com.expensetracker.utils.DatabaseManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Service class for category operations.
 */
public class CategoryService {

    private static final Logger logger = LoggerFactory.getLogger(CategoryService.class);

    private final CategoryDAO categoryDAO;

    public CategoryService() {
        this.categoryDAO = new CategoryDAOImpl(DatabaseManager.getInstance().getConnection());
    }

    /**
     * Create a new category.
     */
    public Category createCategory(Category category) throws Exception {
        validateCategory(category);

        // Check if category with same name already exists for this user
        Category existing = categoryDAO.findByNameAndUser(category.getName(), category.getUser());
        if (existing != null) {
            throw new IllegalArgumentException("Category with name '" + category.getName() + "' already exists");
        }

        Category savedCategory = categoryDAO.save(category);
        logger.info("Category created successfully: {}", savedCategory.getId());
        return savedCategory;
    }

    /**
     * Update an existing category.
     */
    public Category updateCategory(Category category) throws Exception {
        validateCategory(category);
        if (category.getId() == null) {
            throw new IllegalArgumentException("Category ID cannot be null for update");
        }

        // Check if another category with same name exists
        Category existing = categoryDAO.findByNameAndUser(category.getName(), category.getUser());
        if (existing != null && !existing.getId().equals(category.getId())) {
            throw new IllegalArgumentException("Category with name '" + category.getName() + "' already exists");
        }

        Category updatedCategory = categoryDAO.update(category);
        logger.info("Category updated successfully: {}", updatedCategory.getId());
        return updatedCategory;
    }

    /**
     * Delete a category.
     */
    public void deleteCategory(Long categoryId) throws Exception {
        categoryDAO.deleteById(categoryId);
        logger.info("Category deleted successfully: {}", categoryId);
    }

    /**
     * Get category by ID.
     */
    public Category getCategoryById(Long id) throws Exception {
        return categoryDAO.findById(id);
    }

    /**
     * Get all categories for a user (including default categories).
     */
    public List<Category> getCategoriesForUser(User user) throws Exception {
        return categoryDAO.findByUser(user);
    }

    /**
     * Get default categories.
     */
    public List<Category> getDefaultCategories() throws Exception {
        return categoryDAO.findDefaultCategories();
    }

    /**
     * Get category by name for a user.
     */
    public Category getCategoryByNameAndUser(String name, User user) throws Exception {
        return categoryDAO.findByNameAndUser(name, user);
    }

    /**
     * Get or create a category by name.
     * If the category doesn't exist, it will be created.
     */
    public Category getOrCreateCategory(String name, User user) throws Exception {
        Category category = categoryDAO.findByNameAndUser(name, user);
        if (category == null) {
            category = new Category(name, user);
            category = categoryDAO.save(category);
            logger.info("New category created: {}", category.getName());
        }
        return category;
    }

    private void validateCategory(Category category) {
        if (category == null) {
            throw new IllegalArgumentException("Category cannot be null");
        }
        if (category.getName() == null || category.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Category name cannot be empty");
        }
        if (category.getName().length() > 50) {
            throw new IllegalArgumentException("Category name cannot exceed 50 characters");
        }
    }
}