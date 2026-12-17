package com.personalfinance.presentation;

import com.personalfinance.presentation.FinancialSummary.FinancialSummaryMenu;
import com.personalfinance.presentation.category.CategoryMenu;
import com.personalfinance.presentation.transaction.TransactionMenu;

import java.util.Scanner;

public class MainMenu {
    private final Scanner scanner;
    private final CategoryMenu categoryMenu;
    private final TransactionMenu transactionMenu;
    private final FinancialSummaryMenu financialSummaryMenu;

    public MainMenu(Scanner scanner, CategoryMenu categoryMenu, TransactionMenu transactionMenu, FinancialSummaryMenu financialSummaryMenu)
    {
        this.scanner = scanner;
        this.categoryMenu = categoryMenu;
        this.transactionMenu = transactionMenu;
        this.financialSummaryMenu= financialSummaryMenu;
    }


    public void show() {

        int choice;

        do {
            System.out.println("\n===== PERSONAL FINANCE MANAGER =====");
            System.out.println("1. Manage Categories");
            System.out.println("2. Manage Transactions");
            System.out.println("3. Financial Summary");
            System.out.println("0. Exit");
            System.out.print("Choose an option: ");

            choice = readInt();

            switch (choice) {
                case 1 -> categoryMenu.show();
                case 2 -> transactionMenu.show();
                case 3 -> financialSummaryMenu.show();
                case 0 -> System.out.println("Goodbye!");
                default -> System.out.println("Invalid option.");
            }

        } while (choice != 0);
    }

    private int readInt() {

        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid number: ");
            }
        }
    }
}

