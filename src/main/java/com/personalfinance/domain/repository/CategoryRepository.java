package com.personalfinance.domain.repository;

import com.personalfinance.domain.enums.CategoryType;
import com.personalfinance.domain.model.Category;

import java.util.List;

public interface CategoryRepository {
    public void save (Category category) ;
    public List<Category> findAll () ;
    public Category findById(int id);
    public Category update (Category category) ;
    public void deleteById (int id) ;
    public boolean existsByNameAndType (String name, CategoryType type);
    public boolean existsById(int id);
    public boolean hasTransactions(int id) ;
}
