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

    private String categoryName;  // obyekt (Category) yox, yalnız ad: sonsuz loop olmasın (bax NOTES.md → 4)

}
