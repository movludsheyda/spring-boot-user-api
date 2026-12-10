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

        // Arrange
        when(productRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(ResourceNotFoundException.class,
                () -> productService.getProductById(99L));

    }

    //------------------------------------------------------------
    @Test
    void getProductById_shouldReturnProduct_whenProductExist() {

        // Arrange
        Product product = new Product();
        product.setId(1L);
        product.setName("Laptop");

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        // Act
        ProductResponseDTO result = productService.getProductById(1L);

        // Assert
        assertEquals(1L, result.getId());
        assertEquals("Laptop", result.getName());
    }

    //------------------------------------------------------------

    @Test
    void createProduct_shouldSaveAndReturnProduct() {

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

    //------------------------------------------------------------

    @Test
    void updateProduct_shouldUpdateAndReturnProduct() {

        // Arrange
        ProductRequestDTO request = new ProductRequestDTO("New Laptop", 150.0, null); // yeni dəyərlər, id URL-də gəlir

        Product existingProduct = new Product(); // DB-dəki köhnə obyekt
        existingProduct.setId(1L);
        existingProduct.setName("Old Laptop");
        existingProduct.setPrice(100.0);

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(existingProduct));

        when(productRepository.save(existingProduct))
                .thenReturn(existingProduct);

        // Act
        ProductResponseDTO result = productService.updateProduct(1L, request);

        // Assert
        assertEquals("New Laptop", result.getName()); // köhnə → yeni dəyişdi?
        assertEquals(150.0, result.getPrice());

        verify(productRepository).findById(1L);
        verify(productRepository).save(existingProduct); // save çağırılmasa bug (bax NOTES.md → 7, niyə verify)
    }

    //------------------------------------------------------------
    // İki delete testi və TDD hekayəsi: bax NOTES.md → 7

    @Test
    void deleteProduct_shouldCallDeleteById() {

        // Arrange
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
