package com.personalfinance.domain.repository;

import com.personalfinance.domain.model.Transaction;

import java.util.List;

public interface TransactionRepository {
    public void save(Transaction transaction);
    public List<Transaction> findAll();
    public List<Transaction> findByCategory(int categoryId);
    public Transaction findById(int id);
    public void update(Transaction transaction);
    public void delete(int id);
}
