package com.movlud.demo_project.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

                        // Client-ə ötürüləcək məlumatı təmsil edir.

public class ProductResponseDTO {

    private Long id;
    private String name;
    private Double price;

    private String categoryName;  // Diqqet String categoryName, Category categoryName deyil ve ya Category category deyil
    // Product classda Category category-dir ve object inject olunur

}
