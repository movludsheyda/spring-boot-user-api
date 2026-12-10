package com.movlud.demo_project;

import com.movlud.demo_project.dto.ProductRequestDTO;
import com.movlud.demo_project.dto.ProductResponseDTO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/products")

public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService; // Spring ProductService obyektini özü verir
    }
//===================================================

    @GetMapping                              // GET /products
    public List<ProductResponseDTO> getAll() {  // client-ə entity yox, DTO gedir
        return productService.getAllProducts();
    }

    @GetMapping("/{id}")                      // GET /products/1
    public ProductResponseDTO getById(@PathVariable Long id) {
        return productService.getProductById(id);
    }

    // @Valid: RequestDTO-dakı qaydaları yoxlayır; pozulsa → 400 (bax NOTES.md → 6)
    @PostMapping                             // POST /products
    public ProductResponseDTO create(@Valid @RequestBody ProductRequestDTO request) {
        return productService.createProduct(request);
    }

    @PutMapping("/{id}")                      // PUT /products/1
    public ProductResponseDTO update(@PathVariable Long id, @Valid @RequestBody ProductRequestDTO request) {
        return productService.updateProduct(id, request);
    }

    @DeleteMapping("/{id}")                   // DELETE /products/1
    public void delete(@PathVariable Long id) {
        productService.deleteProduct(id);
    }
}
