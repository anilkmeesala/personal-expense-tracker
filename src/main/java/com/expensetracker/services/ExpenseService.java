package com.expensetracker.services;

import com.expensetracker.dao.ExpenseDAO;
import com.expensetracker.dao.impl.ExpenseDAOImpl;
import com.expensetracker.model.Expense;
import com.expensetracker.model.User;
import com.expensetracker.utils.DatabaseManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Service class for expense operations.
 */
public class ExpenseService {

    private static final Logger logger = LoggerFactory.getLogger(ExpenseService.class);

    private final ExpenseDAO expenseDAO;

    public ExpenseService() {
        this.expenseDAO = new ExpenseDAOImpl(DatabaseManager.getInstance().getConnection());
    }

    /**
     * Add a new expense.
     */
    public Expense addExpense(Expense expense) throws Exception {
        validateExpense(expense);
        Expense savedExpense = expenseDAO.save(expense);
        logger.info("Expense added successfully: {}", savedExpense.getId());
        return savedExpense;
    }

    /**
     * Update an existing expense.
     */
    public Expense updateExpense(Expense expense) throws Exception {
        validateExpense(expense);
        if (expense.getId() == null) {
            throw new IllegalArgumentException("Expense ID cannot be null for update");
        }
        Expense updatedExpense = expenseDAO.update(expense);
        logger.info("Expense updated successfully: {}", updatedExpense.getId());
        return updatedExpense;
    }

    /**
     * Delete an expense by ID.
     */
    public void deleteExpense(Long id) throws Exception {
        expenseDAO.deleteById(id);
        logger.info("Expense deleted successfully: {}", id);
    }

    /**
     * Get expense by ID.
     */
    public Expense getExpenseById(Long id) throws Exception {
        return expenseDAO.findById(id);
    }

    /**
     * Get all expenses for a user.
     */
    public List<Expense> getAllExpenses(User user) throws Exception {
        return expenseDAO.findAllByUser(user);
    }

    /**
     * Get expenses by date range.
     */
    public List<Expense> getExpensesByDateRange(User user, LocalDate startDate, LocalDate endDate) throws Exception {
        return expenseDAO.findByUserAndDateRange(user, startDate, endDate);
    }

    /**
     * Search expenses.
     */
    public List<Expense> searchExpenses(User user, String query) throws Exception {
        return expenseDAO.search(user, query);
    }

    /**
     * Get total amount for date range.
     */
    public double getTotalAmount(User user, LocalDate startDate, LocalDate endDate) throws Exception {
        return expenseDAO.getTotalAmount(user, startDate, endDate);
    }

    /**
     * Get expenses by category.
     */
    public List<Expense> getExpensesByCategory(User user, Long categoryId) throws Exception {
        return expenseDAO.findByUserAndCategory(user, categoryId);
    }

    /**
     * Get expenses grouped by category.
     * @param user the user
     * @param startDate start date
     * @param endDate end date
     * @return map of category name to total amount
     * @throws Exception if database operation fails
     */
    public java.util.Map<String, Double> getExpensesByCategory(User user, LocalDate startDate, LocalDate endDate) throws Exception {
        return expenseDAO.getExpensesByCategory(user, startDate, endDate);
    }

    /**
     * Get monthly expense totals for a year.
     * @param user the user
     * @param year the year
     * @return map of month (1-12) to total amount
     * @throws Exception if database operation fails
     */
    public java.util.Map<Integer, Double> getMonthlyTotals(User user, int year) throws Exception {
        return expenseDAO.getMonthlyTotals(user, year);
    }

    /**
     * Get yearly expense totals for a range of years.
     * @param user the user
     * @param startYear start year
     * @param endYear end year
     * @return map of year to total amount
     * @throws Exception if database operation fails
     */
    public java.util.Map<Integer, Double> getYearlyTotals(User user, int startYear, int endYear) throws Exception {
        return expenseDAO.getYearlyTotals(user, startYear, endYear);
    }

    private void validateExpense(Expense expense) {
        if (expense == null) {
            throw new IllegalArgumentException("Expense cannot be null");
        }
        if (expense.getTitle() == null || expense.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Expense title cannot be empty");
        }
        if (expense.getAmount() == null || expense.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Expense amount must be positive");
        }
        if (expense.getDate() == null) {
            throw new IllegalArgumentException("Expense date cannot be null");
        }
        if (expense.getUser() == null) {
            throw new IllegalArgumentException("Expense user cannot be null");
        }
        // Check if date is not in future (with reasonable limit)
        if (expense.getDate().isAfter(LocalDate.now().plusDays(1))) {
            throw new IllegalArgumentException("Expense date cannot be in the future");
        }
    }
}