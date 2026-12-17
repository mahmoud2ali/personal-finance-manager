package com.personalfinance;

import com.personalfinance.application.category.CategoryService;
import com.personalfinance.application.financialSummary.FinancialSummaryService;
import com.personalfinance.application.transaction.TransactionService;
import com.personalfinance.domain.repository.CategoryRepository;
import com.personalfinance.domain.repository.FinancialSummaryRepository;
import com.personalfinance.domain.repository.TransactionRepository;
import com.personalfinance.infrastructure.persistence.config.DatabaseConfig;
import com.personalfinance.infrastructure.persistence.jdbc.JdbcCategoryRepository;
import com.personalfinance.infrastructure.persistence.jdbc.JdbcFinancialSummaryRepository;
import com.personalfinance.infrastructure.persistence.jdbc.JdbcTransactionRepository;
import com.personalfinance.presentation.FinancialSummary.FinancialSummaryMenu;
import com.personalfinance.presentation.category.CategoryMenu;
import com.personalfinance.presentation.MainMenu;
import com.personalfinance.presentation.transaction.TransactionMenu;

import javax.sql.DataSource;
import java.util.Scanner;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        DataSource dataSource = DatabaseConfig.getDataSource();

        CategoryRepository categoryRepository = new JdbcCategoryRepository(dataSource);
        CategoryService categoryService = new CategoryService(categoryRepository);
        CategoryMenu categoryMenu = new CategoryMenu(scanner, categoryService);

        TransactionRepository transactionRepository = new JdbcTransactionRepository(dataSource);
        TransactionService transactionService = new TransactionService(transactionRepository);
        TransactionMenu transactionMenu = new TransactionMenu(transactionService , scanner);

        FinancialSummaryRepository financialSummaryRepository = new JdbcFinancialSummaryRepository(dataSource);
        FinancialSummaryService financialSummaryService = new FinancialSummaryService(financialSummaryRepository);
        FinancialSummaryMenu financialSummaryMenu = new FinancialSummaryMenu(financialSummaryService, scanner);



        MainMenu mainMenu = new MainMenu(scanner, categoryMenu, transactionMenu, financialSummaryMenu);

        mainMenu.show();
    }
}