package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.product.Category;
import org.yearup.repository.CategoryRepository;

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

    public Category getById(int categoryId) {
        return categoryRepository.findById(categoryId).orElse(null);
    }

    public Category create(Category category) {
        category.setCategoryId(0);
        if (category.getName() == null
                || category.getName().isBlank()) {
            throw new IllegalArgumentException("Category name cannot be empty.");
        }
        return categoryRepository.save(category);
    }

    public Category update(int categoryId, Category category) {
        Category existing = categoryRepository.findById(categoryId).orElseThrow();

        if (category.getName() != null
                || category.getName().isBlank()) {
            throw new IllegalArgumentException("Category name cannot be empty.");
        }

        if (category.getName() != null) {
            existing.setName(category.getName());
        }
        if (category.getDescription() != null) {
            existing.setDescription(category.getDescription());
        }

        return categoryRepository.save(existing);
    }

    public void delete(int categoryId) {
        categoryRepository.deleteById(categoryId);
    }

}
