package com.expensetracker.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Budget model representing a spending budget for a category and time period.
 */
public class Budget {

    private Long id;
    private String name;
    private BigDecimal amount;
    private Category category;
    private LocalDate startDate;
    private LocalDate endDate;
    private User user;
    private String period; // "monthly", "yearly", "custom"
    private boolean active;

    // Constructors
    public Budget() {
        this.active = true;
    }

    public Budget(String name, BigDecimal amount, Category category, User user) {
        this.name = name;
        this.amount = amount;
        this.category = category;
        this.user = user;
        this.active = true;
        this.period = "monthly";
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = period;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return "Budget{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", amount=" + amount +
                ", category=" + (category != null ? category.getName() : "null") +
                ", period='" + period + '\'' +
                ", active=" + active +
                '}';
    }
}