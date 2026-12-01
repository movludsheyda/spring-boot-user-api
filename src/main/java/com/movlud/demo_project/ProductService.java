package com.movlud.demo_project;

import com.movlud.demo_project.dto.ProductResponseDTO;
import com.movlud.demo_project.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProductService {
    private final ProductRepository productRepository;
    public ProductService (ProductRepository productRepository){
        this.productRepository = productRepository;
    }
//=================================================

    public List<ProductResponseDTO> getAllProducts(){

        List<Product> products = productRepository.findAll(); // repository yalnız entity ilə işləyir, DTO-nun nə olduğunu bilmir. ona gore Product

        List<ProductResponseDTO> productResponseDTOs = new ArrayList<>();
        for (Product p : products){
           ProductResponseDTO d = convertToDTO(p);
           productResponseDTOs.add(d);   // add
        }
        return productResponseDTOs;
    }

    public ProductResponseDTO getProductDTOById(Long id) {
        Product product = getProductById(id);
        return convertToDTO(product);
    }

    public Product getProductById(Long id) { // NIYE BUNLARDA ProductDTO type deyil????????
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product tapılmadı: " + id));
    }

    public Product createProduct(Product product) {
        return productRepository.save(product);
    }

    public Product updateProduct(Long id, Product updatedProduct) {
        Product existing = getProductById(id);
        existing.setName(updatedProduct.getName());
        existing.setPrice(updatedProduct.getPrice());   // Product-da: name + price
        return productRepository.save(existing);          // JPA dərsi: save() lazım! ???????????????????
    }

    public void deleteProduct(Long id) {

        getProductById(id); // bu TDD green testi ucun sonradan elave olundu  . ??????????????????????
        productRepository.deleteById(id);
    }


    //===========================================
    // Product Entity → ProductDTO çevrilməsi
    // Bu artıq mapping/transformation logic-dir.
    //Ona görə biz bunu Service-də saxlamışıq:

    public ProductResponseDTO convertToDTO(Product product) {

        ProductResponseDTO dto = new ProductResponseDTO();

        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setPrice(product.getPrice());
        if (product.getCategory() != null) {  // NIYE BUNU IF ILE YOXLAYIRIQ??
            dto.setCategoryName(product.getCategory().getName());
        }
        return dto;
    }
/* cvb: Product-ın category-si null ola bilər.
null.getName() isə NullPointerException verir.
if olmasa, kateqoriyasız bir product bütün getAllProducts()-i çökdürər.
 */

}
