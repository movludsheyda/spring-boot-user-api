package com.movlud.demo_project;

import com.movlud.demo_project.dto.ProductResponseDTO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/products")

public class ProductController {
    private final ProductService productService;
    public ProductController(ProductService productService) {
        this.productService = productService;
    }
//===================================================

    @GetMapping                              // GET /products
    public List<ProductResponseDTO> getAll() {    // DIQQET ProductDTO tipinde toplayiriq productlari. cunki usere DTO informasiyasi besdi
        return productService.getAllProducts();
    }

    @GetMapping("/{id}")                      // GET /products/1
    public ProductResponseDTO getById(@PathVariable Long id) { // Burda da get olduguna gore usere DTO data retunr edirik
        return productService.getProductDTOById(id);
    }



    // Then @Valid in the Controller says: "Spring, when you create/update this Product
                                 // from the request body, validate it according to its constraints."

    @PostMapping                             // POST /products
    public Product create(@Valid @RequestBody Product product) {
        return productService.createProduct(product);
    }

    /*
constraint pozulursa:
@Valid
↓
validation failure
↓
MethodArgumentNotValidException
   */


    @PutMapping("/{id}")                      // PUT /products/1
    public Product update(@PathVariable Long id, @Valid @RequestBody Product product) { // !!!!!
        return productService.updateProduct(id, product);
    }

    @DeleteMapping("/{id}")                   // DELETE /products/1
    public void delete(@PathVariable Long id) {
        productService.deleteProduct(id);
    }
}