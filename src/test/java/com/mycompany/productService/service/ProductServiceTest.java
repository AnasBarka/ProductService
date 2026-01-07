package com.mycompany.productService.service;

import com.mycompany.productService.dao.impl.CategoryDAO;
import com.mycompany.productService.dao.impl.ProductDAO;
import com.mycompany.productService.dto.ProductDTO;
import com.mycompany.productService.entity.Category;
import com.mycompany.productService.entity.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * TEST UNITAIRE DU ProductService
 *
 * Ce test utilise UNIQUEMENT Mockito, aucun accès BD (pas de H2).
 * On teste uniquement la logique métier du ProductService.
 */

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    @Mock
    private ProductDAO productDAO;

    @Mock
    private CategoryDAO categoryDAO;

    @InjectMocks
    private ProductService productService;

    private Category category;
    private Product product;
    private ProductDTO dto;

    @BeforeEach
    void setUp() {

        // Catégorie fictive pour les tests
        category = new Category();
        category.setIdCategory(10L);
        category.setName("Informatique");

        // Produit fictif
        product = Product.builder()
                .idProduct(1L)
                .name("Écran PC")
                .description("Écran 27 pouces")
                .price(249.99)
                .stockQuantity(50)
                .category(category)
                .build();

        // DTO correspondant
        dto = ProductDTO.builder()
                .idProduct(1L)
                .name("Écran PC")
                .description("Écran 27 pouces")
                .price(249.99)
                .stockQuantity(50)
                .categoryId(10L)
                .build();
    }

    // =========================================================================
    // TEST : addProduct()
    // =========================================================================
    @Test
    void testAddProduct() {

        // La catégorie existe
        when(categoryDAO.findById(10L)).thenReturn(Optional.of(category));

        // On simule la sauvegarde du produit
        when(productDAO.save(any(Product.class))).thenReturn(product);

        ProductDTO result = productService.addProduct(dto);

        assertNotNull(result);
        assertEquals("Écran PC", result.getName());
        assertEquals(10L, result.getCategoryId());

        // Vérification que la catégorie a été recherchée
        verify(categoryDAO).findById(10L);
        // Vérification de la sauvegarde
        verify(productDAO).save(any(Product.class));
    }

    // =========================================================================
    // TEST : updateProduct()
    // =========================================================================
    @Test
    void testUpdateProduct() {

        // Le produit existe
        when(productDAO.findById(1L)).thenReturn(Optional.of(product));
        // La catégorie existe
        when(categoryDAO.findById(10L)).thenReturn(Optional.of(category));
        // Le save renvoie le produit mis à jour
        when(productDAO.save(any(Product.class))).thenReturn(product);

        ProductDTO updated = productService.updateProduct(dto);

        assertNotNull(updated);
        assertEquals("Écran PC", updated.getName());

        verify(productDAO).findById(1L);
        verify(categoryDAO).findById(10L);
        verify(productDAO).save(any(Product.class));
    }

    // =========================================================================
    // TEST : deleteProduct()
    // =========================================================================
    @Test
    void testDeleteProduct() {
        // Le produit existe
        when(productDAO.existsById(1L)).thenReturn(true);

        productService.deleteProduct(1L);

        // Vérifie que la suppression a bien eu lieu
        verify(productDAO).deleteById(1L);
    }

    @Test
    void testDeleteProduct_NotFound() {

        when(productDAO.existsById(1L)).thenReturn(false);

        assertThrows(RuntimeException.class, () -> productService.deleteProduct(1L));

        verify(productDAO, never()).deleteById(any());
    }

    // =========================================================================
    // TEST : getAllProducts()
    // =========================================================================
    @Test
    void testGetAllProducts() {

        when(productDAO.findAll()).thenReturn(List.of(product));

        List<ProductDTO> list = productService.getAllProducts();

        assertEquals(1, list.size());
        assertEquals("Écran PC", list.get(0).getName());

        verify(productDAO).findAll();
    }

    // =========================================================================
    // TEST : getProductsByCategory()
    // =========================================================================
    @Test
    void testGetProductsByCategory() {

        when(categoryDAO.existsById(10L)).thenReturn(true);
        when(productDAO.findAllByCategoryId(10L)).thenReturn(List.of(product));

        List<ProductDTO> list = productService.getProductsByCategory(10L);

        assertEquals(1, list.size());
        assertEquals(10L, list.get(0).getCategoryId());

        verify(categoryDAO).existsById(10L);
        verify(productDAO).findAllByCategoryId(10L);
    }

    // =========================================================================
    // TEST : decreaseStock()
    // =========================================================================
    @Test
    void testDecreaseStock() {

        when(productDAO.findById(1L)).thenReturn(Optional.of(product));

        productService.decreaseStock(1L, 10);

        assertEquals(40, product.getStockQuantity()); // 50 - 10

        verify(productDAO).findById(1L);
    }

    @Test
    void testDecreaseStock_NotEnough() {

        when(productDAO.findById(1L)).thenReturn(Optional.of(product));

        assertThrows(RuntimeException.class,
                () -> productService.decreaseStock(1L, 100));

        assertEquals(50, product.getStockQuantity()); // pas modifié
    }
}
