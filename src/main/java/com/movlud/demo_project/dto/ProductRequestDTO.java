package com.movlud.demo_project.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class ProductRequestDTO {

    @NotBlank(message = "Product name cannot be blank")
    @Size(min = 3, max = 50, message = "Product name must be between 3 and 50 characters")
    private String name;

    @NotNull(message = "Price is required")
    @Positive(message = "Price must be positive")
    private Double price;

    private Long categoryId; // ?? bizde Product entity-de Long id var. bu odur?
    /* Xeyr. Bu, Category-nin id-sidir. Məsələn, client belə göndərir:
       { "name": "Laptop", "price": 1500, "categoryId": 2 }

     Mənası: "Bu product-ı id-si 2 olan kateqoriyaya bağla."
     Product-ın öz id-si isə request-də ümumiyyətlə yoxdur, onu DB yaradır.
     */

    // private String categoryName; burda ehiyac yoxdu?
    /*
     Request-də lazım deyil, çünki:
     id unikaldır, ad isə təkrarlana və ya səhv yazıla bilər ("electronics" ilə "Electronics" fərqli sayılar).
      Service id ilə categoryRepository.findById(...) çağırıb kateqoriyanı tapacaq.

      categoryName isə Response-da var, çünki client-ə oxunaqlı ad göstərmək lazımdır.
      Qayda belədir: client-dən id gəlir, client-ə ad gedir.
    */

    // client niye id gonderir ki? category id gonderen client niye userRequest-de user id gondemrir ve ya ele Product id gondermir???
}// ve umumiyyetle cliente niye id veririk?????
