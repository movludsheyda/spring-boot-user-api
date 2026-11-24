package com.movlud.demo_project;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping ("/categories")

public class CategoryController {
    private final CategoryService categoryService;
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }
    //===========================================

    @GetMapping
    public List<Category> getAllForController() {
        return categoryService.getAllCategories();
    }

    @GetMapping("/{id}")
    public Category getByIdForController(@PathVariable Long id) {
        return categoryService.getCategoryById(id);
    }

    @PostMapping
    public Category createCategoryForController (@RequestBody Category category){
         return categoryService.createCategory(category);
    }

    @PutMapping ("/{id}")
    public Category updateCategoryForController (@PathVariable Long id, @RequestBody Category updated){
         return categoryService.updateCategory(id, updated);

    }

    @DeleteMapping("/{id}")
    public void deleteCategoryForController (@PathVariable Long id) {
        categoryService.deleteCategory(id);
    }








}
