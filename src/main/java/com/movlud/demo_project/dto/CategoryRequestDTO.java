package com.movlud.demo_project.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class CategoryRequestDTO {

    @NotBlank (message = "name can not be null, empty and blank")
    @Size (min=3, max=50, message = "name's size must be min 3 and max 50")
    private String name;
}
