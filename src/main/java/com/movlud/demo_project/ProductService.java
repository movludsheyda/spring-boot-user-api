package com.movlud.demo_project;

import com.movlud.demo_project.dto.ProductRequestDTO;
import com.movlud.demo_project.dto.ProductResponseDTO;
import com.movlud.demo_project.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service

public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository; // categoryId ilə kateqoriyanı tapmaq üçün (bax NOTES.md → 9, bug 1)

    public ProductService (ProductRepository productRepository, CategoryRepository categoryRepository){
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

//=================================================
    //1----------------------------------------

    public List<ProductResponseDTO> getAllProducts(){

        List<Product> products = productRepository.findAll(); // repository yalnız entity ilə işləyir

        List<ProductResponseDTO> productResponseDTOs = new ArrayList<>();
        for (Product p : products){
           productResponseDTOs.add(convertToDTO(p));
        }
        return productResponseDTOs;
    }

    //2----------------------------------------
    public ProductResponseDTO getProductById(Long id) { // DTO qaytarır (client üçün)
        Product product = findProductOrThrow(id);
        return convertToDTO(product);
    }

    //3----------------------------------------
    public ProductResponseDTO createProduct(ProductRequestDTO request) {
        Product product = new Product(); // create: boş qutu (bax NOTES.md → 5)
        product.setName(request.getName());
        product.setPrice(request.getPrice());
        return convertToDTO(productRepository.save(product));
    }

    //4----------------------------------------
    public ProductResponseDTO updateProduct(Long id, ProductRequestDTO request) {
        Product existing = findProductOrThrow(id); // update: DB-dəki mövcud qutu
        existing.setName(request.getName());
        existing.setPrice(request.getPrice());
        return convertToDTO(productRepository.save(existing));
    }

    //5----------------------------------------
    public void deleteProduct(Long id) {
        findProductOrThrow(id); // qoruyucu: yoxdursa 404 (bax NOTES.md → 7, iki delete testi)
        productRepository.deleteById(id);
    }

    //=========== private köməkçi metodlar (yalnız bu class daxilində) ===========

    private Product findProductOrThrow(Long id) { // entity qaytarır, çünki save yalnız entity qəbul edir
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product tapılmadı: " + id));
    }

    private ProductResponseDTO convertToDTO(Product product) {

        ProductResponseDTO dto = new ProductResponseDTO();

        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setPrice(product.getPrice());

        if (product.getCategory() != null) { // category null ola bilər → NullPointerException-dan qoruyur
            dto.setCategoryName(product.getCategory().getName());
        }
        return dto;
    }

    // TODO (bug 1): create/update categoryId-ni nəzərə almır. Aşağıdakı köhnə applyRequest category hissəsini göstərir.
    /*
    private void applyRequest(Product product, ProductRequestDTO request) {
        product.setName(request.getName());
        product.setPrice(request.getPrice());
        Category category = null;

        if (request.getCategoryId() != null) {
            category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category tapılmadı: " + request.getCategoryId()));
        }
        product.setCategory(category);
    }
     */

}
