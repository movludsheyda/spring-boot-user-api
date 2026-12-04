package com.movlud.demo_project;

import com.movlud.demo_project.dto.ProductRequestDTO;
import com.movlud.demo_project.dto.ProductResponseDTO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/products")

public class ProductController {
    private final ProductService productService; //controller service-i istifadə edecek

    public ProductController(ProductService productService) {
        this.productService = productService; // Spring ProductService obyektini controller-ə verəcək
    }
//===================================================

    @GetMapping                              // GET /products
    public List<ProductResponseDTO> getAll() {  // DIQQET ProductResponseDTO tipinde toplayiriq productlari. cunki client-a DTO informasiyasi besdi
        return productService.getAllProducts();
    }

    @GetMapping("/{id}")                      // GET /products/1
    public ProductResponseDTO getById(@PathVariable Long id) { // Burda da get olduguna gore usere DTO data retunr edirik
        return productService.getProductDTOById(id); // niye DTO? niye getAllProducts kimi oldugu kimi qalmir??
    }



    // Then @Valid in the Controller says: "Spring, when you create/update this Product
                                 // from the request body, validate it according to its constraints."

    @PostMapping                             // POST /products
    public ProductResponseDTO create(@Valid @RequestBody ProductRequestDTO request) {
        return productService.createProduct(request);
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
    public ProductResponseDTO update(@PathVariable Long id, @Valid @RequestBody ProductRequestDTO request) { // !!!!!
        return productService.updateProduct(id, request);
    }

    @DeleteMapping("/{id}")                   // DELETE /products/1
    public void delete(@PathVariable Long id) {
        productService.deleteProduct(id);
    }
}