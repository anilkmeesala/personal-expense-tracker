package com.expensetracker.view;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * Main view of the application.
 */
public class MainView {

    private static final Logger logger = LoggerFactory.getLogger(MainView.class);

    private Parent root;

    public MainView() {
        loadView();
    }

    private void loadView() {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(getClass().getResource("/fxml/WorkingMainView.fxml"));
            root = loader.load();
            logger.info("Main view loaded successfully");
        } catch (IOException e) {
            logger.error("Failed to load main view", e);
            throw new RuntimeException("Failed to load main view", e);
        }
    }

    public Parent getView() {
        return root;
    }
}