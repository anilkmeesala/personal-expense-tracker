package com.expensetracker.view;

import com.expensetracker.model.User;
import com.expensetracker.services.AnalyticsService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;
import java.time.LocalDate;
import java.util.*;

/**
 * Controller for the analytics view.
 */
public class AnalyticsController implements Initializable {

    private static final Logger logger = LoggerFactory.getLogger(AnalyticsController.class);

    // Services
    private AnalyticsService analyticsService;
    private User currentUser;

    // FXML Components
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private ComboBox<Integer> yearComboBox;
    @FXML private PieChart categoryPieChart;
    @FXML private LineChart<String, Number> monthlyLineChart;
    @FXML private BarChart<String, Number> yearlyBarChart;
    @FXML private Label statusLabel;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try {
            analyticsService = new AnalyticsService();

            // Initialize date pickers with default range (last 30 days)
            LocalDate endDate = LocalDate.now();
            LocalDate startDate = endDate.minusDays(30);
            startDatePicker.setValue(startDate);
            endDatePicker.setValue(endDate);

            // Initialize year combo box
            initializeYearComboBox();

            // Don't load analytics here - wait for user to be set
            updateStatus("Analytics view initialized - waiting for user data");

        } catch (Exception e) {
            logger.error("Failed to initialize analytics view", e);
            updateStatus("Failed to initialize analytics: " + e.getMessage());
        }
    }

    private void initializeYearComboBox() {
        int currentYear = LocalDate.now().getYear();
        ObservableList<Integer> years = FXCollections.observableArrayList();
        for (int i = currentYear - 4; i <= currentYear; i++) {
            years.add(i);
        }
        yearComboBox.setItems(years);
        yearComboBox.setValue(currentYear);

        // Load monthly chart when year changes
        yearComboBox.setOnAction(e -> loadMonthlyChart());
    }

    @FXML
    private void refreshAnalytics() {
        loadAnalytics();
    }

    @FXML
    private void applyDateFilter() {
        LocalDate startDate = startDatePicker.getValue();
        LocalDate endDate = endDatePicker.getValue();

        if (startDate != null && endDate != null) {
            if (startDate.isAfter(endDate)) {
                showError("Invalid Date Range", "Start date cannot be after end date");
                return;
            }
            loadCategoryChart();
            loadYearlyChart();
            updateStatus("Date filter applied: " + startDate + " to " + endDate);
        } else {
            showError("Missing Dates", "Please select both start and end dates");
        }
    }

    private void loadAnalytics() {
        try {
            loadCategoryChart();
            loadMonthlyChart();
            loadYearlyChart();
            updateStatus("Analytics data loaded successfully");
        } catch (Exception e) {
            logger.error("Failed to load analytics", e);
            updateStatus("Failed to load analytics: " + e.getMessage());
        }
    }

    private void loadCategoryChart() {
        try {
            LocalDate startDate = startDatePicker.getValue();
            LocalDate endDate = endDatePicker.getValue();

            if (startDate == null || endDate == null) {
                return;
            }

            Map<String, Double> categoryData = analyticsService.getCategoryTotals(currentUser, startDate, endDate);

            ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();
            for (Map.Entry<String, Double> entry : categoryData.entrySet()) {
                pieChartData.add(new PieChart.Data(entry.getKey(), entry.getValue()));
            }

            categoryPieChart.setData(pieChartData);

        } catch (Exception e) {
            logger.error("Failed to load category chart", e);
        }
    }

    private void loadMonthlyChart() {
        try {
            Integer selectedYear = yearComboBox.getValue();
            if (selectedYear == null) {
                return;
            }

            Map<Integer, Double> monthlyData = analyticsService.getMonthlyTotals(currentUser, selectedYear);

            // Clear existing data
            monthlyLineChart.getData().clear();

            // Create series
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Monthly Expenses - " + selectedYear);

            // Month names
            String[] monthNames = {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
                                 "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};

            for (int month = 1; month <= 12; month++) {
                double amount = monthlyData.getOrDefault(month, 0.0);
                series.getData().add(new XYChart.Data<>(monthNames[month - 1], amount));
            }

            monthlyLineChart.getData().add(series);

        } catch (Exception e) {
            logger.error("Failed to load monthly chart", e);
        }
    }

    private void loadYearlyChart() {
        try {
            LocalDate startDate = startDatePicker.getValue();
            LocalDate endDate = endDatePicker.getValue();

            if (startDate == null || endDate == null) {
                return;
            }

            int startYear = startDate.getYear();
            int endYear = endDate.getYear();

            Map<Integer, Double> yearlyData = analyticsService.getYearlyTotals(currentUser, startYear, endYear);

            // Clear existing data
            yearlyBarChart.getData().clear();

            // Create series
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Yearly Expenses");

            for (int year = startYear; year <= endYear; year++) {
                double amount = yearlyData.getOrDefault(year, 0.0);
                series.getData().add(new XYChart.Data<>(String.valueOf(year), amount));
            }

            yearlyBarChart.getData().add(series);

        } catch (Exception e) {
            logger.error("Failed to load yearly chart", e);
        }
    }

    private void updateStatus(String message) {
        if (statusLabel != null) {
            statusLabel.setText(message);
        }
        logger.info(message);
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Setter for current user
    public void setCurrentUser(User user) {
        this.currentUser = user;
        // Load analytics now that user is set
        if (currentUser != null) {
            loadAnalytics();
            updateStatus("Analytics loaded for user: " + currentUser.getUsername());
        }
    }
}