package com.expensetracker;

import com.expensetracker.model.User;
import com.expensetracker.services.AuthService;
import com.expensetracker.utils.DatabaseManager;
import com.expensetracker.view.MainView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main application class for Personal Expense Tracker.
 */
public class Main extends Application {

    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    private User currentUser;
    private AuthService authService;

    @Override
    public void start(Stage primaryStage) {
        try {
            // Initialize database connection
            DatabaseManager.getInstance();

            // Initialize services
            authService = new AuthService();

            // Create or get default user for demo purposes
            setupDefaultUser();

            // Create main view
            MainView mainView = new MainView();
            Scene scene = new Scene(mainView.getView(), 800, 600);

            // Apply CSS
            scene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());

            primaryStage.setTitle("Personal Expense Tracker");
            primaryStage.setScene(scene);
            primaryStage.setMinWidth(600);
            primaryStage.setMinHeight(400);
            primaryStage.show();

            logger.info("Application started successfully");
        } catch (Exception e) {
            logger.error("Failed to start application", e);
            throw new RuntimeException("Application startup failed", e);
        }
    }

    private void setupDefaultUser() {
        try {
            // Try to find existing user
            User existingUser = authService.getUserByUsername("user");
            if (existingUser == null) {
                // Create default user
                existingUser = authService.register("user", "user123", "user@example.com");
                logger.info("Created default user");
            }
            currentUser = existingUser;
            logger.info("Using user: {}", currentUser.getUsername());
        } catch (Exception e) {
            logger.error("Failed to setup default user", e);
            // Create a temporary user object
            currentUser = new User("user", null, "user@example.com");
            currentUser.setId(1L);
        }
    }

    public User getCurrentUser() {
        return currentUser;
    }

    @Override
    public void stop() {
        // Close database connection
        DatabaseManager.getInstance().closeConnection();
        logger.info("Application stopped");
    }

    public static void main(String[] args) {
        launch(args);
    }
}