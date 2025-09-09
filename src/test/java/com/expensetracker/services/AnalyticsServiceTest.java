package com.expensetracker.services;

import com.expensetracker.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AnalyticsService.
 */
public class AnalyticsServiceTest {

    @Mock
    private AnalyticsService analyticsService;

    @Mock
    private ExpenseService expenseService;

    private User testUser;

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);

        // Create test user
        testUser = new User("testuser", "password", "test@example.com");
        testUser.setId(1L);

        // Create analytics service and inject mocked expense service
        analyticsService = new AnalyticsService();
        injectExpenseService(analyticsService, expenseService);
    }

    private void injectExpenseService(AnalyticsService service, ExpenseService mockExpenseService) throws Exception {
        java.lang.reflect.Field field = AnalyticsService.class.getDeclaredField("expenseService");
        field.setAccessible(true);
        field.set(service, mockExpenseService);
    }

    @Test
    void testGetCategoryTotals() throws Exception {
        // Arrange
        LocalDate startDate = LocalDate.now().minusDays(30);
        LocalDate endDate = LocalDate.now();
        Map<String, Double> expectedData = Map.of(
            "Food", 150.50,
            "Transport", 75.25,
            "Entertainment", 50.00
        );

        when(expenseService.getExpensesByCategory(testUser, startDate, endDate))
            .thenReturn(expectedData);

        // Act
        Map<String, Double> result = analyticsService.getCategoryTotals(testUser, startDate, endDate);

        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals(150.50, result.get("Food"), 0.01);
        assertEquals(75.25, result.get("Transport"), 0.01);
        assertEquals(50.00, result.get("Entertainment"), 0.01);
    }

    @Test
    void testGetMonthlyTotals() throws Exception {
        // Arrange
        int year = 2024;
        Map<Integer, Double> expectedData = Map.of(
            1, 500.00,  // January
            2, 450.00,  // February
            3, 600.00   // March
        );

        when(expenseService.getMonthlyTotals(testUser, year))
            .thenReturn(expectedData);

        // Act
        Map<Integer, Double> result = analyticsService.getMonthlyTotals(testUser, year);

        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals(500.00, result.get(1), 0.01);
        assertEquals(450.00, result.get(2), 0.01);
        assertEquals(600.00, result.get(3), 0.01);
    }

    @Test
    void testGetYearlyTotals() throws Exception {
        // Arrange
        int startYear = 2022;
        int endYear = 2024;
        Map<Integer, Double> expectedData = Map.of(
            2022, 5000.00,
            2023, 5500.00,
            2024, 6000.00
        );

        when(expenseService.getYearlyTotals(testUser, startYear, endYear))
            .thenReturn(expectedData);

        // Act
        Map<Integer, Double> result = analyticsService.getYearlyTotals(testUser, startYear, endYear);

        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals(5000.00, result.get(2022), 0.01);
        assertEquals(5500.00, result.get(2023), 0.01);
        assertEquals(6000.00, result.get(2024), 0.01);
    }

    @Test
    void testGetCurrentYearMonthlyTotals() throws Exception {
        // Arrange
        int currentYear = LocalDate.now().getYear();
        Map<Integer, Double> expectedData = Map.of(
            1, 300.00,
            2, 250.00,
            3, 400.00
        );

        when(expenseService.getMonthlyTotals(testUser, currentYear))
            .thenReturn(expectedData);

        // Act
        Map<Integer, Double> result = analyticsService.getCurrentYearMonthlyTotals(testUser);

        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());
        verify(expenseService, times(1)).getMonthlyTotals(testUser, currentYear);
    }

    @Test
    void testGetLast5YearsTotals() throws Exception {
        // Arrange
        int currentYear = LocalDate.now().getYear();
        int startYear = currentYear - 4;
        Map<Integer, Double> expectedData = Map.of(
            startYear, 4000.00,
            startYear + 1, 4500.00,
            startYear + 2, 5000.00,
            startYear + 3, 5500.00,
            currentYear, 6000.00
        );

        when(expenseService.getYearlyTotals(testUser, startYear, currentYear))
            .thenReturn(expectedData);

        // Act
        Map<Integer, Double> result = analyticsService.getLast5YearsTotals(testUser);

        // Assert
        assertNotNull(result);
        assertEquals(5, result.size());
        verify(expenseService, times(1)).getYearlyTotals(testUser, startYear, currentYear);
    }

    @Test
    void testEmptyDataHandling() throws Exception {
        // Arrange
        LocalDate startDate = LocalDate.now().minusDays(30);
        LocalDate endDate = LocalDate.now();
        Map<String, Double> emptyData = Map.of();

        when(expenseService.getExpensesByCategory(testUser, startDate, endDate))
            .thenReturn(emptyData);

        // Act
        Map<String, Double> result = analyticsService.getCategoryTotals(testUser, startDate, endDate);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testSingleCategoryData() throws Exception {
        // Arrange
        LocalDate startDate = LocalDate.now().minusDays(30);
        LocalDate endDate = LocalDate.now();
        Map<String, Double> singleCategoryData = Map.of("Food", 100.00);

        when(expenseService.getExpensesByCategory(testUser, startDate, endDate))
            .thenReturn(singleCategoryData);

        // Act
        Map<String, Double> result = analyticsService.getCategoryTotals(testUser, startDate, endDate);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(100.00, result.get("Food"), 0.01);
    }

    @Test
    void testMonthlyTotalsWithMissingMonths() throws Exception {
        // Arrange
        int year = 2024;
        Map<Integer, Double> partialData = Map.of(
            1, 500.00,  // January
            6, 300.00,  // June
            12, 400.00  // December
        );

        when(expenseService.getMonthlyTotals(testUser, year))
            .thenReturn(partialData);

        // Act
        Map<Integer, Double> result = analyticsService.getMonthlyTotals(testUser, year);

        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals(500.00, result.get(1), 0.01);
        assertEquals(300.00, result.get(6), 0.01);
        assertEquals(400.00, result.get(12), 0.01);
    }

    @Test
    void testExceptionHandling() throws Exception {
        // Arrange
        LocalDate startDate = LocalDate.now().minusDays(30);
        LocalDate endDate = LocalDate.now();

        when(expenseService.getExpensesByCategory(testUser, startDate, endDate))
            .thenThrow(new RuntimeException("Database error"));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            analyticsService.getCategoryTotals(testUser, startDate, endDate);
        });
    }
}