package com.movlud.demo_project.dto;

// only name and email, not id


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor


public class UserRequestDTO {

    @NotBlank(message = "Name cannot be blank")
    @Size(min = 2, max = 50, message = "Name must be between 2 and 50 characters")
    private  String name;

    @NotBlank(message = "Email cannot be blank")
    @Email(message = "Email format is invalid") // @Email boş dəyəri (null) keçərli sayır. Ona görə boşluğu ayrıca @NotBlank yoxlayır.
    private String email;
}
