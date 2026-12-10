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
    @JoinColumn(name = "category_id") // products cədvəlindəki FK column-un adı
    private Category category; // owning side: FK-ni bu tərəf idarə edir (bax NOTES.md → 3)

}
