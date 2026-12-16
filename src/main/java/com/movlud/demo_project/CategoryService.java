package com.movlud.demo_project;

import com.movlud.demo_project.dto.CategoryRequestDTO;
import com.movlud.demo_project.dto.CategoryResponseDTO;
import com.movlud.demo_project.exception.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service

public class CategoryService {

    private final CategoryRepository categoryRepository ;
    public CategoryService (CategoryRepository categoryRepository){
        this.categoryRepository = categoryRepository;
    }
    //=============================================

    //1----------------------------------------
    public List<CategoryResponseDTO> getAllCategories(){

        List<Category> categories = categoryRepository.findAll();
        List<CategoryResponseDTO>  categoryResponseDTOs = new ArrayList<>();

        for (Category c: categories){
            categoryResponseDTOs.add(convertToDTO(c));
        }
        log.debug("Found {} categories", categoryResponseDTOs.size());
        return categoryResponseDTOs;
    }


    //2----------------------------------------
    public CategoryResponseDTO getCategoryById (Long id){
        Category category = findCategoryOrThrow(id);
        log.debug("Category found, id={}", id);
        return convertToDTO(category);
    }

    //3----------------------------------------
    public CategoryResponseDTO createCategory (CategoryRequestDTO request){
        Category category = new Category();
        category.setName(request.getName());
        Category saved = categoryRepository.save(category);
        log.info("Category created, id={}", saved.getId());
        return convertToDTO(saved);
    }

    //4----------------------------------------
    public CategoryResponseDTO updateCategory (Long id, CategoryRequestDTO request) {
        Category existingCategory = findCategoryOrThrow(id);
        existingCategory.setName(request.getName());
        Category saved = categoryRepository.save(existingCategory); // save olmasa dəyişiklik itir (bax NOTES.md → 5, save bug)
        log.info("Category updated, id={}", id);
        return convertToDTO(saved);
    }

    //5----------------------------------------
    public void deleteCategory(Long id) {
        findCategoryOrThrow(id);
        categoryRepository.deleteById(id);
        log.info("Category deleted, id={}", id);
    }

    //=========== private köməkçi metodlar (yalnız bu class daxilində) ===========

    private Category findCategoryOrThrow(Long id){
        return categoryRepository.findById(id)
                .orElseThrow(() ->
                new ResourceNotFoundException ("Category tapilmadi:" + id));
    }

    private CategoryResponseDTO convertToDTO(Category category){

        CategoryResponseDTO dto = new CategoryResponseDTO();

        dto.setId(category.getId());
        dto.setName(category.getName());

        return dto;
    }
}
