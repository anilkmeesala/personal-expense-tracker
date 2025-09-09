package com.expensetracker.view;

import com.expensetracker.model.Budget;
import com.expensetracker.model.Category;
import com.expensetracker.model.User;
import com.expensetracker.services.BudgetService;
import com.expensetracker.services.CategoryService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controller for the Budget dialog.
 */
public class BudgetDialogController implements Initializable {

    private static final Logger logger = LoggerFactory.getLogger(BudgetDialogController.class);

    // Services
    private BudgetService budgetService;
    private CategoryService categoryService;

    // Current user
    private User currentUser;

    // Dialog result
    private Budget createdBudget;
    private Budget budgetToEdit;

    // Dialog reference for closing
    private Dialog<ButtonType> dialog;

    // FXML Components
    @FXML private TextField nameField;
    @FXML private ComboBox<Category> categoryComboBox;
    @FXML private TextField amountField;
    @FXML private ComboBox<String> periodComboBox;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private CheckBox activeCheckBox;
    @FXML private VBox dateRangeBox;

    // Error labels
    @FXML private Label nameErrorLabel;
    @FXML private Label categoryErrorLabel;
    @FXML private Label amountErrorLabel;
    @FXML private Label dateErrorLabel;

    // Data
    private ObservableList<Category> categories = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try {
            // Initialize services
            budgetService = new BudgetService();
            categoryService = new CategoryService();

            // Setup category combo box
            categoryComboBox.setItems(categories);
            loadCategories();

            // Setup period combo box
            periodComboBox.setValue("monthly");

            // Setup period change listener
            periodComboBox.setOnAction(event -> handlePeriodChange());

            // Setup input validation
            setupValidation();

            // Clear error messages
            clearErrorMessages();

            // Initially hide date range for non-custom periods
            dateRangeBox.setVisible(false);
            dateRangeBox.setManaged(false);

        } catch (Exception e) {
            logger.error("Failed to initialize budget dialog", e);
            showError("Initialization Error", "Failed to initialize dialog: " + e.getMessage());
        }
    }

    private void handlePeriodChange() {
        String selectedPeriod = periodComboBox.getValue();
        boolean isCustom = "custom".equals(selectedPeriod);

        dateRangeBox.setVisible(isCustom);
        dateRangeBox.setManaged(isCustom);

        if (isCustom) {
            // Set default date range for current month
            LocalDate now = LocalDate.now();
            startDatePicker.setValue(now.withDayOfMonth(1));
            endDatePicker.setValue(now.withDayOfMonth(now.lengthOfMonth()));
        }
    }

    private void setupValidation() {
        // Name validation
        nameField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.trim().isEmpty()) {
                nameErrorLabel.setText("");
            }
        });

        // Amount validation
        amountField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.trim().isEmpty()) {
                try {
                    Double.parseDouble(newValue);
                    amountErrorLabel.setText("");
                } catch (NumberFormatException e) {
                    amountErrorLabel.setText("Please enter a valid number");
                }
            }
        });

        // Category validation
        categoryComboBox.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                categoryErrorLabel.setText("");
            }
        });
    }

    private void loadCategories() {
        try {
            List<Category> categoryList = categoryService.getCategoriesForUser(currentUser);
            categories.clear();
            categories.addAll(categoryList);
        } catch (Exception e) {
            logger.error("Failed to load categories", e);
            showError("Load Error", "Failed to load categories: " + e.getMessage());
        }
    }

    public void handleSave() {
        if (validateForm()) {
            try {
                Budget budget = createBudgetFromForm();

                // Run database operation in background thread to avoid UI freezing
                javafx.concurrent.Task<Budget> saveTask = new javafx.concurrent.Task<Budget>() {
                    @Override
                    protected Budget call() throws Exception {
                        if (budgetToEdit != null) {
                            budget.setId(budgetToEdit.getId());
                            return budgetService.updateBudget(budget);
                        } else {
                            return budgetService.createBudget(budget);
                        }
                    }

                    @Override
                    protected void succeeded() {
                        createdBudget = getValue();
                        logger.info("Budget saved successfully: {}", createdBudget.getId());

                        // Close dialog on UI thread
                        Platform.runLater(() -> {
                            closeDialog();
                        });
                    }

                    @Override
                    protected void failed() {
                        Throwable exception = getException();
                        logger.error("Failed to save budget", exception);

                        // Show error on UI thread
                        Platform.runLater(() -> {
                            showError("Save Error", "Failed to save budget: " + exception.getMessage());
                        });
                    }
                };

                // Start the background task
                Thread saveThread = new Thread(saveTask);
                saveThread.setDaemon(true);
                saveThread.start();

            } catch (Exception e) {
                logger.error("Failed to start save operation", e);
                showError("Save Error", "Failed to start save operation: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleCancel() {
        createdBudget = null;
        closeDialog();
    }

    private boolean validateForm() {
        clearErrorMessages();
        boolean isValid = true;

        // Validate name
        String name = nameField.getText();
        if (name == null || name.trim().isEmpty()) {
            nameErrorLabel.setText("Budget name is required");
            isValid = false;
        } else if (name.length() > 100) {
            nameErrorLabel.setText("Budget name cannot exceed 100 characters");
            isValid = false;
        }

        // Validate amount
        String amountText = amountField.getText();
        if (amountText == null || amountText.trim().isEmpty()) {
            amountErrorLabel.setText("Budget amount is required");
            isValid = false;
        } else {
            try {
                double amount = Double.parseDouble(amountText);
                if (amount <= 0) {
                    amountErrorLabel.setText("Budget amount must be greater than 0");
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                amountErrorLabel.setText("Please enter a valid number");
                isValid = false;
            }
        }

        // Validate category
        Category selectedCategory = categoryComboBox.getValue();
        if (selectedCategory == null) {
            categoryErrorLabel.setText("Please select a category");
            isValid = false;
        }

        // Validate dates for custom period
        if ("custom".equals(periodComboBox.getValue())) {
            LocalDate startDate = startDatePicker.getValue();
            LocalDate endDate = endDatePicker.getValue();

            if (startDate == null || endDate == null) {
                dateErrorLabel.setText("Start and end dates are required for custom budgets");
                isValid = false;
            } else if (startDate.isAfter(endDate)) {
                dateErrorLabel.setText("Start date cannot be after end date");
                isValid = false;
            }
        }

        return isValid;
    }

    private Budget createBudgetFromForm() throws Exception {
        Budget budget;

        if (budgetToEdit != null) {
            budget = budgetToEdit;
        } else {
            budget = new Budget();
            budget.setUser(currentUser);
        }

        // Set basic properties
        budget.setName(nameField.getText().trim());
        budget.setAmount(new BigDecimal(amountField.getText().trim()));
        budget.setCategory(categoryComboBox.getValue());
        budget.setPeriod(periodComboBox.getValue());
        budget.setActive(activeCheckBox.isSelected());

        // Set dates based on period
        String period = periodComboBox.getValue();
        if ("custom".equals(period)) {
            budget.setStartDate(startDatePicker.getValue());
            budget.setEndDate(endDatePicker.getValue());
        } else if ("monthly".equals(period)) {
            LocalDate now = LocalDate.now();
            budget.setStartDate(now.withDayOfMonth(1));
            budget.setEndDate(now.withDayOfMonth(now.lengthOfMonth()));
        } else if ("yearly".equals(period)) {
            LocalDate now = LocalDate.now();
            budget.setStartDate(now.withDayOfYear(1));
            budget.setEndDate(now.withDayOfYear(now.lengthOfYear()));
        }

        return budget;
    }

    private void clearErrorMessages() {
        nameErrorLabel.setText("");
        categoryErrorLabel.setText("");
        amountErrorLabel.setText("");
        dateErrorLabel.setText("");
    }

    private void closeDialog() {
        try {
            if (dialog != null) {
                // Close the dialog directly
                dialog.close();
            } else {
                // Fallback: try to find the dialog through scene
                logger.warn("Dialog reference is null, using fallback method");
                if (nameField != null && nameField.getScene() != null) {
                    DialogPane dialogPane = (DialogPane) nameField.getScene().getRoot();
                    if (dialogPane != null && dialogPane.getScene() != null && dialogPane.getScene().getWindow() != null) {
                        dialogPane.getScene().getWindow().hide();
                    }
                }
            }
        } catch (Exception e) {
            logger.error("Failed to close dialog", e);
        }
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Getters and setters
    public Budget getCreatedBudget() {
        return createdBudget;
    }

    public void setCurrentUser(User currentUser) {
        this.currentUser = currentUser;
    }

    public void setBudgetService(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    public void setCategoryService(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    public void setDialog(Dialog<ButtonType> dialog) {
        this.dialog = dialog;
    }

    public void setBudgetToEdit(Budget budgetToEdit) {
        this.budgetToEdit = budgetToEdit;
        if (budgetToEdit != null) {
            populateFormWithBudget(budgetToEdit);
        }
    }

    private void populateFormWithBudget(Budget budget) {
        nameField.setText(budget.getName());
        amountField.setText(budget.getAmount().toString());
        categoryComboBox.setValue(budget.getCategory());
        periodComboBox.setValue(budget.getPeriod());
        activeCheckBox.setSelected(budget.isActive());

        if (budget.getStartDate() != null) {
            startDatePicker.setValue(budget.getStartDate());
        }
        if (budget.getEndDate() != null) {
            endDatePicker.setValue(budget.getEndDate());
        }

        // Show date range if custom period
        handlePeriodChange();
    }
}