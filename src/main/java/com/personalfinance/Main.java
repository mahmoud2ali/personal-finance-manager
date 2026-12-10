package com.personalfinance;

import com.personalfinance.application.category.CategoryService;
import com.personalfinance.domain.repository.CategoryRepository;
import com.personalfinance.infrastructure.persistence.config.DatabaseConfig;
import com.personalfinance.infrastructure.persistence.jdbc.JdbcCategoryRepository;
import com.personalfinance.presentation.category.CategoryMenu;
import com.personalfinance.presentation.MainMenu;

import javax.sql.DataSource;
import java.util.Scanner;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {

        DataSource dataSource = DatabaseConfig.getDataSource();

        CategoryRepository categoryRepository = new JdbcCategoryRepository(dataSource);

        CategoryService categoryService = new CategoryService(categoryRepository);


        Scanner scanner = new Scanner(System.in);

        CategoryMenu categoryMenu = new CategoryMenu(scanner, categoryService);

        MainMenu mainMenu = new MainMenu(scanner, categoryMenu);

        mainMenu.show();
    }
}