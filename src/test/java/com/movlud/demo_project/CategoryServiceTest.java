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

        // ===== NİYƏ verify? =====
        // assertEquals yalnız qaytarılan DTO-ya baxır, DB-yə yox.
        // Bug-lı versiyada (save yoxdur) setName RAM-dakı obyekti artıq "Books" edib,
        // convertToDTO da həmin obyekti çevirir → result.getName() = "Books" → assertEquals KEÇİR.
        // verify "kamera"dır: save çağırıldımı? Yoxdursa → 🔴 "Wanted but not invoked".
        // Qeyd: when(save) stub-ı da bug-ı tutur (UnnecessaryStubbingException),
        // amma when(save) və verify ikisi də olmasaydı → test 🟢 keçərdi, bug gizli qalardı.
        // (2026-12-09 kopyada yoxlanılıb.)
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

    @Test
    void createCategory_shouldSave() {
        // ===== ARRANGE =====
        // Cümlə 1: Client nə göndərir?
        CategoryRequestDTO requestDTO = new CategoryRequestDTO("Computer");

        // Cümlə 2: Save-dən sonra DB nə qaytarır? (indi id var!)
        Category savedCategory = new Category();
        savedCategory.setId(1L);
        savedCategory.setName("Computer");

        // Cümlə 3: Saxta anbara: save deyilsə, nəyi geri versin?
        when(categoryRepository.save(any(Category.class)))
                .thenReturn(savedCategory);

        // ===== ACT =====
        // Cümlə 4: Service-in hansı metodunu çağırırıq?
        CategoryResponseDTO result = categoryService.createCategory(requestDTO);

        // ===== ASSERT =====
        // Cümlə 5: id nə olmalıdır?
        assertEquals(1L, result.getId());
        // Cümlə 6: ad nə olmalıdır?
        assertEquals("Computer", result.getName());
        // Cümlə 7: save çağırıldımı?
        verify(categoryRepository).save(any(Category.class));
    }

}
