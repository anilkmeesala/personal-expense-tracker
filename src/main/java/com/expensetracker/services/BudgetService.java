package com.expensetracker.services;

import com.expensetracker.dao.BudgetDAO;
import com.expensetracker.dao.impl.BudgetDAOImpl;
import com.expensetracker.model.Budget;
import com.expensetracker.model.Category;
import com.expensetracker.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Service class for budget management operations.
 */
public class BudgetService {

    private static final Logger logger = LoggerFactory.getLogger(BudgetService.class);

    private final BudgetDAO budgetDAO;
    private final ExpenseService expenseService;

    public BudgetService() {
        this.budgetDAO = new BudgetDAOImpl(null); // Connection will be set by DatabaseManager
        this.expenseService = new ExpenseService();
    }

    /**
     * Create a new budget.
     */
    public Budget createBudget(Budget budget) throws Exception {
        logger.info("Creating budget: {}", budget.getName());
        validateBudget(budget);
        return budgetDAO.save(budget);
    }

    /**
     * Update an existing budget.
     */
    public Budget updateBudget(Budget budget) throws Exception {
        logger.info("Updating budget: {}", budget.getId());
        validateBudget(budget);
        return budgetDAO.update(budget);
    }

    /**
     * Delete a budget by ID.
     */
    public void deleteBudget(Long budgetId) throws Exception {
        logger.info("Deleting budget: {}", budgetId);
        budgetDAO.deleteById(budgetId);
    }

    /**
     * Get budget by ID.
     */
    public Budget getBudgetById(Long budgetId) throws Exception {
        return budgetDAO.findById(budgetId);
    }

    /**
     * Get all budgets for a user.
     */
    public List<Budget> getAllBudgets(User user) throws Exception {
        return budgetDAO.findAllByUser(user);
    }

    /**
     * Get active budgets for a user.
     */
    public List<Budget> getActiveBudgets(User user) throws Exception {
        return budgetDAO.findActiveByUser(user);
    }

    /**
     * Get budgets for a user within a date range.
     */
    public List<Budget> getBudgetsByDateRange(User user, LocalDate startDate, LocalDate endDate) throws Exception {
        return budgetDAO.findByUserAndDateRange(user, startDate, endDate);
    }

    /**
     * Get budgets for a user and category.
     */
    public List<Budget> getBudgetsByCategory(User user, Long categoryId) throws Exception {
        return budgetDAO.findByUserAndCategory(user, categoryId);
    }

    /**
     * Get total budget amount for a user within a date range.
     */
    public double getTotalBudgetAmount(User user, LocalDate startDate, LocalDate endDate) throws Exception {
        return budgetDAO.getTotalBudgetAmount(user, startDate, endDate);
    }

    /**
     * Get budget utilization percentage for a specific budget.
     */
    public double getBudgetUtilization(Budget budget, LocalDate startDate, LocalDate endDate) throws Exception {
        return budgetDAO.getBudgetUtilization(budget, startDate, endDate);
    }

    /**
     * Check if a user has exceeded their budget for a category.
     */
    public boolean isBudgetExceeded(User user, Category category, LocalDate startDate, LocalDate endDate) throws Exception {
        return budgetDAO.isBudgetExceeded(user, category, startDate, endDate);
    }

    /**
     * Get budget status summary for a user.
     */
    public BudgetStatusSummary getBudgetStatusSummary(User user, LocalDate startDate, LocalDate endDate) throws Exception {
        List<Budget> activeBudgets = getActiveBudgets(user);
        BudgetStatusSummary summary = new BudgetStatusSummary();

        for (Budget budget : activeBudgets) {
            double utilization = getBudgetUtilization(budget, startDate, endDate);

            if (utilization >= 100) {
                summary.getExceededBudgets().add(budget);
            } else if (utilization >= 80) {
                summary.getWarningBudgets().add(budget);
            } else {
                summary.getGoodBudgets().add(budget);
            }

            summary.setTotalBudgeted(summary.getTotalBudgeted().add(budget.getAmount()));
        }

        // Calculate total spent
        double totalSpent = expenseService.getTotalAmount(user, startDate, endDate);
        summary.setTotalSpent(BigDecimal.valueOf(totalSpent));

        return summary;
    }

