package com.movlud.demo_project;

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

@ExtendWith(MockitoExtension.class)   // activate mockito annotations

public class ProductServiceTest {

    @Mock                                           // nock repository created
    private ProductRepository productRepository;

    @InjectMocks                                     // it will inject to service
    private ProductService productService;

    //------------------------------------------------------------

    @Test
        // this is test class method
    void getProductById_shouldThrowResourceNotFoundException_whenProductDoesNotExist() {

        //Arrange
        when(productRepository.findById(99L))       // case
                .thenReturn(Optional.empty());

        //Act + Assert
        assertThrows(ResourceNotFoundException.class,        // declare
                () -> productService.getProductById(99L));     // run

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

        //ACT
        Product result = productService.getProductById(1L);

        // Assert
        assertEquals(1L, result.getId());
        assertEquals("Laptop", result.getName());
    }

    //------------------------------------------------------------

    @Test
    void createProduct_shouldSaveAndReturnProduct() {
        // Arrange
        Product product = new Product();   // save ucun gondereceyik
        product.setName("Laptop");

        Product savedProduct = new Product(); // repository-den qayidacaq
        savedProduct.setId(1L);
        savedProduct.setName("Laptop");

        when(productRepository.save(product))
                .thenReturn(savedProduct);

        // Act

        Product result = productService.createProduct(product);

        // Assert

        assertEquals(1L, result.getId());
        assertEquals("Laptop", result.getName());

        verify(productRepository).save(product);

    }

    //------------------------------------------------------------

    @Test
    void updateProduct_shouldUpdateAndReturnProduct() {

        //Arrange

        Product product = new Product();
        product.setName("Old Laptop");
        product.setId(1L);
        product.setPrice(100.0);

        Product updatedProduct = new Product();
        updatedProduct.setName("New Laptop");
        updatedProduct.setPrice(150.0);
        // id update etmirik, bize product-u etmek lazimdir

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        when(productRepository.save(product))
                .thenReturn(product);

        // Act
        Product result = productService.updateProduct(1L, updatedProduct);

        // Assert

        assertEquals("New Laptop", result.getName());
        assertEquals(150.0, result.getPrice());

        verify(productRepository).findById(1L);
        verify(productRepository).save(product);
    }

    //------------------------------------------------------------

    @Test
    void deleteProduct_shouldCallDeleteById() {
        //arrange - TDD green testi ucun sonradan elave edilir

        Product product = new Product();
        product.setId(1L);

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        // Act
        productService.deleteProduct(1L);

        // Asssert
        verify(productRepository).deleteById(1L);
    }

    //------------------------------------------------------------

    @Test
        // for TDD

    void deleteProduct_shouldThrowResourceNotFoundException_whenProductDoesNotExist() {

        //Arrange

        when(productRepository.findById(99L))
                .thenReturn(Optional.empty());

        // ACT + Assert

        assertThrows(ResourceNotFoundException.class,
                () -> productService.deleteProduct(99L)
        ); //servise delete methodunda exception atmir deye ilk test fail/RED
        // sonra delete product metdouna service-de kicid duzelis, getproductbyid elave etmek exception almaq ucun
        // successfull delete testi deyismelidir, arrange elave edilir indi

    }
}
