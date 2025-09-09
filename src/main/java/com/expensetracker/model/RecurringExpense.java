package com.expensetracker.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Represents a recurring expense entry.
 */
public class RecurringExpense {
    private Long id;
    private String title;
    private BigDecimal amount;
    private Category category;
    private String frequency; // "weekly" or "monthly"
    private LocalDate nextDate;
    private User user;

    // Constructors
    public RecurringExpense() {}

    public RecurringExpense(String title, BigDecimal amount, Category category, String frequency, LocalDate nextDate, User user) {
        this.title = title;
        this.amount = amount;
        this.category = category;
        this.frequency = frequency;
        this.nextDate = nextDate;
        this.user = user;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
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

    public String getFrequency() {
        return frequency;
    }

    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }

    public LocalDate getNextDate() {
        return nextDate;
    }

    public void setNextDate(LocalDate nextDate) {
        this.nextDate = nextDate;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RecurringExpense that = (RecurringExpense) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "RecurringExpense{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", amount=" + amount +
                ", category=" + (category != null ? category.getName() : null) +
                ", frequency='" + frequency + '\'' +
                ", nextDate=" + nextDate +
                ", user=" + (user != null ? user.getUsername() : null) +
                '}';
    }
}