package com.mycompany.productService.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductDTO {
    private Long idProduct;      // ID du produit
    private String name;          // Nom du produit
    private String description;   // Description du produit
    private Double price;            // Prix
    private int stockQuantity;   // Quantité en stock
    private Long categoryId;      // ID de la catégorie (pas l’objet complet)
}
