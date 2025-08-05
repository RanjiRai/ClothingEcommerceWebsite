package com.example.clothing.service;

import com.example.clothing.entity.Category;
import com.example.clothing.repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public void addCategory(String categoryname) {
        Category category = new Category();
        category.setCategoryname(categoryname);
        categoryRepository.save(category);
    }

    public Category getCategoryById(int id) {
        return categoryRepository.findById((long) id).orElse(null);
    }

    public void saveCategory(Category category) {
        categoryRepository.save(category);
    }
}
