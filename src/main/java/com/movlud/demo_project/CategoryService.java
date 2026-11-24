package com.movlud.demo_project;

import org.springframework.stereotype.Service;
import java.util.List;

@Service

public class CategoryService {
    private final CategoryRepository categoryRepository ;
    public CategoryService (CategoryRepository categoryRepository){
        this.categoryRepository = categoryRepository;
    }
    //=============================================

    public List<Category> getAllCategories(){
        return categoryRepository.findAll();
    }

    public Category getCategoryById(Long id){
        return categoryRepository.findById(id)
                .orElseThrow(() ->
                new RuntimeException("Category tapilmadi:" + id));
    }

    public Category createCategory (Category category){
        return categoryRepository.save(category);
    }

    public Category updateCategory (Long id, Category updatedCategory) {
        Category existingCategory = getCategoryById(id);
        existingCategory.setName(updatedCategory.getName());
        return existingCategory;
    }

    public void deleteCategory(Long id) {
        categoryRepository.deleteById(id);
    }



}
