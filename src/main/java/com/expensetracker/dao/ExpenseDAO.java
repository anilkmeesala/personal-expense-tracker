package com.expensetracker.dao;

import com.expensetracker.model.Expense;
import com.expensetracker.model.User;
import java.time.LocalDate;
import java.util.List;

/**
 * Data Access Object interface for Expense operations.
 */
public interface ExpenseDAO {

    /**
     * Save a new expense.
     * @param expense the expense to save
     * @return the saved expense with generated ID
     * @throws Exception if database operation fails
     */
    Expense save(Expense expense) throws Exception;

    /**
     * Find expense by ID.
     * @param id the expense ID
     * @return the expense or null if not found
     * @throws Exception if database operation fails
     */
    Expense findById(Long id) throws Exception;

    /**
     * Find all expenses for a user.
     * @param user the user
     * @return list of expenses
     * @throws Exception if database operation fails
     */
    List<Expense> findAllByUser(User user) throws Exception;

    /**
     * Find expenses by user and date range.
     * @param user the user
     * @param startDate start date (inclusive)
     * @param endDate end date (inclusive)
     * @return list of expenses
     * @throws Exception if database operation fails
     */
    List<Expense> findByUserAndDateRange(User user, LocalDate startDate, LocalDate endDate) throws Exception;

    /**
     * Find expenses by user and category.
     * @param user the user
     * @param categoryId the category ID
     * @return list of expenses
     * @throws Exception if database operation fails
     */
    List<Expense> findByUserAndCategory(User user, Long categoryId) throws Exception;

    /**
     * Update an existing expense.
     * @param expense the expense to update
     * @return the updated expense
     * @throws Exception if database operation fails
     */
    Expense update(Expense expense) throws Exception;

    /**
     * Delete expense by ID.
     * @param id the expense ID
     * @throws Exception if database operation fails
     */
    void deleteById(Long id) throws Exception;

    /**
     * Search expenses by title, description, or location.
     * @param user the user
     * @param query the search query
     * @return list of matching expenses
     * @throws Exception if database operation fails
     */
    List<Expense> search(User user, String query) throws Exception;

    /**
     * Get total amount of expenses for a user in a date range.
     * @param user the user
     * @param startDate start date
     * @param endDate end date
     * @return total amount
     * @throws Exception if database operation fails
     */
    double getTotalAmount(User user, LocalDate startDate, LocalDate endDate) throws Exception;

    /**
     * Get expenses grouped by category for analytics.
     * @param user the user
     * @param startDate start date
     * @param endDate end date
     * @return map of category name to total amount
     * @throws Exception if database operation fails
     */
    java.util.Map<String, Double> getExpensesByCategory(User user, LocalDate startDate, LocalDate endDate) throws Exception;

    /**
     * Get monthly expense totals for a year.
     * @param user the user
     * @param year the year
     * @return map of month (1-12) to total amount
     * @throws Exception if database operation fails
     */
    java.util.Map<Integer, Double> getMonthlyTotals(User user, int year) throws Exception;

    /**
     * Get yearly expense totals for multiple years.
     * @param user the user
     * @param startYear start year
     * @param endYear end year
     * @return map of year to total amount
     * @throws Exception if database operation fails
     */
    java.util.Map<Integer, Double> getYearlyTotals(User user, int startYear, int endYear) throws Exception;
}