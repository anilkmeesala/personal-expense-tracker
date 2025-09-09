package com.expensetracker.dao;

import com.expensetracker.model.Category;
import com.expensetracker.model.User;
import java.util.List;

/**
 * Data Access Object interface for Category operations.
 */
public interface CategoryDAO {

    /**
     * Save a new category.
     * @param category the category to save
     * @return the saved category with generated ID
     * @throws Exception if database operation fails
     */
    Category save(Category category) throws Exception;

    /**
     * Find category by ID.
     * @param id the category ID
     * @return the category or null if not found
     * @throws Exception if database operation fails
     */
    Category findById(Long id) throws Exception;

    /**
     * Find all categories for a user.
     * @param user the user (null for default categories)
     * @return list of categories
     * @throws Exception if database operation fails
     */
    List<Category> findByUser(User user) throws Exception;

    /**
     * Find all default categories.
     * @return list of default categories
     * @throws Exception if database operation fails
     */
    List<Category> findDefaultCategories() throws Exception;

    /**
     * Update an existing category.
     * @param category the category to update
     * @return the updated category
     * @throws Exception if database operation fails
     */
    Category update(Category category) throws Exception;

    /**
     * Delete category by ID.
     * @param id the category ID
     * @throws Exception if database operation fails
     */
    void deleteById(Long id) throws Exception;

    /**
     * Find category by name for a user.
     * @param name the category name
     * @param user the user (null for default categories)
     * @return the category or null if not found
     * @throws Exception if database operation fails
     */
    Category findByNameAndUser(String name, User user) throws Exception;
}