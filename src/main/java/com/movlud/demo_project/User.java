package com.movlud.demo_project;

                                      // Database-dəki məlumatı təmsil edir.
                                     // data sinfidir - istifadecinin nece goruneceyini mueyyen edir

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

//========================================================
@Entity// bu sinif bazada bir cedvele uygundur
@Table(name = "users") // CREATE TABLE users()

@Getter  // lombok - avtomatik getter metodları yaradır
@Setter  // lombok - avtomatik setter metodları yaradır
@NoArgsConstructor   // JPA üçün mütləqdir: Hibernate obyekti boş konstruktorla yaradır
// @Data yox: entity-lərdə hamısında eyni qayda. @Data DTO-larda qalır.

public class User {

    @Id    // Primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto_increment
    private Long id;

    private  String name; // name VARCHAR(255)
    private String email; // email VARCHAR(255)

}