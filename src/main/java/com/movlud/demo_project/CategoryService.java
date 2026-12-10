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
    public CategoryResponseDTO getCategoryById (Long id){ // DTO qaytaran (client üçün). Əvvəlki adı: getCategoryDTOById
        return convertToDTO(findCategoryOrThrow(id)); // data baseden entity objecti alib sonra onu convert edirik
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
        Category existingCategory = findCategoryOrThrow(id); // bu defe yaratmiriq, movcud category-ni get edirik databaseden
        existingCategory.setName(request.getName()); // set et

        // ===== NİYƏ save? =====
        // setName yalnız RAM-dakı Java obyektini dəyişir, DB-yə heç nə yazmır.
        // Service-də @Transactional yoxdur, ona görə Hibernate dəyişikliyi özü DB-yə yazmır.
        // save çağırmasaq, dəyişiklik itir.
        // 🐞 Bug-lı versiya: return convertToDTO(existingCategory);
        //    Client 200 + "Books" görür, amma DB-də hələ də "Electronics" qalır.
        //    Növbəti GET /categories/1 yenə "Electronics" qaytarır.
        return convertToDTO(categoryRepository.save(existingCategory)); // save et
    }

    public void deleteCategory(Long id) {
        findCategoryOrThrow(id);
        categoryRepository.deleteById(id);
    }

    //=========== private köməkçi metodlar (yalnız bu class daxilində) ===========

    private Category findCategoryOrThrow(Long id){ // entity qaytaran (daxili istifadə üçün). Əvvəlki adı: public getCategoryById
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

    /*
    private void applyRequest(Category category, CategoryRequestDTO request){
        category.setName(request.getName()); // requestle gelen name parametri alib category-e set edirik
    }

     */
}
