package com.mycompany.productService.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idProduct;

    private String name;
    private String description;
    private Double price;
    private int stockQuantity;

    @ManyToOne
    @JoinColumn(name = "id_category", nullable = false)
    private Category category;
}

