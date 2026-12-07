package com.movlud.demo_project;

import com.movlud.demo_project.dto.CategoryRequestDTO;
import com.movlud.demo_project.dto.CategoryResponseDTO;
import jakarta.validation.Valid;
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
    public List<CategoryResponseDTO> getAllForController() {
        return categoryService.getAllCategories();
    }

    @GetMapping("/{id}")
    public CategoryResponseDTO getByIdForController(@PathVariable Long id) {
        return categoryService.getCategoryDTOById(id);
    }

    @PostMapping
    public CategoryResponseDTO createCategoryForController (@RequestBody @Valid CategoryRequestDTO requestDTO){
         return categoryService.createCategory(requestDTO);
    }

    @PutMapping ("/{id}")
    public CategoryResponseDTO updateCategoryForController (@PathVariable Long id, @RequestBody @Valid CategoryRequestDTO request){
         return categoryService.updateCategory( id, request);

    }

    @DeleteMapping("/{id}")
    public void deleteCategoryForController (@PathVariable Long id) {
        categoryService.deleteCategory(id);
    }








}
