package com.movlud.demo_project;

import com.movlud.demo_project.dto.ProductRequestDTO;
import com.movlud.demo_project.dto.ProductResponseDTO;
import com.movlud.demo_project.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service

public class ProductService {

    //final o deməkdir ki, repository bir dəfə verilir və sonra dəyişdirilə bilməz.
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository; // bunu niye elave etdik?

    public ProductService (ProductRepository productRepository, CategoryRepository categoryRepository){
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

//=================================================
    //1----------------------------------------

    public List<ProductResponseDTO> getAllProducts(){

        List<Product> products = productRepository.findAll(); // repository yalnız entity ilə işləyir, DTO-nun nə olduğunu bilmir. ona gore Product

        List<ProductResponseDTO> productResponseDTOs = new ArrayList<>();
        for (Product p : products){
           productResponseDTOs.add(convertToDTO(p));
        }
        return productResponseDTOs;
    }

    //2----------------------------------------
    public ProductResponseDTO getProductById(Long id) { // DTO qaytaran (client üçün). Əvvəlki adı: getProductDTOById
        Product product = findProductOrThrow(id); // birinci data baseden entity object tapiriq
        return convertToDTO(product); // sonra onu dto convert edib return edirik
    }

    //3----------------------------------------
    public ProductResponseDTO createProduct(ProductRequestDTO request) {

       // create / update ucun entity lazimdir, DTO-nu save etmek olmur - bax save hisseye
        Product product = new Product();

        // applyRequest(product, request);
        product.setName(request.getName());
        product.setPrice(request.getPrice());
        return convertToDTO(productRepository.save(product));
    }

    //4----------------------------------------
    public ProductResponseDTO updateProduct(Long id, ProductRequestDTO request) {
       // create / update ucun entity lazimdir, DTO-nu save etmek olmur
        Product existing = findProductOrThrow(id);//existing qutunun özü deyil, qutuya aparan ünvandır (göstərici) ve yeni product yaratmiriq , movcud olani cagiririq

        // applyRequest(existing, request); // applyRequest metoda həmin qutunun ünvanı(existing) verilir ve existing-e set edilir request-le gelen parametrler
        existing.setName(request.getName());
        existing.setPrice(request.getPrice());
        return convertToDTO(productRepository.save(existing));
    }


    public void deleteProduct(Long id) {

        findProductOrThrow(id); // bu TDD green testi ucun sonradan elave olundu  . ??????????????????????
        // CAVAB: Bu sətir "qoruyucu"dur: məhsul yoxdursa 404 atır, deleteById-ə çatmır.
        // Test 2 (..._whenProductDoesNotExist) bunun üçün yazıldı: əvvəl RED, bu sətir əlavə olundu → GREEN.
        // Sonra Test 1 (deleteProduct_shouldCallDeleteById) RED oldu, çünki anbar boş idi →
        // ona ARRANGE (new Product + when findById) əlavə etdik → yenə GREEN.
        productRepository.deleteById(id);
    }




    //=======================================
    //=========== private köməkçi metodlar (yalnız bu class daxilində) ===========

    private Product findProductOrThrow(Long id) { // entity qaytaran (daxili istifadə üçün). Əvvəlki adı: public getProductById
        // NIYE BUNLARDA ProductDTO type deyil? -> cunki create / update ucun entity lazimdir, DTO-nu save etmek olmur
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product tapılmadı: " + id));
    }

    //===========================================
    // Product Entity → ProductDTO çevrilməsi
    // Bu artıq mapping/transformation logic-dir.
    //Ona görə biz bunu Service-də saxlamışıq:

    private ProductResponseDTO convertToDTO(Product product) {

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
    /*
    create-də ona boş new Product() verilir və o, həmin product-ı doldurur.
     update-də ona DB-dən gələn mövcud product verilir və o, onun üzərinə yazır.
     */

}
