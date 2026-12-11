package com.personalfinance.application.transaction;

import com.personalfinance.domain.model.Transaction;
import com.personalfinance.domain.repository.TransactionRepository;

import java.util.List;
public class TransactionService {
    private final TransactionRepository transactionRepository;
    public TransactionService(TransactionRepository transactionRepository)
    {
        this.transactionRepository = transactionRepository;
    }

    public void addTransaction(Transaction transaction) {
        if (transaction == null) {
            throw new IllegalArgumentException("Transaction cannot be null.");
        }

        transactionRepository.save(transaction);
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    public Transaction getTransactionById(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid transaction ID.");
        }

        return transactionRepository.findById(id);
    }


    public List<Transaction> getTransactionsByCategory(int categoryId) {
        if (categoryId <= 0) {
            throw new IllegalArgumentException("Invalid category ID.");
        }

        return transactionRepository.findByCategory(categoryId);
    }

    public void updateTransaction(Transaction transaction) {
        if (transaction == null) {
            throw new IllegalArgumentException("Transaction cannot be null.");
        }

        if (transaction.getId() <= 0) {
            throw new IllegalArgumentException("Invalid transaction ID.");
        }

        Transaction existingTransaction =
                transactionRepository.findById(transaction.getId());

        if (existingTransaction == null) {
            throw new IllegalArgumentException("Transaction not found.");
        }

        transactionRepository.update(transaction);
    }

    public void deleteTransaction(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid transaction ID.");
        }

        Transaction existingTransaction = transactionRepository.findById(id);

        if (existingTransaction == null) {
            throw new IllegalArgumentException("Transaction not found.");
        }

        transactionRepository.delete(id);
    }
}
