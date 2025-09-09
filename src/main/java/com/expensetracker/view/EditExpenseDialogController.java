package com.expensetracker.view;

import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;
import com.expensetracker.model.User;
import com.expensetracker.services.CategoryService;
import com.expensetracker.services.ExpenseService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controller for the Edit Expense dialog.
 */
public class EditExpenseDialogController implements Initializable {

    private static final Logger logger = LoggerFactory.getLogger(EditExpenseDialogController.class);

    // Services
    private ExpenseService expenseService;
    private CategoryService categoryService;

    // Current user and expense
    private User currentUser;
    private Expense expenseToEdit;

    // Dialog result
    private Expense updatedExpense;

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
            logger.error("Failed to initialize edit expense dialog", e);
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

    public void loadExpenseData() {
        if (expenseToEdit != null) {
            // Populate fields with existing expense data
            titleField.setText(expenseToEdit.getTitle());
            amountField.setText(expenseToEdit.getAmount() != null ? expenseToEdit.getAmount().toString() : "");
            datePicker.setValue(expenseToEdit.getDate());
            descriptionArea.setText(expenseToEdit.getDescription());
            locationField.setText(expenseToEdit.getLocation());
            paidCheckBox.setSelected(expenseToEdit.isPaid());

            // Set category
            if (expenseToEdit.getCategory() != null) {
                categoryComboBox.setValue(expenseToEdit.getCategory());
            }
        }
    }

    public void handleSave() {
        if (validateForm()) {
            try {
                updateExpenseFromForm();
                updatedExpense = expenseService.updateExpense(expenseToEdit);

                // Close dialog
                closeDialog();

                logger.info("Expense updated successfully: {}", updatedExpense.getId());

            } catch (Exception e) {
                logger.error("Failed to update expense", e);
                showError("Update Error", "Failed to update expense: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleCancel() {
        updatedExpense = null;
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

    private void updateExpenseFromForm() throws Exception {
        // Update basic properties
        expenseToEdit.setTitle(titleField.getText().trim());
        expenseToEdit.setAmount(new BigDecimal(amountField.getText().trim()));
        expenseToEdit.setDate(datePicker.getValue());
        expenseToEdit.setDescription(descriptionArea.getText());
        expenseToEdit.setLocation(locationField.getText());
        expenseToEdit.setPaid(paidCheckBox.isSelected());

        // Update category
        if (customCategoryCheckBox.isSelected()) {
            String customCategoryName = customCategoryField.getText().trim();
            Category customCategory = categoryService.getOrCreateCategory(customCategoryName, currentUser);
            expenseToEdit.setCategory(customCategory);
        } else {
            expenseToEdit.setCategory(categoryComboBox.getValue());
        }
    }

    private void clearErrorMessages() {
        titleErrorLabel.setText("");
        amountErrorLabel.setText("");
        categoryErrorLabel.setText("");
        dateErrorLabel.setText("");
    }

    private void closeDialog() {
        // Get the dialog pane and close it
        DialogPane dialogPane = (DialogPane) titleField.getScene().getRoot();
        if (dialogPane.getScene() != null && dialogPane.getScene().getWindow() != null) {
            dialogPane.getScene().getWindow().hide();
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
    public Expense getUpdatedExpense() {
        return updatedExpense;
    }

    public void setCurrentUser(User currentUser) {
        this.currentUser = currentUser;
    }

    public void setExpenseToEdit(Expense expenseToEdit) {
        this.expenseToEdit = expenseToEdit;
        loadExpenseData();
    }

    public void setExpenseService(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    public void setCategoryService(CategoryService categoryService) {
        this.categoryService = categoryService;
    }
}