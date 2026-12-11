package com.personalfinance.domain.model;

import com.personalfinance.domain.enums.CategoryType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Transaction {
    private int id;
    private BigDecimal amount;
    private String description;
    private LocalDate transactionDate;
    private int categoryId;
    private LocalDateTime created_at;

    public Transaction(BigDecimal amount, String description , LocalDate transactionDate, int categoryId )
    {
        validateAmount(amount);
        validateCategoryId(categoryId);
        validateTransactionDate(transactionDate);

        this.amount = amount;
        this.description = description;
        this.transactionDate= transactionDate;
        this.categoryId = categoryId;

    }
    public Transaction(BigDecimal amount, LocalDate transactionDate, int categoryId )
    {
        this(amount, null, transactionDate, categoryId);
    }

    public Transaction(int id, BigDecimal amount, String description , LocalDate transactionDate, int categoryId, LocalDateTime created_at )
    {
        this(amount, description, transactionDate, categoryId);
        this.id = id;
        this.created_at= created_at;
    }

    public int getId() {
        return id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getTransactionDate() {
        return transactionDate;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public LocalDateTime getCreated_at() {
        return created_at;
    }

    public void setAmount(BigDecimal amount) {
        validateAmount(amount);
        this.amount = amount;
    }


    public void setDescription(String description) {
        this.description = description;
    }

    public void setTransactionDate(LocalDate transactionDate) {
        this.transactionDate = transactionDate;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    private void validateAmount(BigDecimal amount)
    {
        if(amount == null)
        {
            throw new IllegalArgumentException("Amount should be a positive number");
        }
        if(amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount can not be zero or negative");
        }
    }

    private void validateCategoryId(int categoryId) {
        if (categoryId <= 0) {
            throw new IllegalArgumentException("Invalid category ID.");
        }
    }

    private void validateTransactionDate(LocalDate transactionDate) {
        if (transactionDate == null) {
            throw new IllegalArgumentException("Transaction date cannot be null.");
        }
    }

}
