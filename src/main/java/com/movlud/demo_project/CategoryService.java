package com.movlud.demo_project;

import com.movlud.demo_project.dto.CategoryRequestDTO;
import com.movlud.demo_project.dto.CategoryResponseDTO;
import com.movlud.demo_project.exception.ResourceNotFoundException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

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
        return categoryResponseDTOs;
    }


    //2----------------------------------------
    public CategoryResponseDTO getCategoryById (Long id){
        return convertToDTO(findCategoryOrThrow(id));
    }

    //3----------------------------------------
    public CategoryResponseDTO createCategory (CategoryRequestDTO request){
        Category category = new Category();
        category.setName(request.getName());
        return convertToDTO(categoryRepository.save(category));
    }

    //4----------------------------------------
    public CategoryResponseDTO updateCategory (Long id, CategoryRequestDTO request) {
        Category existingCategory = findCategoryOrThrow(id);
        existingCategory.setName(request.getName());
        return convertToDTO(categoryRepository.save(existingCategory)); // save olmasa dəyişiklik itir (bax NOTES.md → 5, save bug)
    }

    //5----------------------------------------
    public void deleteCategory(Long id) {
        findCategoryOrThrow(id);
        categoryRepository.deleteById(id);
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
