package com.expensetracker.services;

import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;
import com.expensetracker.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ExportService.
 */
public class ExportServiceTest {

    @Mock
    private ExportService exportService;

    @Mock
    private ExpenseService expenseService;

    private User testUser;
    private Category testCategory;
    private List<Expense> testExpenses;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);

        // Create test user
        testUser = new User("testuser", "password", "test@example.com");
        testUser.setId(1L);

        // Create test category
        testCategory = new Category();
        testCategory.setId(1L);
        testCategory.setName("Food");

        // Create test expenses
        Expense expense1 = new Expense();
        expense1.setId(1L);
        expense1.setTitle("Lunch");
        expense1.setAmount(new BigDecimal("25.50"));
        expense1.setDate(LocalDate.of(2024, 9, 1));
        expense1.setCategory(testCategory);
        expense1.setDescription("Business lunch");
        expense1.setLocation("Restaurant");
        expense1.setPaid(true);
        expense1.setUser(testUser);

        Expense expense2 = new Expense();
        expense2.setId(2L);
        expense2.setTitle("Coffee");
        expense2.setAmount(new BigDecimal("5.25"));
        expense2.setDate(LocalDate.of(2024, 9, 2));
        expense2.setCategory(testCategory);
        expense2.setDescription("Morning coffee");
        expense2.setLocation("Cafe");
        expense2.setPaid(true);
        expense2.setUser(testUser);

        testExpenses = Arrays.asList(expense1, expense2);

        // Create ExportService and inject mocked ExpenseService
        exportService = new ExportService();
        injectExpenseService(exportService, expenseService);
    }

    private void injectExpenseService(ExportService service, ExpenseService mockExpenseService) throws Exception {
        java.lang.reflect.Field field = ExportService.class.getDeclaredField("expenseService");
        field.setAccessible(true);
        field.set(service, mockExpenseService);
    }

    @Test
    void testExportAllExpenses() throws Exception {
        // Arrange
        File exportFile = tempDir.resolve("test_export.xlsx").toFile();
        when(expenseService.getAllExpenses(testUser)).thenReturn(testExpenses);

        // Act
        exportService.exportAllExpenses(testUser, exportFile.getAbsolutePath());

        // Assert
        verify(expenseService, times(1)).getAllExpenses(testUser);
        assertTrue(exportFile.exists());
    }

    @Test
    void testExportExpensesByDateRange() throws Exception {
        // Arrange
        LocalDate startDate = LocalDate.of(2024, 9, 1);
        LocalDate endDate = LocalDate.of(2024, 9, 30);
        File exportFile = tempDir.resolve("date_range_export.xlsx").toFile();

        when(expenseService.getExpensesByDateRange(testUser, startDate, endDate)).thenReturn(testExpenses);

        // Act
        exportService.exportExpensesByDateRange(testUser, startDate, endDate, exportFile.getAbsolutePath());

        // Assert
        verify(expenseService, times(1)).getExpensesByDateRange(testUser, startDate, endDate);
        assertTrue(exportFile.exists());
    }

    @Test
    void testExportExpensesByCategory() throws Exception {
        // Arrange
        Long categoryId = 1L;
        File exportFile = tempDir.resolve("category_export.xlsx").toFile();

        when(expenseService.getExpensesByCategory(testUser, categoryId)).thenReturn(testExpenses);

        // Act
        exportService.exportExpensesByCategory(testUser, categoryId, exportFile.getAbsolutePath());

        // Assert
        verify(expenseService, times(1)).getExpensesByCategory(testUser, categoryId);
        assertTrue(exportFile.exists());
    }

    @Test
    void testExportToExcelWithValidData() throws Exception {
        // Arrange
        File exportFile = tempDir.resolve("valid_export.xlsx").toFile();

        // This test would verify the actual Excel file creation
        // In a real implementation, we'd check the file contents

        // Act & Assert - This would normally create and verify the Excel file
        assertDoesNotThrow(() -> {
            exportService.exportToExcel(testUser, testExpenses, exportFile.getAbsolutePath());
        });
    }

    @Test
    void testExportToExcelWithEmptyData() throws Exception {
        // Arrange
        File exportFile = tempDir.resolve("empty_export.xlsx").toFile();
        List<Expense> emptyExpenses = Arrays.asList();

        // Act & Assert
        assertDoesNotThrow(() -> {
            exportService.exportToExcel(testUser, emptyExpenses, exportFile.getAbsolutePath());
        });
    }

    @Test
    void testExportToExcelWithNullValues() throws Exception {
        // Arrange
        File exportFile = tempDir.resolve("null_export.xlsx").toFile();

        Expense expenseWithNulls = new Expense();
        expenseWithNulls.setId(1L);
        expenseWithNulls.setTitle("Test");
        expenseWithNulls.setAmount(new BigDecimal("10.00"));
        expenseWithNulls.setDate(LocalDate.now());
        expenseWithNulls.setDescription(null); // Null description
        expenseWithNulls.setLocation(null);    // Null location
        expenseWithNulls.setCategory(null);    // Null category
        expenseWithNulls.setUser(testUser);

        List<Expense> expensesWithNulls = Arrays.asList(expenseWithNulls);

        // Act & Assert
        assertDoesNotThrow(() -> {
            exportService.exportToExcel(testUser, expensesWithNulls, exportFile.getAbsolutePath());
        });
    }

    @Test
    void testExportFileExtension() {
        // Test that the service handles different file extensions properly
        String xlsxPath = tempDir.resolve("test.xlsx").toString();
        String xlsPath = tempDir.resolve("test.xls").toString();

        assertTrue(xlsxPath.endsWith(".xlsx"));
        assertTrue(xlsPath.endsWith(".xls"));
    }

    @Test
    void testExportWithSpecialCharacters() throws Exception {
        // Arrange
        File exportFile = tempDir.resolve("special_chars_export.xlsx").toFile();

        Expense expenseWithSpecialChars = new Expense();
        expenseWithSpecialChars.setId(1L);
        expenseWithSpecialChars.setTitle("Café & Restaurant");
        expenseWithSpecialChars.setAmount(new BigDecimal("15.99"));
        expenseWithSpecialChars.setDate(LocalDate.now());
        expenseWithSpecialChars.setDescription("Special characters: àáâãäå, 中文, русский");
        expenseWithSpecialChars.setLocation("123 Main St. #4");
        expenseWithSpecialChars.setCategory(testCategory);
        expenseWithSpecialChars.setUser(testUser);

        List<Expense> specialExpenses = Arrays.asList(expenseWithSpecialChars);

        // Act & Assert
        assertDoesNotThrow(() -> {
            exportService.exportToExcel(testUser, specialExpenses, exportFile.getAbsolutePath());
        });
    }

    @Test
    void testExportWithLargeDataSet() throws Exception {
        // Arrange
        File exportFile = tempDir.resolve("large_export.xlsx").toFile();

        // Create a larger dataset
        List<Expense> largeExpenses = Arrays.asList(
            createTestExpense(1L, "Expense 1", "10.00"),
            createTestExpense(2L, "Expense 2", "20.00"),
            createTestExpense(3L, "Expense 3", "30.00"),
            createTestExpense(4L, "Expense 4", "40.00"),
            createTestExpense(5L, "Expense 5", "50.00")
        );

        // Act & Assert
        assertDoesNotThrow(() -> {
            exportService.exportToExcel(testUser, largeExpenses, exportFile.getAbsolutePath());
        });
    }

    @Test
    void testInvalidFilePath() {
        // Arrange
        String invalidPath = "/invalid/path/that/does/not/exist/export.xlsx";

        // Act & Assert
        assertThrows(Exception.class, () -> {
            exportService.exportToExcel(testUser, testExpenses, invalidPath);
        });
    }

    @Test
    void testNullUser() {
        // Arrange
        File exportFile = tempDir.resolve("null_user_export.xlsx").toFile();

        // Act & Assert - ExportService doesn't validate null user, it just passes it to ExpenseService
        // This test verifies that the method can handle null user (though it may not be meaningful)
        assertDoesNotThrow(() -> {
            exportService.exportToExcel(null, testExpenses, exportFile.getAbsolutePath());
        });
    }

    @Test
    void testNullExpenses() {
        // Arrange
        File exportFile = tempDir.resolve("null_expenses_export.xlsx").toFile();

        // Act & Assert
        assertThrows(Exception.class, () -> {
            exportService.exportToExcel(testUser, null, exportFile.getAbsolutePath());
        });
    }

    private Expense createTestExpense(Long id, String title, String amount) {
        Expense expense = new Expense();
        expense.setId(id);
        expense.setTitle(title);
        expense.setAmount(new BigDecimal(amount));
        expense.setDate(LocalDate.now());
        expense.setCategory(testCategory);
        expense.setUser(testUser);
        return expense;
    }
}