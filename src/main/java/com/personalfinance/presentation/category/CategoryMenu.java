package com.personalfinance.presentation.category;

import com.personalfinance.application.category.CategoryService;
import com.personalfinance.domain.enums.CategoryType;
import com.personalfinance.domain.model.Category;

import java.util.List;
import java.util.Scanner;

public class CategoryMenu {

    private final Scanner scanner;
    private final CategoryService categoryService;

    public CategoryMenu(Scanner scanner, CategoryService categoryService)
    {
        this.scanner = scanner;
        this.categoryService = categoryService;
    }

    public void show() {

        int choice;

        do {
            System.out.println("\n===== CATEGORY MANAGEMENT =====");
            System.out.println("1. Create Category");
            System.out.println("2. View All Categories");
            System.out.println("3. Update Category");
            System.out.println("4. Delete Category");
            System.out.println("0. Back");
            System.out.print("Choose an option: ");

            choice = readInt();

            switch (choice) {
                case 1 -> createCategory();
                case 2 -> viewAllCategories();
                case 3 -> updateCategory();
                case 4 -> deleteCategory();
                case 0 -> System.out.println("Returning to main menu...");
                default -> System.out.println("Invalid option.");
            }

        } while (choice != 0);
    }

    private void createCategory() {
        System.out.print("Category name: ");
        String name = scanner.nextLine();

        CategoryType type = readCategoryType();

        try {
            categoryService.create(name, type);
            System.out.println("Category created successfully.");
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void viewAllCategories() {
        List<Category> categories = categoryService.getAllCategories();

        displayCategories(categories);
    }


    private void updateCategory() {
        System.out.print("Enter category ID: ");
        int id = readInt();

        System.out.print("New category name: ");
        String name = scanner.nextLine();

        CategoryType type = readCategoryType();

        try {
            categoryService.updateCategory(id, name, type);
            System.out.println("Category updated successfully.");
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void deleteCategory() {
        System.out.print("Enter category ID: ");
        int id = readInt();

        try {
            categoryService.deleteCategory(id);
            System.out.println("Category deleted successfully.");
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private CategoryType readCategoryType() {

        while (true) {
            System.out.println("1. INCOME");
            System.out.println("2. EXPENSE");
            System.out.print("Choose category type: ");

            int choice = readInt();

            switch (choice) {
                case 1:
                    return CategoryType.INCOME;
                case 2:
                    return CategoryType.EXPENSE;
                default:
                    System.out.println("Invalid category type.");
            }
        }
    }

    private void displayCategories(List<Category> categories) {

        if (categories.isEmpty()) {
            System.out.println("No categories found.");
            return;
        }

        System.out.println("\nID | NAME | TYPE");

        for (Category category : categories) {
            System.out.printf(
                    "%d | %s | %s%n",
                    category.getId(),
                    category.getName(),
                    category.getType()
            );
        }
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
