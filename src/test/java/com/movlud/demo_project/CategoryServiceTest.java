package com.movlud.demo_project;


import com.movlud.demo_project.dto.CategoryRequestDTO;
import com.movlud.demo_project.dto.CategoryResponseDTO;
import com.movlud.demo_project.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)

public class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private  CategoryService categoryService;


    @Test
    void getCategoryById_shouldThrow_whenNotFound(){
        when (categoryRepository.findById(99L))
                . thenReturn (Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                ()-> categoryService.getCategoryById(99L));
    }

    @Test
    void updateCategory_shouldSave () {
// ===== ARRANGE: dünyanı qur =====
        // Cümlə 1: "Client yeni ad göndərir: Books"
        CategoryRequestDTO request = new CategoryRequestDTO("Books");

        // Cümlə 2: "DB-də köhnə category var: id 1, ad Electronics"
        Category existingCategory = new Category();
        existingCategory.setId(1L);
        existingCategory.setName("Electronics");

        // Cümlə 3: "Saxta anbardan id 1 soruşulsa, köhnə category-ni ver"
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(existingCategory));

        // Cümlə 4: "Saxta anbara save deyilsə, həmin category-ni geri ver"
        when(categoryRepository.save(existingCategory)).thenReturn(existingCategory);

        // ===== ACT: əsl işi çağır =====
        // Cümlə 5: "Service-ə de: id 1-i update et"
        CategoryResponseDTO result = categoryService.updateCategory(1L, request);

        // ===== ASSERT: nəticəni yoxla =====
        // Cümlə 6: "Ad Books olmalıdır"
        assertEquals("Books", result.getName());
        // Cümlə 7: "save MÜTLƏQ çağırılmalıdır"  ← 🐞2-ni məhz bu sətir tutur!
        verify(categoryRepository).save(existingCategory);
    }

    @Test
    void deleteCategory_shouldThrow_whenNotFound (){
        when (categoryRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                ()->categoryService.deleteCategory(99L));
        /*Mock əsl DB deyil, boş bir saxta anbardır.
        Bu sətirlə "dünyanı" açıq təsvir edirik: "DB-də 99 nömrəli obyekt yoxdur."
        Mockito default olaraq da boş Optional qaytarır, yəni test bu sətir olmadan da keçər.
        Amma bu sətirlə test oxunaqlı olur: hekayənin bir cümləsidir.

         */
    }

}
