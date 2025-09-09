package com.expensetracker.services;

import com.expensetracker.dao.UserDAO;
import com.expensetracker.dao.impl.UserDAOImpl;
import com.expensetracker.model.User;
import com.expensetracker.utils.DatabaseManager;
import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Service class for user authentication and registration.
 */
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private final UserDAO userDAO;

    public AuthService() {
        this.userDAO = new UserDAOImpl(DatabaseManager.getInstance().getConnection());
    }

    /**
     * Register a new user.
     */
    public User register(String username, String password, String email) throws Exception {
        validateRegistrationData(username, password, email);

        // Check if username already exists
        if (userDAO.usernameExists(username)) {
            throw new IllegalArgumentException("Username already exists");
        }

        // Check if email already exists
        if (email != null && !email.trim().isEmpty() && userDAO.emailExists(email)) {
            throw new IllegalArgumentException("Email already exists");
        }

        // Hash the password
        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());

        // Create new user
        User user = new User(username, hashedPassword, email);
        User savedUser = userDAO.save(user);

        logger.info("User registered successfully: {}", savedUser.getUsername());
        return savedUser;
    }

    /**
     * Authenticate a user with username and password.
     */
    public User login(String username, String password) throws Exception {
        validateLoginData(username, password);

        // Find user by username
        User user = userDAO.findByUsername(username);
        if (user == null) {
            throw new IllegalArgumentException("Invalid username or password");
        }

        // Verify password
        if (!BCrypt.checkpw(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid username or password");
        }

        logger.info("User logged in successfully: {}", user.getUsername());
        return user;
    }

    /**
     * Change user password.
     */
    public void changePassword(User user, String currentPassword, String newPassword) throws Exception {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }

        validatePassword(newPassword);

        // Verify current password
        if (!BCrypt.checkpw(currentPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }

        // Hash new password
        String hashedPassword = BCrypt.hashpw(newPassword, BCrypt.gensalt());
        user.setPasswordHash(hashedPassword);

        // Update user
        userDAO.update(user);
        logger.info("Password changed successfully for user: {}", user.getUsername());
    }

    /**
     * Update user profile information.
     */
    public User updateProfile(User user, String newUsername, String newEmail) throws Exception {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }

        validateUsername(newUsername);
        validateEmail(newEmail);

        // Check if new username is already taken by another user
        if (!user.getUsername().equals(newUsername) && userDAO.usernameExists(newUsername)) {
            throw new IllegalArgumentException("Username already exists");
        }

        // Check if new email is already taken by another user
        if (newEmail != null && !newEmail.trim().isEmpty() &&
            !newEmail.equals(user.getEmail()) && userDAO.emailExists(newEmail)) {
            throw new IllegalArgumentException("Email already exists");
        }

        user.setUsername(newUsername);
        user.setEmail(newEmail);

        User updatedUser = userDAO.update(user);
        logger.info("Profile updated successfully for user: {}", updatedUser.getUsername());
        return updatedUser;
    }

    /**
     * Get user by ID.
     */
    public User getUserById(Long id) throws Exception {
        return userDAO.findById(id);
    }

    /**
     * Get user by username.
     */
    public User getUserByUsername(String username) throws Exception {
        return userDAO.findByUsername(username);
    }

    /**
     * Delete user account.
     */
    public void deleteUser(User user) throws Exception {
        if (user == null || user.getId() == null) {
            throw new IllegalArgumentException("Invalid user");
        }

        userDAO.deleteById(user.getId());
        logger.info("User account deleted: {}", user.getUsername());
    }

    private void validateRegistrationData(String username, String password, String email) {
        validateUsername(username);
        validatePassword(password);
        validateEmail(email);
    }

    private void validateLoginData(String username, String password) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty");
        }
    }

    private void validateUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }
        if (username.length() < 3) {
            throw new IllegalArgumentException("Username must be at least 3 characters long");
        }
        if (username.length() > 50) {
            throw new IllegalArgumentException("Username cannot exceed 50 characters");
        }
        if (!username.matches("^[a-zA-Z0-9_]+$")) {
            throw new IllegalArgumentException("Username can only contain letters, numbers, and underscores");
        }
    }

    private void validatePassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty");
        }
        if (password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters long");
        }
        if (password.length() > 100) {
            throw new IllegalArgumentException("Password cannot exceed 100 characters");
        }
    }

    private void validateEmail(String email) {
        if (email != null && !email.trim().isEmpty()) {
            if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
                throw new IllegalArgumentException("Invalid email format");
            }
            if (email.length() > 100) {
                throw new IllegalArgumentException("Email cannot exceed 100 characters");
            }
        }
    }
}