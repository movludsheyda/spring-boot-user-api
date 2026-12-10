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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Hekayə üsulu (tam nümunə: updateCategory_shouldSave): bax NOTES.md → 7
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
        // ===== ARRANGE =====
        // 1. Client yeni ad göndərir: Books
        CategoryRequestDTO request = new CategoryRequestDTO("Books");

        // 2. DB-də köhnə category var: id 1, ad Electronics
        Category existingCategory = new Category();
        existingCategory.setId(1L);
        existingCategory.setName("Electronics");

        // 3. id 1 soruşulsa, köhnə category-ni ver
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(existingCategory));

        // 4. save deyilsə, həmin category-ni geri ver
        when(categoryRepository.save(existingCategory)).thenReturn(existingCategory);

        // ===== ACT =====
        // 5. id 1-i update et
        CategoryResponseDTO result = categoryService.updateCategory(1L, request);

        // ===== ASSERT =====
        // 6. Ad Books olmalıdır
        assertEquals("Books", result.getName());
        // 7. save MÜTLƏQ çağırılmalıdır (assertEquals tək kifayət etmir: bax NOTES.md → 7, niyə verify)
        verify(categoryRepository).save(existingCategory);
    }

    @Test
    void deleteCategory_shouldThrow_whenNotFound (){
        when (categoryRepository.findById(99L)) // "DB-də 99 yoxdur"
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                ()->categoryService.deleteCategory(99L));
    }

    @Test
    void createCategory_shouldSave() {
        // ===== ARRANGE =====
        // 1. Client nə göndərir?
        CategoryRequestDTO requestDTO = new CategoryRequestDTO("Computer");

        // 2. Save-dən sonra DB nə qaytarır? (indi id var)
        Category savedCategory = new Category();
        savedCategory.setId(1L);
        savedCategory.setName("Computer");

        // 3. save deyilsə, nəyi geri versin? (service new Category() yaradır → any)
        when(categoryRepository.save(any(Category.class)))
                .thenReturn(savedCategory);

        // ===== ACT =====
        // 4. Service-in hansı metodunu çağırırıq?
        CategoryResponseDTO result = categoryService.createCategory(requestDTO);

        // ===== ASSERT =====
        // 5. id
        assertEquals(1L, result.getId());
        // 6. ad
        assertEquals("Computer", result.getName());
        // 7. save çağırıldımı?
        verify(categoryRepository).save(any(Category.class));
    }

}
