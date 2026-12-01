package com.movlud.demo_project;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class UserDTO {

    private Long id;  //
    private  String name; // name VARCHAR(255)
    private String email; // email VARCHAR(255)
}
