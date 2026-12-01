package com.movlud.demo_project;

// only name and email, not id


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor


public class UserRequestDTO {

    private  String name;
    private String email;
}
