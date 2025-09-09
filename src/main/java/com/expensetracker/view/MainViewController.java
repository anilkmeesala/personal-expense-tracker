package com.expensetracker.view;

import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;
import com.expensetracker.model.User;
import com.expensetracker.Main;
import com.expensetracker.services.AuthService;
import com.expensetracker.services.BudgetService;
import com.expensetracker.services.CategoryService;
import com.expensetracker.services.ExpenseService;
import com.expensetracker.services.ExportService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

import java.math.BigDecimal;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controller for the main application view.
 */
public class MainViewController implements Initializable {

    private static final Logger logger = LoggerFactory.getLogger(MainViewController.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MMM dd, yyyy");

    // Services
    private ExpenseService expenseService;
    private CategoryService categoryService;
    private BudgetService budgetService;
    private AuthService authService;
    private ExportService exportService;

    // Current user
    private User currentUser;

    // Data
    private ObservableList<Expense> expenses = FXCollections.observableArrayList();
    private ObservableList<Category> categories = FXCollections.observableArrayList();

    // FXML Components
    @FXML private TextField searchField;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private ComboBox<Category> categoryFilterComboBox;
    @FXML private ListView<Expense> expensesListView;
    @FXML private Label todayTotalLabel;
    @FXML private Label weekTotalLabel;
    @FXML private Label monthTotalLabel;
    @FXML private Label yearTotalLabel;
    @FXML private Label detailTitleLabel;
    @FXML private Label detailAmountLabel;
    @FXML private Label detailCategoryLabel;
    @FXML private Label detailDateLabel;
    @FXML private Label detailLocationLabel;
    @FXML private Label detailStatusLabel;
    @FXML private TextArea detailDescriptionArea;
    @FXML private Label statusLabel;
    @FXML private Label totalExpensesLabel;
    @FXML private Label currentUserLabel;
    @FXML private Button editButton;
    @FXML private Button deleteButton;
    @FXML private Button paidButton;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try {
            // Initialize services
            expenseService = new ExpenseService();
            categoryService = new CategoryService();
            budgetService = new BudgetService();
            authService = new AuthService();
            exportService = new ExportService();

            // TODO: Implement proper user authentication system
            // For now, create a temporary user for development
            try {
                currentUser = new com.expensetracker.model.User("user", null, "user@example.com");
                currentUser.setId(1L);
            } catch (Exception e) {
                logger.warn("Could not create temporary user", e);
            }

            // Setup UI components (only if they exist)
            if (expensesListView != null) {
                setupListView();
            }
            if (searchField != null) {
                setupSearchField();
            }
            if (categoryFilterComboBox != null) {
                setupCategoryFilter();
            }

            // Load initial data
            loadExpenses();
            updateSummaryTotals();

            // Set current user display
            if (currentUserLabel != null && currentUser != null) {
                currentUserLabel.setText(currentUser.getUsername());
            }

            // Set initial status
            updateStatus("Application started successfully");

        } catch (Exception e) {
            logger.error("Failed to initialize main view", e);
            showError("Initialization Error", "Failed to initialize the application: " + e.getMessage());
        }
    }

