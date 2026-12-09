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
    public Category getCategoryById(Long id){
        return categoryRepository.findById(id)
                .orElseThrow(() ->
                new ResourceNotFoundException ("Category tapilmadi:" + id));
    }

    public CategoryResponseDTO getCategoryDTOById (Long id){
        return convertToDTO(getCategoryById(id)); // data baseden entity objecti alib sonra onu convert edirik
    }

    //3----------------------------------------
    public CategoryResponseDTO createCategory (CategoryRequestDTO request){
        Category category = new Category(); //  yeni category yaradiriq
        // applyRequest(category, request);
        category.setName(request.getName());
        return convertToDTO(categoryRepository.save(category));
        // bu hisse copy paste etmek istemirem sabah bir de ozum yazmaga calisacam amma appllyRequest mene hele de aydin deyil
    }

// 4----------------------------------------
    public CategoryResponseDTO updateCategory (Long id, CategoryRequestDTO request) {
        Category existingCategory = getCategoryById(id); // bu defe yaratmiriq, movcud category-ni get edirik databaseden
        existingCategory.setName(request.getName()); // set et
        return convertToDTO(categoryRepository.save(existingCategory)); // save et

        // müvəqqəti (bug-lı versiya):
        // return convertToDTO(existingCategory);
    }

    public void deleteCategory(Long id) {
        getCategoryById(id);
        categoryRepository.deleteById(id);
    }

    public CategoryResponseDTO convertToDTO(Category category){

        CategoryResponseDTO dto = new CategoryResponseDTO();

        dto.setId(category.getId());
        dto.setName(category.getName());

        return dto;
    }

    /*
    private void applyRequest(Category category, CategoryRequestDTO request){
        category.setName(request.getName()); // requestle gelen name parametri alib category-e set edirik
    }

     */
}
