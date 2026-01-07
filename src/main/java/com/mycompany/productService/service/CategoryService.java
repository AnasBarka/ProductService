package com.mycompany.productService.service;

import com.mycompany.productService.dao.impl.CategoryDAO;
import com.mycompany.productService.dto.CategoryDTO;
import com.mycompany.productService.entity.Category;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryService {

    private final CategoryDAO categoryDAO;

    // Injection du DAO (et non plus du repository)
    public CategoryService(CategoryDAO categoryDAO) {
        this.categoryDAO = categoryDAO;
    }

    // =========================================================================
    // AJOUTER UNE CATÉGORIE
    // =========================================================================
    public CategoryDTO addCategory(CategoryDTO dto) {
        // Convertir DTO -> Entity
        Category category = mapToEntity(dto);
        // Sauvegarde en base via DAO
        Category saved = categoryDAO.save(category);
        // Conversion Entity -> DTO pour retourner proprement l'objet
        return mapToDTO(saved);
    }

    // =========================================================================
    // METTRE À JOUR UNE CATÉGORIE
    // =========================================================================
    public CategoryDTO updateCategory(CategoryDTO dto) {
        // Vérifier que la catégorie existe via DAO
        Category existing = categoryDAO.findById(dto.getIdCategory())
                .orElseThrow(() -> new RuntimeException("Category not found"));
        // La méthode orElseThrow lance une exception si l'Optional est vide
        // Mise à jour des champs
        existing.setName(dto.getName());
        existing.setDescription(dto.getDescription());
        // Sauvegarder les modifications via DAO
        Category updated = categoryDAO.save(existing);
        // Retourner le DTO mis à jour
        return mapToDTO(updated);
    }

    // =========================================================================
    // SUPPRIMER UNE CATÉGORIE
    // =========================================================================
    public void deleteCategory(Long id) {
        if (!categoryDAO.existsById(id)) {
            throw new RuntimeException("Category not found");
        }
        categoryDAO.deleteById(id);
    }

    // =========================================================================
    // OBTENIR TOUTES LES CATÉGORIES
    // =========================================================================
    public List<CategoryDTO> getAllCategories() {
        List<Category> categories = categoryDAO.findAll();
        // Convertir chaque entity -> DTO
        return categories.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // =========================================================================
    // 🎯 MÉTHODES MAPPER : DTO <-> ENTITY
    // =========================================================================

    private Category mapToEntity(CategoryDTO dto) {
        return Category.builder()
                .idCategory(dto.getIdCategory())
                .name(dto.getName())
                .description(dto.getDescription())
                .build();
    }

    private CategoryDTO mapToDTO(Category category) {
        return CategoryDTO.builder()
                .idCategory(category.getIdCategory())
                .name(category.getName())
                .description(category.getDescription())
                .build();
    }
}