    private void setupListView() {
        expensesListView.setItems(expenses);
        expensesListView.setCellFactory(param -> new ListCell<Expense>() {
            @Override
            protected void updateItem(Expense expense, boolean empty) {
                super.updateItem(expense, empty);
                if (empty || expense == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    VBox vbox = new VBox(5);
                    HBox headerBox = new HBox(10);
                    headerBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

                    Label titleLabel = new Label(expense.getTitle());
                    titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

                    Label statusLabel = new Label(expense.isPaid() ? "✓ Paid" : "○ Unpaid");
                    statusLabel.setStyle(expense.isPaid()
                        ? "-fx-text-fill: #4CAF50; -fx-font-size: 11px; -fx-background-color: #e8f5e8; -fx-padding: 2 6 2 6; -fx-background-radius: 3;"
                        : "-fx-text-fill: #ff9800; -fx-font-size: 11px; -fx-background-color: #fff3e0; -fx-padding: 2 6 2 6; -fx-background-radius: 3;");

                    headerBox.getChildren().addAll(titleLabel, statusLabel);

                    Label detailsLabel = new Label(String.format("$%.2f • %s • %s",
                        expense.getAmount(),
                        expense.getCategory() != null ? expense.getCategory().getName() : "No Category",
                        expense.getDate().format(DATE_FORMATTER)));

                    detailsLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #666666;");

                    vbox.getChildren().addAll(headerBox, detailsLabel);

                    if (expense.getLocation() != null && !expense.getLocation().trim().isEmpty()) {
                        Label locationLabel = new Label("📍 " + expense.getLocation());
                        locationLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #888888;");
                        vbox.getChildren().add(locationLabel);
                    }

                    if (expense.getDescription() != null && !expense.getDescription().trim().isEmpty()) {
                        String desc = expense.getDescription().length() > 50
                            ? expense.getDescription().substring(0, 50) + "..."
                            : expense.getDescription();
                        Label descLabel = new Label("💬 " + desc);
                        descLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #999999;");
                        vbox.getChildren().add(descLabel);
                    }

                    setGraphic(vbox);
                }
            }
        });

        // Handle selection changes to enable/disable buttons
        expensesListView.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            boolean hasSelection = newSelection != null;
            if (editButton != null) editButton.setDisable(!hasSelection);
            if (deleteButton != null) deleteButton.setDisable(!hasSelection);
            if (paidButton != null) paidButton.setDisable(!hasSelection);
        });
    }

    private void setupSearchField() {
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && !newValue.trim().isEmpty()) {
                performSearch();
            } else {
                loadExpenses();
            }
        });
    }

    private void setupCategoryFilter() {
        categoryFilterComboBox.setItems(categories);
        loadCategories();
    }

    private void loadCategories() {
        try {
            List<Category> categoryList = categoryService.getCategoriesForUser(currentUser);
            categories.clear();
            // Add "All Categories" option
            Category allCategories = new Category();
            allCategories.setId(-1L);
            allCategories.setName("All Categories");
            categories.add(allCategories);
            categories.addAll(categoryList);
            categoryFilterComboBox.setValue(allCategories);
        } catch (Exception e) {
            logger.error("Failed to load categories for filter", e);
        }
    }

    @FXML
    private void showAddExpenseDialog() {
        try {
            // Load the dialog FXML
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(getClass().getResource("/fxml/AddExpenseDialog.fxml"));
            DialogPane dialogPane = loader.load();

            // Create the dialog
            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setDialogPane(dialogPane);
            dialog.setTitle("Add New Expense");

            // Get the controller
            AddExpenseDialogController controller = loader.getController();
            controller.setCurrentUser(currentUser);
            controller.setExpenseService(expenseService);
            controller.setCategoryService(categoryService);
            controller.setDialog(dialog);

            // Add buttons
            ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
            ButtonType cancelButtonType = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
            dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, cancelButtonType);

            // Handle save button - call handleSave when save button is clicked
            Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveButtonType);
            saveButton.setOnAction(event -> {
                controller.handleSave();
                // Don't close dialog here - let the controller handle it
                event.consume(); // Prevent default button action
            });

            // Show dialog - the controller will close it when save is complete
            dialog.showAndWait();

            // After dialog closes, refresh the UI if an expense was created
            if (controller.getCreatedExpense() != null) {
                Platform.runLater(() -> {
                    loadExpenses();
                    updateSummaryTotals();
                    updateStatus("Expense added successfully");
                });
            }

        } catch (Exception e) {
            logger.error("Failed to show add expense dialog", e);
            showError("Dialog Error", "Failed to open add expense dialog: " + e.getMessage());
        }
    }

    @FXML
    private void onExpenseSelected() {
        Expense selectedExpense = expensesListView.getSelectionModel().getSelectedItem();
        if (selectedExpense != null) {
            displayExpenseDetails(selectedExpense);
        }
    }

    @FXML
    private void editSelectedExpense() {
        Expense selectedExpense = expensesListView.getSelectionModel().getSelectedItem();
        if (selectedExpense != null) {
            try {
                // Load the edit dialog FXML
                FXMLLoader loader = new FXMLLoader();
                loader.setLocation(getClass().getResource("/fxml/EditExpenseDialog.fxml"));
                DialogPane dialogPane = loader.load();

                // Get the controller
                EditExpenseDialogController controller = loader.getController();
                controller.setCurrentUser(currentUser);
                controller.setExpenseService(expenseService);
                controller.setCategoryService(categoryService);
                controller.setExpenseToEdit(selectedExpense);

                // Create the dialog
                Dialog<ButtonType> dialog = new Dialog<>();
                dialog.setDialogPane(dialogPane);
                dialog.setTitle("Edit Expense");

                // Add buttons
                ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
                ButtonType cancelButtonType = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
                dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, cancelButtonType);

                // Handle save button
                dialog.setResultConverter(buttonType -> {
                    if (buttonType == saveButtonType) {
                        controller.handleSave();
                        return buttonType;
                    }
                    return null;
                });

                // Show dialog and handle result
                Optional<ButtonType> result = dialog.showAndWait();
                if (result.isPresent() && result.get() == saveButtonType) {
                    // Refresh the expense list
                    loadExpenses();
                    updateSummaryTotals();
                    updateStatus("Expense updated successfully");
                }

            } catch (Exception e) {
                logger.error("Failed to show edit expense dialog", e);
                showError("Dialog Error", "Failed to open edit expense dialog: " + e.getMessage());
            }
        } else {
            showWarning("No Selection", "Please select an expense to edit");
        }
    }

    @FXML
    private void deleteSelectedExpense() {
        Expense selectedExpense = expensesListView.getSelectionModel().getSelectedItem();
        if (selectedExpense != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Delete Expense");
            alert.setHeaderText("Delete Expense");
            alert.setContentText("Are you sure you want to delete this expense?");

            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    try {
                        expenseService.deleteExpense(selectedExpense.getId());
                        loadExpenses();
                        updateSummaryTotals();
                        clearExpenseDetails();
                        updateStatus("Expense deleted successfully");
                    } catch (Exception e) {
                        logger.error("Failed to delete expense", e);
                        showError("Delete Error", "Failed to delete expense: " + e.getMessage());
                    }
                }
            });
        } else {
            showWarning("No Selection", "Please select an expense to delete");
        }
    }

    @FXML
    private void toggleExpensePaid() {
        Expense selectedExpense = expensesListView.getSelectionModel().getSelectedItem();
        if (selectedExpense != null) {
            try {
                selectedExpense.setPaid(!selectedExpense.isPaid());
                expenseService.updateExpense(selectedExpense);
                loadExpenses();
                updateStatus("Expense payment status updated");
            } catch (Exception e) {
                logger.error("Failed to update expense payment status", e);
                showError("Update Error", "Failed to update expense: " + e.getMessage());
            }
        } else {
            showWarning("No Selection", "Please select an expense to update");
        }
    }

    @FXML
    private void performSearch() {
        String query = searchField.getText();
        if (query != null && !query.trim().isEmpty()) {
            try {
                List<Expense> searchResults = expenseService.searchExpenses(currentUser, query);
                expenses.clear();
                expenses.addAll(searchResults);
                updateStatus("Found " + searchResults.size() + " expenses matching '" + query + "'");
            } catch (Exception e) {
                logger.error("Failed to search expenses", e);
                showError("Search Error", "Failed to search expenses: " + e.getMessage());
            }
        } else {
            loadExpenses();
        }
    }

    @FXML
    private void onSearchKeyReleased() {
        // Search is handled by text property listener
    }

    @FXML
    private void showFilterDialog() {
        // TODO: Implement filter dialog
        showInfo("Filter", "Filter dialog will be implemented");
    }

    @FXML
    private void applyDateFilter() {
        LocalDate startDate = startDatePicker.getValue();
        LocalDate endDate = endDatePicker.getValue();

        if (startDate != null && endDate != null) {
            try {
                List<Expense> filteredExpenses = expenseService.getExpensesByDateRange(currentUser, startDate, endDate);
                expenses.clear();
                expenses.addAll(filteredExpenses);
                if (totalExpensesLabel != null) {
                    totalExpensesLabel.setText("Total Expenses: " + filteredExpenses.size());
                }
                updateStatus("Filtered by date range: " + startDate + " to " + endDate);
            } catch (Exception e) {
                logger.error("Failed to apply date filter", e);
                showError("Filter Error", "Failed to apply date filter: " + e.getMessage());
            }
        } else {
            showWarning("Date Filter", "Please select both start and end dates");
        }
    }

    @FXML
    private void clearFilters() {
        if (searchField != null) searchField.clear();
        if (startDatePicker != null) startDatePicker.setValue(null);
        if (endDatePicker != null) endDatePicker.setValue(null);
        if (categoryFilterComboBox != null) {
            // Reset to "All Categories"
            for (Category cat : categories) {
                if (cat.getId() != null && cat.getId().equals(-1L)) {
                    categoryFilterComboBox.setValue(cat);
                    break;
                }
            }
        }
        loadExpenses();
        updateStatus("Filters cleared");
    }

    @FXML
    private void applyCategoryFilter() {
        Category selectedCategory = categoryFilterComboBox.getValue();
        if (selectedCategory != null) {
            try {
                List<Expense> filteredExpenses;
                if (selectedCategory.getId() != null && selectedCategory.getId().equals(-1L)) {
                    // All categories
                    filteredExpenses = expenseService.getAllExpenses(currentUser);
                } else {
                    // Specific category
                    filteredExpenses = expenseService.getExpensesByCategory(currentUser, selectedCategory.getId());
                }

                expenses.clear();
                expenses.addAll(filteredExpenses);
                if (totalExpensesLabel != null) {
                    totalExpensesLabel.setText("Total Expenses: " + filteredExpenses.size());
                }
                updateStatus("Filtered by category: " + selectedCategory.getName());

            } catch (Exception e) {
                logger.error("Failed to apply category filter", e);
                showError("Filter Error", "Failed to apply category filter: " + e.getMessage());
            }
        }
    }

    @FXML
    private void showAnalytics() {
        try {
            // Load the analytics FXML
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(getClass().getResource("/fxml/AnalyticsView.fxml"));
            VBox analyticsView = loader.load();

            // Get the controller and set current user
            AnalyticsController controller = loader.getController();
            controller.setCurrentUser(currentUser);

            // Create a new stage for analytics
            Stage analyticsStage = new Stage();
            analyticsStage.setTitle("Expense Analytics");
            analyticsStage.setScene(new Scene(analyticsView, 900, 700));
            analyticsStage.initModality(Modality.APPLICATION_MODAL);
            analyticsStage.showAndWait();

        } catch (Exception e) {
            logger.error("Failed to show analytics view", e);
            showError("Analytics Error", "Failed to open analytics view: " + e.getMessage());
        }
    }

    @FXML
    private void showCategoriesDialog() {
        // TODO: Implement categories management dialog
        showInfo("Categories", "Categories management dialog will be implemented");
    }

    @FXML
    private void showBudgetDialog() {
        try {
            // Load the budget dialog FXML
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(getClass().getResource("/fxml/BudgetDialog.fxml"));
            DialogPane dialogPane = loader.load();

            // Create the dialog
            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setDialogPane(dialogPane);
            dialog.setTitle("Create New Budget");

            // Get the controller
            BudgetDialogController controller = loader.getController();
            controller.setCurrentUser(currentUser);
            controller.setBudgetService(budgetService);
            controller.setCategoryService(categoryService);
            controller.setDialog(dialog);

            // Add buttons
            ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
            ButtonType cancelButtonType = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
            dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, cancelButtonType);

            // Handle save button - call handleSave when save button is clicked
            Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveButtonType);
            saveButton.setOnAction(event -> {
                controller.handleSave();
                // Don't close dialog here - let the controller handle it
                event.consume(); // Prevent default button action
            });

            // Show dialog - the controller will close it when save is complete
            dialog.showAndWait();

            // After dialog closes, refresh the UI if a budget was created
            if (controller.getCreatedBudget() != null) {
                Platform.runLater(() -> {
                    updateStatus("Budget created successfully");
                });
            }

        } catch (Exception e) {
            logger.error("Failed to show budget dialog", e);
            showError("Budget Error", "Failed to open budget dialog: " + e.getMessage());
        }
    }

    @FXML
    private void showRecurringDialog() {
        // TODO: Implement recurring expenses dialog
        showInfo("Recurring Expenses", "Recurring expenses dialog will be implemented");
    }

    @FXML
    private void showImportDialog() {
        // TODO: Implement import dialog
        showInfo("Import", "Import functionality will be implemented");
    }

    @FXML
    private void showExportDialog() {
        try {
            // Create export options dialog
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Export Expenses");
            alert.setHeaderText("Choose export option");
            alert.setContentText("Select what you want to export:");

            ButtonType exportAll = new ButtonType("Export All");
            ButtonType exportFiltered = new ButtonType("Export Filtered");
            ButtonType cancel = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);

            alert.getButtonTypes().setAll(exportAll, exportFiltered, cancel);

            alert.showAndWait().ifPresent(response -> {
                if (response == exportAll) {
                    exportAllExpenses();
                } else if (response == exportFiltered) {
                    exportFilteredExpenses();
                }
            });

        } catch (Exception e) {
            logger.error("Failed to show export dialog", e);
            showError("Export Error", "Failed to open export dialog: " + e.getMessage());
        }
    }

    private void exportAllExpenses() {
        try {
            // Create file chooser
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Save Excel File");
            fileChooser.setInitialFileName("expenses_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + ".xlsx");
            fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Excel Files", "*.xlsx")
            );

            File file = fileChooser.showSaveDialog(null);
            if (file != null) {
                exportService.exportAllExpenses(currentUser, file.getAbsolutePath());
                updateStatus("Expenses exported successfully to: " + file.getName());
                showInfo("Export Complete", "Expenses exported successfully!");
            }

        } catch (Exception e) {
            logger.error("Failed to export all expenses", e);
            showError("Export Error", "Failed to export expenses: " + e.getMessage());
        }
    }

    private void exportFilteredExpenses() {
        try {
            LocalDate startDate = startDatePicker.getValue();
            LocalDate endDate = endDatePicker.getValue();

            if (startDate == null || endDate == null) {
                showError("Export Error", "Please set date filters first");
                return;
            }

            // Create file chooser
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Save Filtered Excel File");
            fileChooser.setInitialFileName("expenses_filtered_" + startDate + "_to_" + endDate + ".xlsx");
            fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Excel Files", "*.xlsx")
            );

            File file = fileChooser.showSaveDialog(null);
            if (file != null) {
                exportService.exportExpensesByDateRange(currentUser, startDate, endDate, file.getAbsolutePath());
                updateStatus("Filtered expenses exported successfully to: " + file.getName());
                showInfo("Export Complete", "Filtered expenses exported successfully!");
            }

        } catch (Exception e) {
            logger.error("Failed to export filtered expenses", e);
            showError("Export Error", "Failed to export filtered expenses: " + e.getMessage());
        }
    }

    @FXML
    private void setLightTheme() {
        applyTheme("light");
        updateStatus("Light theme applied");
    }

    @FXML
    private void setDarkTheme() {
        applyTheme("dark");
        updateStatus("Dark theme applied");
    }

    @FXML
    private void setVividTheme() {
        applyTheme("vivid");
        updateStatus("Vivid theme applied");
    }

    private void applyTheme(String themeName) {
        try {
            Scene scene = expensesListView.getScene();
            if (scene != null) {
                // Remove existing theme stylesheets
                scene.getStylesheets().removeIf(style -> style.contains("-theme.css"));

                // Add new theme stylesheet
                String themePath = "/styles/" + themeName + "-theme.css";
                scene.getStylesheets().add(getClass().getResource(themePath).toExternalForm());
            }
        } catch (Exception e) {
            logger.error("Failed to apply theme: {}", themeName, e);
            showError("Theme Error", "Failed to apply theme: " + e.getMessage());
        }
    }

    @FXML
    private void showAboutDialog() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About Personal Expense Tracker");
        alert.setHeaderText("Personal Expense Tracker v1.0.0");
        alert.setContentText("A comprehensive JavaFX desktop application for tracking personal expenses with advanced features including analytics, budgeting, and multi-user support.");
        alert.showAndWait();
    }

    @FXML
    private void showUserDialog() {
        try {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("User Information");
            alert.setHeaderText("Current User: " + (currentUser != null ? currentUser.getUsername() : "None"));
            alert.setContentText("User management features will be implemented in the next version.\n\n" +
                               "Current user: " + (currentUser != null ? currentUser.getUsername() : "Demo User") + "\n" +
                               "Email: " + (currentUser != null && currentUser.getEmail() != null ? currentUser.getEmail() : "demo@example.com"));
            alert.showAndWait();
        } catch (Exception e) {
            logger.error("Failed to show user dialog", e);
            showError("User Dialog Error", "Failed to open user dialog: " + e.getMessage());
        }
    }

    @FXML
    private void exitApplication() {
        System.exit(0);
    }

    @FXML
    private void refreshData() {
        loadExpenses();
        updateSummaryTotals();
        updateStatus("Data refreshed");
    }

    private void loadExpenses() {
        // Run database operation in background thread to avoid UI freezing
        javafx.concurrent.Task<List<Expense>> loadTask = new javafx.concurrent.Task<List<Expense>>() {
            @Override
            protected List<Expense> call() throws Exception {
                return expenseService.getAllExpenses(currentUser);
            }

            @Override
            protected void succeeded() {
                List<Expense> expenseList = getValue();
                Platform.runLater(() -> {
                    expenses.clear();
                    expenses.addAll(expenseList);
                    if (totalExpensesLabel != null) {
                        totalExpensesLabel.setText("Total Expenses: " + expenseList.size());
                    }
                });
            }

            @Override
            protected void failed() {
                Throwable exception = getException();
                logger.error("Failed to load expenses", exception);
                // Don't show error dialog on startup, just log it
            }
        };

        // Start the background task
        Thread loadThread = new Thread(loadTask);
        loadThread.setDaemon(true);
        loadThread.start();
    }

    private void updateSummaryTotals() {
        // Run database operations in background thread to avoid UI freezing
        javafx.concurrent.Task<double[]> totalsTask = new javafx.concurrent.Task<double[]>() {
            @Override
            protected double[] call() throws Exception {
                LocalDate now = LocalDate.now();
                LocalDate startOfWeek = now.minusDays(now.getDayOfWeek().getValue() - 1);
                LocalDate startOfMonth = now.withDayOfMonth(1);
                LocalDate startOfYear = now.withDayOfYear(1);

                double todayTotal = expenseService.getTotalAmount(currentUser, now, now);
                double weekTotal = expenseService.getTotalAmount(currentUser, startOfWeek, now);
                double monthTotal = expenseService.getTotalAmount(currentUser, startOfMonth, now);
                double yearTotal = expenseService.getTotalAmount(currentUser, startOfYear, now);

                return new double[]{todayTotal, weekTotal, monthTotal, yearTotal};
            }

            @Override
            protected void succeeded() {
                double[] totals = getValue();
                Platform.runLater(() -> {
                    if (todayTotalLabel != null) todayTotalLabel.setText(String.format("$%.2f", totals[0]));
                    if (weekTotalLabel != null) weekTotalLabel.setText(String.format("$%.2f", totals[1]));
                    if (monthTotalLabel != null) monthTotalLabel.setText(String.format("$%.2f", totals[2]));
                    if (yearTotalLabel != null) yearTotalLabel.setText(String.format("$%.2f", totals[3]));
                });
            }

            @Override
            protected void failed() {
                Throwable exception = getException();
                logger.error("Failed to update summary totals", exception);
                // Set default values only if labels exist
                Platform.runLater(() -> {
                    if (todayTotalLabel != null) todayTotalLabel.setText("$0.00");
                    if (weekTotalLabel != null) weekTotalLabel.setText("$0.00");
                    if (monthTotalLabel != null) monthTotalLabel.setText("$0.00");
                    if (yearTotalLabel != null) yearTotalLabel.setText("$0.00");
                });
            }
        };

        // Start the background task
        Thread totalsThread = new Thread(totalsTask);
        totalsThread.setDaemon(true);
        totalsThread.start();
    }

    private void displayExpenseDetails(Expense expense) {
        if (detailTitleLabel != null) detailTitleLabel.setText(expense.getTitle() != null ? expense.getTitle() : "");
        if (detailAmountLabel != null) detailAmountLabel.setText(expense.getAmount() != null ? String.format("$%.2f", expense.getAmount()) : "");
        if (detailCategoryLabel != null) detailCategoryLabel.setText(expense.getCategory() != null ? expense.getCategory().getName() : "No Category");
        if (detailDateLabel != null) detailDateLabel.setText(expense.getDate() != null ? expense.getDate().format(DATE_FORMATTER) : "");
        if (detailLocationLabel != null) detailLocationLabel.setText(expense.getLocation() != null ? expense.getLocation() : "");
        if (detailStatusLabel != null) detailStatusLabel.setText(expense.isPaid() ? "Paid" : "Unpaid");
        if (detailDescriptionArea != null) detailDescriptionArea.setText(expense.getDescription() != null ? expense.getDescription() : "");
    }

    private void clearExpenseDetails() {
        if (detailTitleLabel != null) detailTitleLabel.setText("-");
        if (detailAmountLabel != null) detailAmountLabel.setText("-");
        if (detailCategoryLabel != null) detailCategoryLabel.setText("-");
        if (detailDateLabel != null) detailDateLabel.setText("-");
        if (detailLocationLabel != null) detailLocationLabel.setText("-");
        if (detailStatusLabel != null) detailStatusLabel.setText("-");
        if (detailDescriptionArea != null) detailDescriptionArea.setText("");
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

    private void showWarning(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}