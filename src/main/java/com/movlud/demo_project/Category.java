package com.movlud.demo_project;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


@Entity
@Table(name= "categories")

@Data
@AllArgsConstructor
@NoArgsConstructor

public class Category {

    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    // Category inverse side-dir - relationshipi ozu idare etmir - qarsi terefi gosteerir
    // category_id column-u Category table-dəki category column ilə map et
    @OneToMany (mappedBy = "category") // bu category Product class-daki Java field(private Category category) adidir
                                       // bu relationship-i mən idarə etmirəm, Product class-indakı `category` field-i idarə edir demekdi
    private List<Product> products;
}
