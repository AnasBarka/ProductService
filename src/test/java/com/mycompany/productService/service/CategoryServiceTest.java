package com.mycompany.productService.service;

import com.mycompany.productService.dao.impl.CategoryDAO;
import com.mycompany.productService.dto.CategoryDTO;
import com.mycompany.productService.entity.Category;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * TEST UNITAIRE DU CategoryService
 *
 * On utilise uniquement Mockito pour tout isoler :
 * - Pas de base de données (pas de H2)
 * - On teste uniquement la logique métier du service
 */

@ExtendWith(MockitoExtension.class)
public class CategoryServiceTest {

    @Mock
    private CategoryDAO categoryDAO;

    @InjectMocks
    private CategoryService categoryService;

    private Category category;
    private CategoryDTO dto;

    @BeforeEach
    void setUp() {

        // Catégorie fictive pour les tests
        category = Category.builder()
                .idCategory(1L)
                .name("Informatique")
                .description("Catégorie pour les produits high-tech")
                .build();

        // DTO fictif correspondant
        dto = CategoryDTO.builder()
                .idCategory(1L)
                .name("Informatique")
                .description("Catégorie pour les produits high-tech")
                .build();
    }

    // =========================================================================
    // TEST : addCategory()
    // =========================================================================
    @Test
    void testAddCategory() {

        // On simule la sauvegarde : DAO renvoie l'entité
        when(categoryDAO.save(any(Category.class))).thenReturn(category);

        // Appel de la méthode du service
        CategoryDTO result = categoryService.addCategory(dto);

        // Vérifications
        assertNotNull(result);
        assertEquals("Informatique", result.getName());

        // Vérification que save a bien été appelé
        verify(categoryDAO).save(any(Category.class));
    }

    // =========================================================================
    // TEST : updateCategory()
    // =========================================================================
    @Test
    void testUpdateCategory() {

        // On simule que la catégorie existe
        when(categoryDAO.findById(1L)).thenReturn(Optional.of(category));
        // On simule la sauvegarde
        when(categoryDAO.save(any(Category.class))).thenReturn(category);

        CategoryDTO updated = categoryService.updateCategory(dto);

        assertNotNull(updated);
        assertEquals("Informatique", updated.getName());
        assertEquals("Catégorie pour les produits high-tech", updated.getDescription());

        verify(categoryDAO).findById(1L);
        verify(categoryDAO).save(any(Category.class));
    }

    @Test
    void testUpdateCategory_NotFound() {

        // Category inexistante
        when(categoryDAO.findById(1L)).thenReturn(Optional.empty());

        // Le service doit lancer une exception
        assertThrows(RuntimeException.class,
                () -> categoryService.updateCategory(dto));

        verify(categoryDAO).findById(1L);
        verify(categoryDAO, never()).save(any());
    }

    // =========================================================================
    // TEST : deleteCategory()
    // =========================================================================
    @Test
    void testDeleteCategory() {

        when(categoryDAO.existsById(1L)).thenReturn(true);

        categoryService.deleteCategory(1L);

        verify(categoryDAO).deleteById(1L);
    }

    @Test
    void testDeleteCategory_NotFound() {

        when(categoryDAO.existsById(1L)).thenReturn(false);

        assertThrows(RuntimeException.class,
                () -> categoryService.deleteCategory(1L));

        verify(categoryDAO, never()).deleteById(any());
    }

    // =========================================================================
    // TEST : getAllCategories()
    // =========================================================================
    @Test
    void testGetAllCategories() {

        when(categoryDAO.findAll()).thenReturn(List.of(category));

        List<CategoryDTO> list = categoryService.getAllCategories();

        assertEquals(1, list.size());
        assertEquals("Informatique", list.get(0).getName());

        verify(categoryDAO).findAll();
    }
}
