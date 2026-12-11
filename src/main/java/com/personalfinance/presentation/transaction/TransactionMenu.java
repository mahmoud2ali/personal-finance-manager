
package com.personalfinance.presentation.transaction;

import com.personalfinance.application.transaction.TransactionService;
import com.personalfinance.domain.model.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class TransactionMenu {

    private final TransactionService transactionService;
    private final Scanner scanner;

    public TransactionMenu(TransactionService transactionService, Scanner scanner) {
        this.transactionService = transactionService;
        this.scanner = scanner;
    }

    public void show() {
        int choice;

        do {
            System.out.println("\n===== Transaction Management =====");
            System.out.println("1. Add Transaction");
            System.out.println("2. View All Transactions");
//            System.out.println("3. Find Transaction by ID");
            System.out.println("3. View Transactions by Category");
            System.out.println("4. Update Transaction");
            System.out.println("5. Delete Transaction");
            System.out.println("0. Back to Main Menu");
            System.out.print("Choose an option: ");

            try {
                choice = Integer.parseInt(scanner.nextLine().trim());
                handleChoice(choice);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
                choice = -1;
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
                choice = -1;
            } catch (RuntimeException e) {
                System.out.println("Operation failed: " + e.getMessage());
                choice = -1;
            }

        } while (choice != 0);
    }

    private void handleChoice(int choice) {
        switch (choice) {
            case 1 -> addTransaction();
            case 2 -> viewAllTransactions();
//            case 3 -> findTransactionById();
            case 3 -> viewTransactionsByCategory();
            case 4 -> updateTransaction();
            case 5 -> deleteTransaction();
            case 0 -> System.out.println("Returning to Main Menu...");
            default -> System.out.println("Invalid choice. Try again.");
        }
    }

    private void addTransaction() {
        System.out.println("\n===== Add Transaction =====");

        BigDecimal amount = readAmount();

        System.out.print("Description (optional): ");
        String description = scanner.nextLine().trim();

        if (description.isEmpty()) {
            description = null;
        }

        LocalDate transactionDate = readDate();

        System.out.print("Category ID: ");
        int categoryId = readInt();

        Transaction transaction = new Transaction(
                amount, description, transactionDate, categoryId
        );

        transactionService.addTransaction(transaction);

        System.out.println("Transaction added successfully.");
    }

    private void viewAllTransactions() {
        System.out.println("\n===== All Transactions =====");

        List<Transaction> transactions =
                transactionService.getAllTransactions();

        displayTransactions(transactions);
    }

    private void findTransactionById() {
        System.out.print("\nEnter Transaction ID: ");
        int id = readInt();

        Transaction transaction = transactionService.getTransactionById(id);

        if (transaction == null) {
            System.out.println("Transaction not found.");
            return;
        }

        displayTransaction(transaction);
    }

    private void viewTransactionsByCategory() {
        System.out.print("\nEnter Category ID: ");
        int categoryId = readInt();

        List<Transaction> transactions =
                transactionService.getTransactionsByCategory(categoryId);

        displayTransactions(transactions);
    }

    private void updateTransaction() {
        System.out.print("\nEnter Transaction ID to update: ");
        int id = readInt();

        Transaction existing = transactionService.getTransactionById(id);

        if (existing == null) {
            System.out.println("Transaction not found.");
            return;
        }

        System.out.println("Leave a field empty to keep its current value.");

        System.out.print("New amount (" + existing.getAmount() + "): ");
        String amountInput = scanner.nextLine().trim();

        BigDecimal amount = amountInput.isEmpty()
                ? existing.getAmount()
                : new BigDecimal(amountInput);

        System.out.print("New description (" + existing.getDescription() + "): ");
        String descriptionInput = scanner.nextLine().trim();

        String description = descriptionInput.isEmpty()
                ? existing.getDescription()
                : descriptionInput;

        System.out.print("New date (" + existing.getTransactionDate() + "): ");
        String dateInput = scanner.nextLine().trim();

        LocalDate transactionDate = dateInput.isEmpty()
                ? existing.getTransactionDate()
                : LocalDate.parse(dateInput);

        System.out.print("New category ID (" + existing.getCategoryId() + "): ");
        String categoryInput = scanner.nextLine().trim();

        int categoryId = categoryInput.isEmpty()
                ? existing.getCategoryId()
                : Integer.parseInt(categoryInput);

        Transaction updated = new Transaction(
                id,
                amount,
                description,
                transactionDate,
                categoryId,
                existing.getCreated_at()
        );

        transactionService.updateTransaction(updated);

        System.out.println("Transaction updated successfully.");
    }

    private void deleteTransaction() {
        System.out.print("\nEnter Transaction ID to delete: ");
        int id = readInt();

        transactionService.deleteTransaction(id);

        System.out.println("Transaction deleted successfully.");
    }

    private void displayTransactions(List<Transaction> transactions) {
        if (transactions.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }

        for (Transaction transaction : transactions) {
            displayTransaction(transaction);
            System.out.println("------------------------------");
        }
    }

    private void displayTransaction(Transaction transaction) {
        System.out.println("ID: " + transaction.getId());
        System.out.println("Amount: " + transaction.getAmount());
        System.out.println("Description: " + transaction.getDescription());
        System.out.println("Date: " + transaction.getTransactionDate());
        System.out.println("Category ID: " + transaction.getCategoryId());
        System.out.println("Created At: " + transaction.getCreated_at());
    }

    private BigDecimal readAmount() {
        System.out.print("Amount: ");
        return new BigDecimal(scanner.nextLine().trim());
    }

    private LocalDate readDate() {
        System.out.print("Transaction Date (YYYY-MM-DD): ");
        return LocalDate.parse(scanner.nextLine().trim());
    }

    private int readInt() {
        return Integer.parseInt(scanner.nextLine().trim());
    }
}
