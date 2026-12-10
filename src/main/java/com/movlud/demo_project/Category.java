package com.movlud.demo_project;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;


@Entity
@Table(name= "categories")

@Getter
@Setter
@NoArgsConstructor   // JPA üçün mütləqdir: Hibernate obyekti boş konstruktorla yaradır
// @Data yox: toString/equals/hashCode Product <-> Category arasında sonsuz dövrə yaradır (StackOverflowError)

public class Category {

    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    // inverse side: əlaqəni Product.category field-i idarə edir (bax NOTES.md → 3)
    @OneToMany (mappedBy = "category") // "category" = Product class-ındakı Java field-in adı
    private List<Product> products;
}
