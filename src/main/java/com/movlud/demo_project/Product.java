package com.movlud.demo_project;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Entity
@Table(name="products")               // Database-dəki məlumatı təmsil edir.

@Getter
@Setter
@NoArgsConstructor   // JPA üçün mütləqdir: Hibernate obyekti boş konstruktorla yaradır
// @Data yox: toString/equals/hashCode Product <-> Category arasında sonsuz dövrə yaradır (StackOverflowError)

public class Product {

    @Id
    @GeneratedValue
    private Long id;

    private String name;
    private Double price;

    @ManyToOne
    @JoinColumn(name = "category_id") // DB-de products table-da foreign key var, o column-un adini gosterir
    private Category category; // look at category class

    // relationshipin OWINING SIDE-i - DB-deki FK-ni idare edir
    //FK hansı tərəfdədirsə, çox vaxt owning side həmin tərəf olur.
    //Owning side” o demək deyil ki, Product Category-nin sahibidir. Bu yalnız JPA relationship mapping terminidir.

}
