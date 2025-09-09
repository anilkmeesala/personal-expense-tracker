package com.expensetracker.view;

import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;
import com.expensetracker.model.User;
import com.expensetracker.services.CategoryService;
import com.expensetracker.services.ExpenseService;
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
 * Controller for the Add Expense dialog.
 */
public class AddExpenseDialogController implements Initializable {

    private static final Logger logger = LoggerFactory.getLogger(AddExpenseDialogController.class);

    // Services
    private ExpenseService expenseService;
    private CategoryService categoryService;

    // Current user
    private User currentUser;

    // Dialog result
    private Expense createdExpense;

    // Dialog reference for closing
    private Dialog<ButtonType> dialog;

    // FXML Components
    @FXML private TextField titleField;
    @FXML private TextField amountField;
    @FXML private ComboBox<Category> categoryComboBox;
    @FXML private CheckBox customCategoryCheckBox;
    @FXML private TextField customCategoryField;
    @FXML private DatePicker datePicker;
    @FXML private TextArea descriptionArea;
    @FXML private TextField locationField;
    @FXML private CheckBox paidCheckBox;

    // Error labels
    @FXML private Label titleErrorLabel;
    @FXML private Label amountErrorLabel;
    @FXML private Label categoryErrorLabel;
    @FXML private Label dateErrorLabel;

    // Data
    private ObservableList<Category> categories = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try {
            // Initialize services
            expenseService = new ExpenseService();
            categoryService = new CategoryService();

            // Set default date to today
            datePicker.setValue(LocalDate.now());

            // Setup category combo box
            categoryComboBox.setItems(categories);
            loadCategories();

            // Setup custom category functionality
            setupCustomCategoryHandling();

            // Setup input validation
            setupValidation();

            // Clear error messages
            clearErrorMessages();

        } catch (Exception e) {
            logger.error("Failed to initialize add expense dialog", e);
            showError("Initialization Error", "Failed to initialize dialog: " + e.getMessage());
        }
    }

    private void setupCustomCategoryHandling() {
        customCategoryCheckBox.setOnAction(event -> {
            boolean isCustom = customCategoryCheckBox.isSelected();
            customCategoryField.setDisable(!isCustom);
            categoryComboBox.setDisable(isCustom);

            if (isCustom) {
                customCategoryField.requestFocus();
            } else {
                categoryComboBox.requestFocus();
            }
        });

        customCategoryField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (customCategoryCheckBox.isSelected()) {
                clearErrorMessages();
            }
        });
    }

    private void setupValidation() {
        // Title validation
        titleField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.trim().isEmpty()) {
                titleErrorLabel.setText("");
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
                Expense expense = createExpenseFromForm();

                // Run database operation in background thread to avoid UI freezing
                javafx.concurrent.Task<Expense> saveTask = new javafx.concurrent.Task<Expense>() {
                    @Override
                    protected Expense call() throws Exception {
                        return expenseService.addExpense(expense);
                    }

                    @Override
                    protected void succeeded() {
                        createdExpense = getValue();
                        logger.info("Expense created successfully: {}", createdExpense.getId());

                        // Close dialog on UI thread
                        Platform.runLater(() -> {
                            closeDialog();
                        });
                    }

                    @Override
                    protected void failed() {
                        Throwable exception = getException();
                        logger.error("Failed to save expense", exception);

                        // Show error on UI thread
                        Platform.runLater(() -> {
                            showError("Save Error", "Failed to save expense: " + exception.getMessage());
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
        createdExpense = null;
        closeDialog();
    }

    private boolean validateForm() {
        clearErrorMessages();
        boolean isValid = true;

        // Validate title
        String title = titleField.getText();
        if (title == null || title.trim().isEmpty()) {
            titleErrorLabel.setText("Title is required");
            isValid = false;
        } else if (title.length() > 100) {
            titleErrorLabel.setText("Title cannot exceed 100 characters");
            isValid = false;
        }

        // Validate amount
        String amountText = amountField.getText();
        if (amountText == null || amountText.trim().isEmpty()) {
            amountErrorLabel.setText("Amount is required");
            isValid = false;
        } else {
            try {
                double amount = Double.parseDouble(amountText);
                if (amount <= 0) {
                    amountErrorLabel.setText("Amount must be greater than 0");
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                amountErrorLabel.setText("Please enter a valid number");
                isValid = false;
            }
        }

        // Validate category
        Category selectedCategory = categoryComboBox.getValue();
        String customCategoryName = customCategoryField.getText();

        if (customCategoryCheckBox.isSelected()) {
            if (customCategoryName == null || customCategoryName.trim().isEmpty()) {
                categoryErrorLabel.setText("Custom category name is required");
                isValid = false;
            }
        } else {
            if (selectedCategory == null) {
                categoryErrorLabel.setText("Please select a category");
                isValid = false;
            }
        }

        // Validate date
        LocalDate selectedDate = datePicker.getValue();
        if (selectedDate == null) {
            dateErrorLabel.setText("Date is required");
            isValid = false;
        } else if (selectedDate.isAfter(LocalDate.now().plusDays(1))) {
            dateErrorLabel.setText("Date cannot be in the future");
            isValid = false;
        }

        return isValid;
    }

    private Expense createExpenseFromForm() throws Exception {
        Expense expense = new Expense();

        // Set basic properties
        expense.setTitle(titleField.getText().trim());
        expense.setAmount(new BigDecimal(amountField.getText().trim()));
        expense.setDate(datePicker.getValue());
        expense.setDescription(descriptionArea.getText());
        expense.setLocation(locationField.getText());
        expense.setPaid(paidCheckBox.isSelected());
        expense.setUser(currentUser);

        // Set category
        if (customCategoryCheckBox.isSelected()) {
            String customCategoryName = customCategoryField.getText().trim();
            Category customCategory = categoryService.getOrCreateCategory(customCategoryName, currentUser);
            expense.setCategory(customCategory);
        } else {
            expense.setCategory(categoryComboBox.getValue());
        }

        return expense;
    }

    private void clearErrorMessages() {
        titleErrorLabel.setText("");
        amountErrorLabel.setText("");
        categoryErrorLabel.setText("");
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
                if (titleField != null && titleField.getScene() != null) {
                    DialogPane dialogPane = (DialogPane) titleField.getScene().getRoot();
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
    public Expense getCreatedExpense() {
        return createdExpense;
    }

    public void setCurrentUser(User currentUser) {
        this.currentUser = currentUser;
    }

    public void setExpenseService(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    public void setCategoryService(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    public void setDialog(Dialog<ButtonType> dialog) {
        this.dialog = dialog;
    }
}