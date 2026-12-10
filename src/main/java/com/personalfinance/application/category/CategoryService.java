package com.personalfinance.application.category;

import com.personalfinance.domain.enums.CategoryType;
import com.personalfinance.domain.model.Category;
import com.personalfinance.domain.repository.CategoryRepository;

import java.util.List;

public class CategoryService {
    private CategoryRepository categoryRepository;

    public CategoryService (CategoryRepository categoryRepository)
    {
        this.categoryRepository = categoryRepository;
    }

    public void create(String name, CategoryType type)
    {
        if(categoryRepository.existsByNameAndType(name, type))
        {
            throw new IllegalArgumentException("Category already exists");
        }

        Category category = new Category(name, type);

        categoryRepository.save(category);
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public Category getCategoryById(int id) {

        validateId(id);
        Category category = categoryRepository.findById(id);

        if (category == null) {
            throw new IllegalArgumentException("Category not found.");
        }

        return category;
    }

    public Category updateCategory(int id, String name, CategoryType type) {

        validateId(id);
        validateName(name);
        validateType(type);

        Category existingCategory = getCategoryById(id);

        String normalizedName = name.trim();

        if (!existingCategory.getName().equalsIgnoreCase(normalizedName)
                || existingCategory.getType() != type) {

            if (categoryRepository.existsByNameAndType(normalizedName, type)) {
                throw new IllegalArgumentException(
                        "A category with this name and type already exists."
                );
            }
        }

        existingCategory.setName(normalizedName);
        existingCategory.setType(type);

        return categoryRepository.update(existingCategory);
    }

    public void deleteCategory(int id) {

        validateId(id);

        if (!categoryRepository.existsById(id)) {
            throw new IllegalArgumentException("Category not found.");
        }

        if (categoryRepository.hasTransactions(id)) {
            throw new IllegalStateException(
                    "Cannot delete a category that has transactions."
            );
        }

        categoryRepository.deleteById(id);
    }

    private void validateName(String name) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Category name cannot be empty."
            );
        }
    }

    private void validateType(CategoryType type) {

        if (type == null) {
            throw new IllegalArgumentException(
                    "Category type cannot be null."
            );
        }
    }

    private void validateId(int id) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Category ID must be greater than zero."
            );
        }
    }
}
