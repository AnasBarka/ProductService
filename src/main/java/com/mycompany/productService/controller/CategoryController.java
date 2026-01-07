package com.mycompany.productService.controller;

import com.mycompany.productService.dto.CategoryDTO;
import com.mycompany.productService.service.CategoryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;

    // Injection du service par constructeur
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    /**
     * GET /categories
     * Récupérer toutes les catégories sous forme de DTO
     */
    @GetMapping
    public List<CategoryDTO> getAllCategories() {
        return categoryService.getAllCategories();
    }

    /**
     * POST /categories
     * Ajouter une nouvelle catégorie
     * Exemple JSON :
     * {
     *   "name": "PC",
     *   "description": "Ordinateurs portables"
     * }
     */
    @PostMapping
    public CategoryDTO addCategory(@RequestBody CategoryDTO categoryDTO) {
        return categoryService.addCategory(categoryDTO);
    }

    /**
     * PUT /categories/{id}
     * Mettre à jour une catégorie existante
     */
    @PutMapping("/{id}")
    public CategoryDTO updateCategory(
            @PathVariable Long id,
            @RequestBody CategoryDTO categoryDTO
    ) {
        // On force l'ID de l'URL pour éviter des incohérences
        categoryDTO.setIdCategory(id);
        return categoryService.updateCategory(categoryDTO);
    }

    /**
     * DELETE /categories/{id}
     * Supprimer une catégorie
     */
    @DeleteMapping("/{id}")
    public void deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
    }
}
