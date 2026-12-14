package com.movlud.demo_project;

import com.movlud.demo_project.dto.ProductRequestDTO;
import com.movlud.demo_project.dto.ProductResponseDTO;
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

// Mockito əsasları və hekayə üsulu: bax NOTES.md → 7
@ExtendWith(MockitoExtension.class)

public class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository; // ProductService konstruktoru bunu istəyir (bax NOTES.md → 8)

    @InjectMocks
    private ProductService productService;

    //------------------------------------------------------------

    @Test
    void getProductById_shouldThrowResourceNotFoundException_whenProductDoesNotExist() {

        // movcud olmayan id-ni test edirik deye mentiqi olaraq object yaratmiriq ve olmayan id-ni yoxlayiriq
        // Arrange
        when(productRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act + Assert birlikdə: exception atılır, result olmur (bax NOTES.md → 8)
        assertThrows(ResourceNotFoundException.class,
                () -> productService.getProductById(99L));

    }

    //------------------------------------------------------------

    @Test
    void getProductById_shouldReturnProduct_whenProductExist() {

        // Arrange - biz databasedeki objecti cagirmaq istemirik deye test daxilinde object yaradib hemin id-ni test edirik.
        Product product = new Product(); // bu new Product() nə DB-də, nə mock-da yaranır. Testin öz RAM-ında yaranan adi Java obyektidir
        product.setId(1L);
        product.setName("Laptop");

        when(productRepository.findById(1L)) // Saxta anbardan id 1 soruşulsa,hemin obj-i ver. (sehneni qururuq)
                .thenReturn(Optional.of(product)); // mock hemin objecti bize qaytarir

        // Act
        ProductResponseDTO result = productService.getProductById(1L); // Service-ə de: id 1-i cagir

        // Assert
        assertEquals(1L, result.getId());
        assertEquals("Laptop", result.getName());
    }

    //------------------------------------------------------------

    @Test
    void createProduct_shouldSaveAndReturnProduct() { // category NULL

        // Arrange
        ProductRequestDTO request = new ProductRequestDTO("Laptop", 1500.0, null); // client-dən gələn

        Product savedProduct = new Product(); // save-dən sonra "DB-nin" qaytardığı (id ilə)
        savedProduct.setId(1L);
        savedProduct.setName("Laptop");
        savedProduct.setPrice(1500.0);

        when(productRepository.save(any(Product.class))) // service new Product() yaradır, test onu görmür → any
                .thenReturn(savedProduct);

        // Act
        ProductResponseDTO result = productService.createProduct(request);

        // Assert
        assertEquals(1L, result.getId());
        assertEquals("Laptop", result.getName());

        verify(productRepository).save(any(Product.class));

    }

    @Test
    void createProduct_shouldSetCategory_whenCategoryIdGiven() { // service kateqoriyanı product-a özü bağlayırmı? (bug 1)

        // ===== ARRANGE =====

        // 1. Client göndərir: "Laptop", 1500.0, categoryId = 2
        ProductRequestDTO requestDTO = new ProductRequestDTO("Laptop", 1500.0, 2L);

        // 2. DB-də 2 nömrəli kateqoriya var: id 2, ad "Electronics"
        Category category = new Category();
        category.setId(2L);
        category.setName("Electronics");

        // 3. categoryRepository-dən 2 soruşulsa, bu kateqoriyanı ver
        when(categoryRepository.findById(2L))
                .thenReturn(Optional.of(category));

        // 4. productRepository-yə save deyilsə, ona gələn product-ı elə özünü qaytar
        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0)); // service-in qurduğu product-ı qaytarır (bax NOTES.md → 7, thenAnswer)

        // ===== ACT =====
        // 5. createProduct çağır
        ProductResponseDTO result = productService.createProduct(requestDTO);

        // ===== ASSERT =====
        // 6. Nəticədə categoryName "Electronics" olmalıdır
        assertEquals("Electronics", result.getCategoryName());
    }

    //------------------------------------------------------------

    @Test
    void updateProduct_shouldUpdateAndReturnProduct() {

        // Arrange
        ProductRequestDTO request = new ProductRequestDTO("New Laptop", 150.0, null); // yeni dəyərlər, id URL-də gəlir

        Product existingProduct = new Product(); // DB-dəki köhnə obyekt
        existingProduct.setId(1L);
        existingProduct.setName("Old Laptop");
        existingProduct.setPrice(100.0);

        when(productRepository.findById(1L))  // Saxta anbardan id 1 soruşulsa, köhnə product-i ver
                .thenReturn(Optional.of(existingProduct));

        when(productRepository.save(existingProduct)) // Saxta anbara save deyilsə, həmin product-i geri ver
                .thenReturn(existingProduct);

        // Act
        ProductResponseDTO result = productService.updateProduct(1L, request); // Service-ə de: id 1-i update et

        // Assert
        assertEquals("New Laptop", result.getName()); // neticeni yoxla, duzdurse demeli update isleyir
        assertEquals(150.0, result.getPrice());

        verify(productRepository).findById(1L); // 1L ilə çağırıldı? (burada artıqdır, bax NOTES.md → 7, niyə verify)
        verify(productRepository).save(existingProduct); // "Save basıldımı?" Yoxsa DB dəyişməz (bax NOTES.md → 7, niyə verify)
    }

    //------------------------------------------------------------
    // İki delete testi və TDD hekayəsi: bax NOTES.md → 7

    @Test
    void deleteProduct_shouldCallDeleteById() { // product varsa onun delete edilmesini

        // Arrange - tutaq ki product var, yaradib test edek
        Product product = new Product(); // testin RAM-ında yaranan saxta məhsul
        product.setId(1L);

        when(productRepository.findById(1L)) // findById: JpaRepository-nin hazır metodu
                .thenReturn(Optional.of(product));

        // Act
        productService.deleteProduct(1L);

        // Assert
        verify(productRepository).deleteById(1L);
    }

    //------------------------------------------------------------

    @Test
    void deleteProduct_shouldThrowResourceNotFoundException_whenProductDoesNotExist() {

        // Arrange
        when(productRepository.findById(99L)) // "DB-də 99 yoxdur"
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(ResourceNotFoundException.class,
                () -> productService.deleteProduct(99L)); // silmir, 404 atır

    }
}
