package com.movlud.demo_project;

import com.movlud.demo_project.dto.ProductRequestDTO;
import com.movlud.demo_project.dto.ProductResponseDTO;
import com.movlud.demo_project.exception.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service

public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository; // categoryId ilə kateqoriyanı tapmaq üçün

    public ProductService (ProductRepository productRepository, CategoryRepository categoryRepository){
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

//=================================================
    //1----------------------------------------

    public List<ProductResponseDTO> getAllProducts(){

        List<Product> products = productRepository.findAll(); // repository yalnız entity(Product) ilə işləyir

        List<ProductResponseDTO> productResponseDTOs = new ArrayList<>();
        for (Product p : products){
           productResponseDTOs.add(convertToDTO(p));
        }
        log.debug("Found {} products", productResponseDTOs.size()); // siyahıda 3 product varsa → 3
        return productResponseDTOs;
    }

    //2----------------------------------------
    public ProductResponseDTO getProductById(Long id) { // DTO qaytarır (client üçün)
        Product product = findProductOrThrow(id); // findById() or throw
        log.debug("Product found, id={}", id);
        return convertToDTO(product);
    }
    // getAllProducts-dan fərqi: list yox, bir product; id yoxdursa throw

    //3----------------------------------------
    public ProductResponseDTO createProduct(ProductRequestDTO request) {
        Product product = new Product(); // create: boş qutu (bax NOTES.md → 5)
        product.setName(request.getName());
        product.setPrice(request.getPrice());
        setCategoryFromRequest(product, request.getCategoryId()); // categoryId → Category (bax NOTES.md → 9, bug 1)
        Product saved = productRepository.save(product);
        log.info("Product created, id={}", saved.getId()); // id hazir yoxdu, get ile cagiririq
        return convertToDTO(saved);
    }

    //4----------------------------------------
    public ProductResponseDTO updateProduct(Long id, ProductRequestDTO request) {
        Product existing = findProductOrThrow(id); // update: DB-dəki mövcud qutu
        existing.setName(request.getName());
        existing.setPrice(request.getPrice());
        setCategoryFromRequest(existing, request.getCategoryId());

        Product saved = productRepository.save(existing);
        log.info("Product updated, id={}", saved.getId());
        return convertToDTO(saved);
    }
    // create-den ferqi tekce request alib NEW etmir. request ve id alib findById ile basada axtarir.

    //5----------------------------------------
    public void deleteProduct(Long id) {
        findProductOrThrow(id); // var? yoxdursa → 404, aşağı sətrə çatmır (bax NOTES.md → 7, iki delete testi)
        productRepository.deleteById(id); // var oldugu halda bu setire kecir ve delete edir
        log.info("Product deleted, id={}", id);
    }


    //===========================================================================
    //=========== private köməkçi metodlar (yalnız bu class daxilində) ===========

    private Product findProductOrThrow(Long id) { // entity qaytarır, çünki save yalnız entity qəbul edir
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product tapılmadı: " + id));
    }

    private Category findCategoryOrThrow(Long id) { // findProductOrThrow-un eynisi, Category üçün
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category tapılmadı: " + id));
    }

    private void setCategoryFromRequest(Product product, Long categoryId) {
        Category category = null; // categoryId gəlməyibsə, product kateqoriyasız qalır
        if (categoryId != null) {
            category = findCategoryOrThrow(categoryId); // id var, amma DB-də yoxdursa → 404
        }
        product.setCategory(category);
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
}
