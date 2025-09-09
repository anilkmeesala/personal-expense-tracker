package com.expensetracker.dao;

import com.expensetracker.model.Budget;
import com.expensetracker.model.Category;
import com.expensetracker.model.User;

import java.time.LocalDate;
import java.util.List;

/**
 * Data Access Object interface for Budget operations.
 */
public interface BudgetDAO {

    /**
     * Save a new budget to the database.
     */
    Budget save(Budget budget) throws Exception;

    /**
     * Find a budget by its ID.
     */
    Budget findById(Long id) throws Exception;

    /**
     * Find all budgets for a specific user.
     */
    List<Budget> findAllByUser(User user) throws Exception;

    /**
     * Find active budgets for a specific user.
     */
    List<Budget> findActiveByUser(User user) throws Exception;

    /**
     * Find budgets for a user within a date range.
     */
    List<Budget> findByUserAndDateRange(User user, LocalDate startDate, LocalDate endDate) throws Exception;

    /**
     * Find budgets for a user and category.
     */
    List<Budget> findByUserAndCategory(User user, Long categoryId) throws Exception;

    /**
     * Update an existing budget.
     */
    Budget update(Budget budget) throws Exception;

    /**
     * Delete a budget by its ID.
     */
    void deleteById(Long id) throws Exception;

    /**
     * Get total budget amount for a user within a date range.
     */
    double getTotalBudgetAmount(User user, LocalDate startDate, LocalDate endDate) throws Exception;

    /**
     * Get budget utilization percentage for a specific budget.
     */
    double getBudgetUtilization(Budget budget, LocalDate startDate, LocalDate endDate) throws Exception;

    /**
     * Check if a user has exceeded their budget for a category.
     */
    boolean isBudgetExceeded(User user, Category category, LocalDate startDate, LocalDate endDate) throws Exception;
}