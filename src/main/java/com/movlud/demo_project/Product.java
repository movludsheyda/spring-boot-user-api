package com.movlud.demo_project;

import jakarta.persistence.*;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Entity
@Table(name="products")               // Database-dəki məlumatı təmsil edir.

@Data
@AllArgsConstructor
@NoArgsConstructor

public class Product {

    @Id
    @GeneratedValue
    private Long id;

    @NotBlank (message = "Product name cannot be blank")
    @Size(min = 3, max = 50, message = "Product name must be between 3 and 50 character")
    private String name;

    @NotNull (message =  "Price is required")
    @Positive (message = "Price must be positive")
    private Double price;

    // relationshipin OWINING SIDE-i - DB-deki FK-ni idare edir
    //FK hansı tərəfdədirsə, çox vaxt owning side həmin tərəf olur.
    //Owning side” o demək deyil ki, Product Category-nin sahibidir. Bu yalnız JPA relationship mapping terminidir.
    @ManyToOne
    @JoinColumn(name = "category_id") // DB-de products table-da foreign key var, o column-un adini gosterir
    private Category category; // look at category class

}
