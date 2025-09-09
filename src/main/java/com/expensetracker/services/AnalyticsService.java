package com.expensetracker.services;

import com.expensetracker.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.Map;

/**
 * Service class for analytics operations.
 */
public class AnalyticsService {

    private static final Logger logger = LoggerFactory.getLogger(AnalyticsService.class);

    private final ExpenseService expenseService;

    public AnalyticsService() {
        this.expenseService = new ExpenseService();
    }

    /**
     * Get expense totals by category for a date range.
     * @param user the user
     * @param startDate start date
     * @param endDate end date
     * @return map of category name to total amount
     * @throws Exception if operation fails
     */
    public Map<String, Double> getCategoryTotals(User user, LocalDate startDate, LocalDate endDate) throws Exception {
        return expenseService.getExpensesByCategory(user, startDate, endDate);
    }

    /**
     * Get monthly expense totals for a year.
     * @param user the user
     * @param year the year
     * @return map of month (1-12) to total amount
     * @throws Exception if operation fails
     */
    public Map<Integer, Double> getMonthlyTotals(User user, int year) throws Exception {
        return expenseService.getMonthlyTotals(user, year);
    }

    /**
     * Get yearly expense totals for a range of years.
     * @param user the user
     * @param startYear start year
     * @param endYear end year
     * @return map of year to total amount
     * @throws Exception if operation fails
     */
    public Map<Integer, Double> getYearlyTotals(User user, int startYear, int endYear) throws Exception {
        return expenseService.getYearlyTotals(user, startYear, endYear);
    }

    /**
     * Get current year's monthly totals.
     * @param user the user
     * @return map of month (1-12) to total amount
     * @throws Exception if operation fails
     */
    public Map<Integer, Double> getCurrentYearMonthlyTotals(User user) throws Exception {
        int currentYear = LocalDate.now().getYear();
        return getMonthlyTotals(user, currentYear);
    }

    /**
     * Get last 5 years yearly totals.
     * @param user the user
     * @return map of year to total amount
     * @throws Exception if operation fails
     */
    public Map<Integer, Double> getLast5YearsTotals(User user) throws Exception {
        int currentYear = LocalDate.now().getYear();
        return getYearlyTotals(user, currentYear - 4, currentYear);
    }
}