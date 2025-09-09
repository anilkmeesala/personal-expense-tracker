package com.expensetracker.dao;

import com.expensetracker.model.User;

/**
 * Data Access Object interface for User operations.
 */
public interface UserDAO {

    /**
     * Save a new user.
     * @param user the user to save
     * @return the saved user with generated ID
     * @throws Exception if database operation fails
     */
    User save(User user) throws Exception;

    /**
     * Find user by ID.
     * @param id the user ID
     * @return the user or null if not found
     * @throws Exception if database operation fails
     */
    User findById(Long id) throws Exception;

    /**
     * Find user by username.
     * @param username the username
     * @return the user or null if not found
     * @throws Exception if database operation fails
     */
    User findByUsername(String username) throws Exception;

    /**
     * Find user by email.
     * @param email the email
     * @return the user or null if not found
     * @throws Exception if database operation fails
     */
    User findByEmail(String email) throws Exception;

    /**
     * Update an existing user.
     * @param user the user to update
     * @return the updated user
     * @throws Exception if database operation fails
     */
    User update(User user) throws Exception;

    /**
     * Delete user by ID.
     * @param id the user ID
     * @throws Exception if database operation fails
     */
    void deleteById(Long id) throws Exception;

    /**
     * Check if username exists.
     * @param username the username to check
     * @return true if username exists, false otherwise
     * @throws Exception if database operation fails
     */
    boolean usernameExists(String username) throws Exception;

    /**
     * Check if email exists.
     * @param email the email to check
     * @return true if email exists, false otherwise
     * @throws Exception if database operation fails
     */
    boolean emailExists(String email) throws Exception;
}