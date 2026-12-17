
package com.personalfinance.presentation.FinancialSummary;

import com.personalfinance.application.financialSummary.FinancialSummaryService;
import com.personalfinance.domain.enums.CategoryType;
import com.personalfinance.domain.model.CategorySummary;
import com.personalfinance.domain.model.FinancialSummary;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class FinancialSummaryMenu {

    private final FinancialSummaryService financialSummaryService;
    private final Scanner scanner;

    public FinancialSummaryMenu(
            FinancialSummaryService financialSummaryService,
            Scanner scanner
    ) {
        this.financialSummaryService = financialSummaryService;
        this.scanner = scanner;
    }

    public void show() {
        while (true) {
            System.out.println("\n========== FINANCIAL SUMMARY ==========");
            System.out.println("1. View Overall Summary");
            System.out.println("2. View Summary by Date Range");
            System.out.println("3. View Income by Category");
            System.out.println("4. View Expenses by Category");
            System.out.println("0. Back");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> showOverallSummary();
                    case "2" -> showSummaryByDateRange();
                    case "3" -> showCategorySummary(CategoryType.INCOME);
                    case "4" -> showCategorySummary(CategoryType.EXPENSE);
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Invalid option.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());
            } catch (RuntimeException e) {
                System.out.println("Something went wrong: " + e.getMessage());
            }
        }
    }

    private void showOverallSummary() {
        FinancialSummary summary =
                financialSummaryService.getFinancialSummary();

        printFinancialSummary(summary);
    }

    private void showSummaryByDateRange() {
        LocalDate startDate = readDate("Enter start date (YYYY-MM-DD): ");
        LocalDate endDate = readDate("Enter end date (YYYY-MM-DD): ");

        FinancialSummary summary =
                financialSummaryService.getFinancialSummaryBetween(
                        startDate, endDate
                );

        printFinancialSummary(summary);
    }

    private void showCategorySummary(CategoryType type) {
        List<CategorySummary> summaries =
                financialSummaryService.getCategorySummaries(type);

        printCategorySummaries(summaries, type);
    }

    private void printFinancialSummary(FinancialSummary summary) {
        System.out.println("\n========== FINANCIAL SUMMARY ==========");
        System.out.printf("Total Income:   %.2f%n", summary.totalIncome());
        System.out.printf("Total Expenses: %.2f%n", summary.totalExpenses());
        System.out.printf("Net Balance:    %.2f%n", summary.netBalance());
        System.out.println("=======================================");
    }

    private void printCategorySummaries(
            List<CategorySummary> summaries,
            CategoryType type
    ) {
        System.out.println("\n========== " + type + " BY CATEGORY ==========");

        if (summaries.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }

        for (CategorySummary summary : summaries) {
            System.out.printf(
                    "%-25s %.2f%n",
                    summary.categoryName(),
                    summary.totalAmount()
            );
        }

        System.out.println("=======================================");
    }

    private LocalDate readDate(String prompt) {
        System.out.print(prompt);
        return LocalDate.parse(scanner.nextLine().trim());
    }
}