    /**
     * Create a monthly budget for a category.
     */
    public Budget createMonthlyBudget(String name, BigDecimal amount, Category category, User user) throws Exception {
        LocalDate now = LocalDate.now();
        LocalDate startDate = now.withDayOfMonth(1);
        LocalDate endDate = now.withDayOfMonth(now.lengthOfMonth());

        Budget budget = new Budget(name, amount, category, user);
        budget.setPeriod("monthly");
        budget.setStartDate(startDate);
        budget.setEndDate(endDate);

        return createBudget(budget);
    }

    /**
     * Create a yearly budget for a category.
     */
    public Budget createYearlyBudget(String name, BigDecimal amount, Category category, User user) throws Exception {
        LocalDate now = LocalDate.now();
        LocalDate startDate = now.withDayOfYear(1);
        LocalDate endDate = now.withDayOfYear(now.lengthOfYear());

        Budget budget = new Budget(name, amount, category, user);
        budget.setPeriod("yearly");
        budget.setStartDate(startDate);
        budget.setEndDate(endDate);

        return createBudget(budget);
    }

    /**
     * Validate budget data.
     */
    private void validateBudget(Budget budget) throws Exception {
        if (budget.getName() == null || budget.getName().trim().isEmpty()) {
            throw new Exception("Budget name is required");
        }

        if (budget.getAmount() == null || budget.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new Exception("Budget amount must be greater than zero");
        }

        if (budget.getUser() == null) {
            throw new Exception("Budget must be associated with a user");
        }

        if (budget.getPeriod() == null || budget.getPeriod().trim().isEmpty()) {
            budget.setPeriod("monthly");
        }

        // Validate date range for custom budgets
        if ("custom".equals(budget.getPeriod())) {
            if (budget.getStartDate() == null || budget.getEndDate() == null) {
                throw new Exception("Custom budgets must have start and end dates");
            }
            if (budget.getStartDate().isAfter(budget.getEndDate())) {
                throw new Exception("Budget start date cannot be after end date");
            }
        }
    }

    /**
     * Inner class for budget status summary.
     */
    public static class BudgetStatusSummary {
        private BigDecimal totalBudgeted = BigDecimal.ZERO;
        private BigDecimal totalSpent = BigDecimal.ZERO;
        private List<Budget> exceededBudgets = new java.util.ArrayList<>();
        private List<Budget> warningBudgets = new java.util.ArrayList<>();
        private List<Budget> goodBudgets = new java.util.ArrayList<>();

        public BigDecimal getTotalBudgeted() {
            return totalBudgeted;
        }

        public void setTotalBudgeted(BigDecimal totalBudgeted) {
            this.totalBudgeted = totalBudgeted;
        }

        public BigDecimal getTotalSpent() {
            return totalSpent;
        }

        public void setTotalSpent(BigDecimal totalSpent) {
            this.totalSpent = totalSpent;
        }

        public List<Budget> getExceededBudgets() {
            return exceededBudgets;
        }

        public void setExceededBudgets(List<Budget> exceededBudgets) {
            this.exceededBudgets = exceededBudgets;
        }

        public List<Budget> getWarningBudgets() {
            return warningBudgets;
        }

        public void setWarningBudgets(List<Budget> warningBudgets) {
            this.warningBudgets = warningBudgets;
        }

        public List<Budget> getGoodBudgets() {
            return goodBudgets;
        }

        public void setGoodBudgets(List<Budget> goodBudgets) {
            this.goodBudgets = goodBudgets;
        }

        public BigDecimal getRemainingBudget() {
            return totalBudgeted.subtract(totalSpent);
        }

        public double getOverallUtilization() {
            if (totalBudgeted.compareTo(BigDecimal.ZERO) == 0) {
                return 0;
            }
            return totalSpent.divide(totalBudgeted, 4, BigDecimal.ROUND_HALF_UP).doubleValue() * 100;
        }
    }
}