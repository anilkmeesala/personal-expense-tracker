package com.expensetracker.services;

import com.expensetracker.dao.ExpenseDAO;
import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;
import com.expensetracker.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ExpenseService.
 */
public class ExpenseServiceTest {

    @Mock
    private ExpenseDAO expenseDAO;

    private ExpenseService expenseService;
    private User testUser;
    private Category testCategory;
    private Expense testExpense;

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);

        // Create test data
        testUser = new User("testuser", "password", "test@example.com");
        testUser.setId(1L);

        testCategory = new Category();
        testCategory.setId(1L);
        testCategory.setName("Food");

        testExpense = new Expense();
        testExpense.setId(1L);
        testExpense.setTitle("Test Expense");
        testExpense.setAmount(new BigDecimal("25.50"));
        testExpense.setDate(LocalDate.now());
        testExpense.setCategory(testCategory);
        testExpense.setUser(testUser);
        testExpense.setDescription("Test description");
        testExpense.setLocation("Test location");
        testExpense.setPaid(true);

        // Create ExpenseService and inject mocked DAO
        expenseService = new ExpenseService();
        injectExpenseDAO(expenseService, expenseDAO);
    }

    private void injectExpenseDAO(ExpenseService service, ExpenseDAO mockDAO) throws Exception {
        java.lang.reflect.Field field = ExpenseService.class.getDeclaredField("expenseDAO");
        field.setAccessible(true);
        field.set(service, mockDAO);
    }

    @Test
    void testAddExpense() throws Exception {
        // Arrange
        when(expenseDAO.save(any(Expense.class))).thenReturn(testExpense);

        // Act
        Expense result = expenseService.addExpense(testExpense);

        // Assert
        assertNotNull(result);
        assertEquals("Test Expense", result.getTitle());
        assertEquals(new BigDecimal("25.50"), result.getAmount());
        verify(expenseDAO, times(1)).save(any(Expense.class));
    }

    @Test
    void testUpdateExpense() throws Exception {
        // Arrange
        testExpense.setTitle("Updated Expense");
        when(expenseDAO.update(any(Expense.class))).thenReturn(testExpense);

        // Act
        Expense result = expenseService.updateExpense(testExpense);

        // Assert
        assertNotNull(result);
        assertEquals("Updated Expense", result.getTitle());
        verify(expenseDAO, times(1)).update(any(Expense.class));
    }

    @Test
    void testDeleteExpense() throws Exception {
        // Arrange
        doNothing().when(expenseDAO).deleteById(1L);

        // Act
        expenseService.deleteExpense(1L);

        // Assert
        verify(expenseDAO, times(1)).deleteById(1L);
    }

    @Test
    void testGetAllExpenses() throws Exception {
        // Arrange
        List<Expense> expenses = Arrays.asList(testExpense);
        when(expenseDAO.findAllByUser(testUser)).thenReturn(expenses);

        // Act
        List<Expense> result = expenseService.getAllExpenses(testUser);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Test Expense", result.get(0).getTitle());
        verify(expenseDAO, times(1)).findAllByUser(testUser);
    }

    @Test
    void testGetExpensesByDateRange() throws Exception {
        // Arrange
        LocalDate startDate = LocalDate.now().minusDays(7);
        LocalDate endDate = LocalDate.now();
        List<Expense> expenses = Arrays.asList(testExpense);
        when(expenseDAO.findByUserAndDateRange(testUser, startDate, endDate)).thenReturn(expenses);

        // Act
        List<Expense> result = expenseService.getExpensesByDateRange(testUser, startDate, endDate);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(expenseDAO, times(1)).findByUserAndDateRange(testUser, startDate, endDate);
    }

    @Test
    void testGetExpensesByCategory() throws Exception {
        // Arrange
        List<Expense> expenses = Arrays.asList(testExpense);
        when(expenseDAO.findByUserAndCategory(testUser, 1L)).thenReturn(expenses);

        // Act
        List<Expense> result = expenseService.getExpensesByCategory(testUser, 1L);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(expenseDAO, times(1)).findByUserAndCategory(testUser, 1L);
    }

    @Test
    void testSearchExpenses() throws Exception {
        // Arrange
        String query = "test";
        List<Expense> expenses = Arrays.asList(testExpense);
        when(expenseDAO.search(testUser, query)).thenReturn(expenses);

        // Act
        List<Expense> result = expenseService.searchExpenses(testUser, query);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(expenseDAO, times(1)).search(testUser, query);
    }

    @Test
    void testGetTotalAmount() throws Exception {
        // Arrange
        LocalDate startDate = LocalDate.now().minusDays(7);
        LocalDate endDate = LocalDate.now();
        double expectedTotal = 25.50;
        when(expenseDAO.getTotalAmount(testUser, startDate, endDate)).thenReturn(expectedTotal);

        // Act
        double result = expenseService.getTotalAmount(testUser, startDate, endDate);

        // Assert
        assertEquals(expectedTotal, result, 0.01);
        verify(expenseDAO, times(1)).getTotalAmount(testUser, startDate, endDate);
    }

    @Test
    void testGetExpensesByCategoryAnalytics() throws Exception {
        // Arrange
        LocalDate startDate = LocalDate.now().minusDays(30);
        LocalDate endDate = LocalDate.now();
        java.util.Map<String, Double> expectedData = java.util.Map.of("Food", 25.50);
        when(expenseDAO.getExpensesByCategory(testUser, startDate, endDate)).thenReturn(expectedData);

        // Act
        java.util.Map<String, Double> result = expenseService.getExpensesByCategory(testUser, startDate, endDate);

        // Assert
        assertNotNull(result);
        assertTrue(result.containsKey("Food"));
        assertEquals(25.50, result.get("Food"), 0.01);
        verify(expenseDAO, times(1)).getExpensesByCategory(testUser, startDate, endDate);
    }

    @Test
    void testValidation() {
        // Test invalid expense creation
        Expense invalidExpense = new Expense();
        invalidExpense.setTitle(""); // Empty title
        invalidExpense.setAmount(new BigDecimal("-10.00")); // Negative amount
        invalidExpense.setDate(null); // Null date
        invalidExpense.setUser(testUser);

        // The service should throw exceptions for invalid data
        assertThrows(IllegalArgumentException.class, () -> {
            expenseService.addExpense(invalidExpense);
        });
    }
}