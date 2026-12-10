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

@ExtendWith(MockitoExtension.class)   // activate mockito annotations

public class ProductServiceTest {

    @Mock                                           // mock repository created
    private ProductRepository productRepository;

    @Mock                                           // mock repository created
    private CategoryRepository categoryRepository; // client categoryId göndərir → service həmin id ilə kateqoriyanı DB-də axtarmalıdır → bunun üçün categoryRepository lazımdır
// bu mock hec yerde deyesen istiade olunmadi bu classda niye bunu elave etdik ki?

    @InjectMocks                                     // it will inject to service
    private ProductService productService;

    //------------------------------------------------------------

    @Test
        // this is test class method
    void getProductById_shouldThrowResourceNotFoundException_whenProductDoesNotExist() {

        //Arrange
        // product yaradib yoxlamiriq, birbasa olmayan product id-ni yoxlayiriq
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
        ProductResponseDTO result = productService.getProductById(1L); // indi public metod DTO qaytarır

        // Assert
        assertEquals(1L, result.getId());
        assertEquals("Laptop", result.getName());
    }

    //------------------------------------------------------------

    @Test
    void createProduct_shouldSaveAndReturnProduct() {

        // Arrange
        ProductRequestDTO request = new ProductRequestDTO("Laptop", 1500.0, null);   // save ucun gondereceyik - clientden gelir

        Product savedProduct = new Product(); // repository-de(database-de) yer alir.
        savedProduct.setId(1L);
        savedProduct.setName("Laptop");
        savedProduct.setPrice(1500.0);

        when(productRepository.save(any(Product.class))) // hər hansı Product obyekti-save-ə hansı Product gəlsə də, savedProduct qaytar."
                .thenReturn(savedProduct);  // repositoryden save metodu cagrilanda oradaki obj(savedProduct) return et

        // Act
        ProductResponseDTO result = productService.createProduct(request);
        //client-e cavab gondermek ucun result obj yaradib ona repository save ile gelen obj menimsedir
        // (save metodu cagirmaq ucun serviceden createProduct metodunu birinci cagiririq,
        // cunki repository methodunu birbasa cagira bilmerik

        // Assert
        assertEquals(1L, result.getId());
        assertEquals("Laptop", result.getName());

        verify(productRepository).save(any(Product.class));

    }

    //------------------------------------------------------------

    @Test
    void updateProduct_shouldUpdateAndReturnProduct() {

        //Arrange
        ProductRequestDTO request = new ProductRequestDTO("New Laptop", 150.0, null);
        // client-dan gelen object - id olmur

        Product existingProduct = new Product(); // database-deki kohne object
        existingProduct.setId(1L);
        existingProduct.setName("Old Laptop");
        existingProduct.setPrice(100.0);
        // id update etmirik, bize product-u etmek lazimdir

        when(productRepository.findById(1L)) // findById ya getProductByID???
                .thenReturn(Optional.of(existingProduct));

        when(productRepository.save(existingProduct))
                .thenReturn(existingProduct);

        // Act
        ProductResponseDTO result = productService.updateProduct(1L, request);

        // Assert

        assertEquals("New Laptop", result.getName()); // köhnə → yeni dəyişdi?
        assertEquals(150.0, result.getPrice());

        verify(productRepository).findById(1L);
        verify(productRepository).save(existingProduct);
    }

    //------------------------------------------------------------

    @Test
    void deleteProduct_shouldCallDeleteById() {
        //arrange - TDD green testi ucun sonradan elave edilir

        Product product = new Product(); // bunu niye edirik? bu harda yaranir ? mock-da ya database-de
        // CAVAB: Nə DB-də, nə mock-da. Testin öz RAM-ında yaranan adi Java obyektidir.
        // deleteProduct əvvəlcə findProductOrThrow → findById(1L) çağırır.
        // Mock "bir şey" qaytarmalıdır, boş qaytarsa exception atılar və silmə olmaz.
        // Ona görə saxta məhsul düzəldib mock-a veririk: "1 soruşulsa, bunu ver".
        product.setId(1L);

        when(productRepository.findById(1L)) // findById???? bu method hardadir? service classda gore bilmirem, repository-nin hazir metodudur?
                // CAVAB: Bəli, hazır metoddur. ProductRepository extends JpaRepository<Product, Long>
                // → findById, findAll, save, deleteById pulsuz gəlir (IntelliJ: Cmd+B → CrudRepository).
                // Service-də deleteProduct-un içində yox, findProductOrThrow-un içində çağırılır.
                .thenReturn(Optional.of(product));

        // Act
        productService.deleteProduct(1L);

        // Assert
        verify(productRepository).deleteById(1L);
    }


    @Test
        // for TDD
    void deleteProduct_shouldThrowResourceNotFoundException_whenProductDoesNotExist() {

        //Arrange
        // when(...) ilə yalnız mock olunan obyektin metodunu təyin edirik.
        // Mock olunan obyekt productRepository-dir, productService isə əsl obyektdir.

        when(productRepository.findById(99L)) // niye bunu edirik/ zaten bu object yoxdursa
                .thenReturn(Optional.empty());
        /*Silmirik, testin bütün mənası elə budur.
        Test yoxlayır ki, service olmayan obyekti silməyə icazə vermir və 404 atır.
        Testin adı da bunu deyir: ...shouldThrow...whenDoesNotExist.

         */

        // ACT + Assert

        assertThrows(ResourceNotFoundException.class,
                () -> productService.deleteProduct(99L) // olmayan objecti nece silirik?

                /*Mock əsl DB deyil, boş bir saxta anbardır. Bu sətirlə "dünyanı" açıq təsvir edirik: "DB-də 99 nömrəli obyekt yoxdur."
                Mockito default olaraq da boş Optional qaytarır, yəni test bu sətir olmadan da keçər.
                Amma bu sətirlə test oxunaqlı olur: hekayənin bir cümləsidir.
                 */

        ); //servise delete methodunda exception atmir deye ilk test fail/RED
        // sonra delete product metdouna service-de kicid duzelis, getproductbyid elave etmek exception almaq ucun
        // successfull delete testi deyismelidir, arrange elave edilir indi

    }
}
