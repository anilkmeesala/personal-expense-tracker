package com.expensetracker.dao;

import com.expensetracker.dao.impl.ExpenseDAOImpl;
import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;
import com.expensetracker.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ExpenseDAOImpl.
 */
public class ExpenseDAOImplTest {

    @Mock
    private Connection connection;

    @Mock
    private PreparedStatement preparedStatement;

    @Mock
    private ResultSet resultSet;

    private ExpenseDAOImpl expenseDAO;
    private User testUser;
    private Category testCategory;
    private Expense testExpense;

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);

        // Create DAO instance
        expenseDAO = new ExpenseDAOImpl(connection);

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
        testExpense.setDate(LocalDate.of(2024, 9, 1));
        testExpense.setCategory(testCategory);
        testExpense.setUser(testUser);
        testExpense.setDescription("Test description");
        testExpense.setLocation("Test location");
        testExpense.setPaid(true);
    }

    @Test
    void testSaveExpense() throws Exception {
        // Arrange
        when(connection.prepareStatement(anyString(), anyInt())).thenReturn(preparedStatement);
        when(preparedStatement.executeUpdate()).thenReturn(1);
        when(preparedStatement.getGeneratedKeys()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getLong(1)).thenReturn(1L);

        // Act
        Expense result = expenseDAO.save(testExpense);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(preparedStatement, times(1)).executeUpdate();
        verify(connection, times(1)).prepareStatement(anyString(), anyInt());
    }

    @Test
    void testFindById() throws Exception {
        // Arrange
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);
        setupResultSetForExpense();

        // Act
        Expense result = expenseDAO.findById(1L);

        // Assert
        assertNotNull(result);
        assertEquals("Test Expense", result.getTitle());
        assertEquals(new BigDecimal("25.50"), result.getAmount());
        verify(preparedStatement, times(1)).executeQuery();
    }

    @Test
    void testFindByIdNotFound() throws Exception {
        // Arrange
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(false);

        // Act
        Expense result = expenseDAO.findById(999L);

        // Assert
        assertNull(result);
    }

    @Test
    void testFindAllByUser() throws Exception {
        // Arrange
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true, false);
        setupResultSetForExpense();

        // Act
        List<Expense> result = expenseDAO.findAllByUser(testUser);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Test Expense", result.get(0).getTitle());
        verify(preparedStatement, times(1)).executeQuery();
    }

    @Test
    void testFindByUserAndDateRange() throws Exception {
        // Arrange
        LocalDate startDate = LocalDate.of(2024, 9, 1);
        LocalDate endDate = LocalDate.of(2024, 9, 30);

        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true, false);
        setupResultSetForExpense();

        // Act
        List<Expense> result = expenseDAO.findByUserAndDateRange(testUser, startDate, endDate);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(preparedStatement, times(1)).executeQuery();
    }

    @Test
    void testFindByUserAndCategory() throws Exception {
        // Arrange
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true, false);
        setupResultSetForExpense();

        // Act
        List<Expense> result = expenseDAO.findByUserAndCategory(testUser, 1L);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(preparedStatement, times(1)).executeQuery();
    }

    @Test
    void testUpdateExpense() throws Exception {
        // Arrange
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeUpdate()).thenReturn(1);

        // Act
        Expense result = expenseDAO.update(testExpense);

        // Assert
        assertNotNull(result);
        assertEquals(testExpense, result);
        verify(preparedStatement, times(1)).executeUpdate();
    }

    @Test
    void testDeleteExpense() throws Exception {
        // Arrange
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeUpdate()).thenReturn(1);

        // Act
        expenseDAO.deleteById(1L);

        // Assert
        verify(preparedStatement, times(1)).executeUpdate();
    }

    @Test
    void testSearchExpenses() throws Exception {
        // Arrange
        String query = "test";
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true, false);
        setupResultSetForExpense();

        // Act
        List<Expense> result = expenseDAO.search(testUser, query);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(preparedStatement, times(1)).executeQuery();
    }

    @Test
    void testGetTotalAmount() throws Exception {
        // Arrange
        LocalDate startDate = LocalDate.of(2024, 9, 1);
        LocalDate endDate = LocalDate.of(2024, 9, 30);

        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getDouble("total")).thenReturn(25.50);

        // Act
        double result = expenseDAO.getTotalAmount(testUser, startDate, endDate);

        // Assert
        assertEquals(25.50, result, 0.01);
        verify(preparedStatement, times(1)).executeQuery();
    }

    @Test
    void testGetExpensesByCategoryAnalytics() throws Exception {
        // Arrange
        LocalDate startDate = LocalDate.of(2024, 9, 1);
        LocalDate endDate = LocalDate.of(2024, 9, 30);

        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getString("category_name")).thenReturn("Food");
        when(resultSet.getDouble("total")).thenReturn(25.50);

        // Act
        java.util.Map<String, Double> result = expenseDAO.getExpensesByCategory(testUser, startDate, endDate);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(25.50, result.get("Food"), 0.01);
        verify(preparedStatement, times(1)).executeQuery();
    }

    @Test
    void testGetMonthlyTotals() throws Exception {
        // Arrange
        int year = 2024;
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getInt("month")).thenReturn(9);
        when(resultSet.getDouble("total")).thenReturn(25.50);

        // Act
        java.util.Map<Integer, Double> result = expenseDAO.getMonthlyTotals(testUser, year);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(25.50, result.get(9), 0.01);
        verify(preparedStatement, times(1)).executeQuery();
    }

    @Test
    void testGetYearlyTotals() throws Exception {
        // Arrange
        int startYear = 2023;
        int endYear = 2024;
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getInt("year")).thenReturn(2024);
        when(resultSet.getDouble("total")).thenReturn(300.00);

        // Act
        java.util.Map<Integer, Double> result = expenseDAO.getYearlyTotals(testUser, startYear, endYear);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(300.00, result.get(2024), 0.01);
        verify(preparedStatement, times(1)).executeQuery();
    }

    @Test
    void testSQLExceptionHandling() throws Exception {
        // Arrange
        when(connection.prepareStatement(anyString())).thenThrow(new java.sql.SQLException("Database error"));

        // Act & Assert
        assertThrows(Exception.class, () -> {
            expenseDAO.findAllByUser(testUser);
        });
    }

    private void setupResultSetForExpense() throws Exception {
        when(resultSet.getLong("id")).thenReturn(1L);
        when(resultSet.getString("title")).thenReturn("Test Expense");
        when(resultSet.getBigDecimal("amount")).thenReturn(new BigDecimal("25.50"));
        when(resultSet.getString("date")).thenReturn("2024-09-01");
        when(resultSet.getString("description")).thenReturn("Test description");
        when(resultSet.getString("location")).thenReturn("Test location");
        when(resultSet.getBoolean("paid")).thenReturn(true);
        when(resultSet.getString("created_at")).thenReturn("2024-09-01");
        when(resultSet.getString("category_name")).thenReturn("Food");
        when(resultSet.getLong("category_id")).thenReturn(1L);
    }
}