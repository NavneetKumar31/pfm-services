package com.pfm.services;

import com.pfm.models.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryService {
    List<Category> getAllCategories();

    Optional<Category> getCategoryById(String id);

    List<Category> getCategoriesByTxnType(String txnType);

    Category createCategory(Category category);

    Category updateCategoryById(String id, Category updated);

    void deleteCategoryById(String id);
}
