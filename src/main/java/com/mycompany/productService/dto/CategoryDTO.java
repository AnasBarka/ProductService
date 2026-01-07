package com.mycompany.productService.dto;

import lombok.*;
@Getter
@Setter
@NoArgsConstructor      // Génère un constructeur vide
@AllArgsConstructor     // Génère un constructeur avec tous les champs
@Builder
public class CategoryDTO {
    private Long idCategory;   // ID de la catégorie
    private String name;        // Nom de la catégorie
    private String description; // Description de la catégorie
}
