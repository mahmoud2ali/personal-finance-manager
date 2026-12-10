package com.personalfinance.domain.model;

import com.personalfinance.domain.enums.CategoryType;
import java.time.LocalDateTime;

public class Category {
    private int id;
    private String name;
    private CategoryType type;
    private LocalDateTime createdAt;

    public Category (String name, CategoryType type)
    {
        if(name.trim() == null || name.isBlank())
        {
            throw new IllegalArgumentException("Category name cannot be empty");
        }
        if(type == null)
        {
            throw new IllegalArgumentException("Category type cannot be null");
        }

        this.name = name.trim();
        this.type = type;
        this.createdAt = LocalDateTime.now();
    }

    public Category(int id, String name, CategoryType type, LocalDateTime createdAt) {
        this(name, type);
        this.id = id;
        this.createdAt = createdAt;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getId() {
        return id;
    }


    public CategoryType getType() {
        return type;
    }

    public void setType(CategoryType type) {
        this.type = type;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
