package com.mycompany.productService.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.productService.dto.ProductDTO;
import com.mycompany.productService.entity.Category;
import com.mycompany.productService.repository.CategoryRepository;
import com.mycompany.productService.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * TEST D'INTEGRATION POUR PRODUCTCONTROLLER
 * ------------------------------------------------------
 * - Utilise ta vraie base MySQL
 * - @Transactional : rollback après chaque test
 * - Vérifie TOUS les endpoints REST du ProductController
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@ActiveProfiles("test")
public class ProductControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryRepository categoryRepository;

    private ProductDTO product;
    private Category category1;
    private Category category2;

    @BeforeEach
    void setup() {
        // Créer les catégories nécessaires
        category1 = Category.builder()
                .name("Electronics")
                .description("Appareils électroniques")
                .build();
        category1 = categoryRepository.save(category1);

        category2 = Category.builder()
                .name("Phones")
                .description("Téléphones et accessoires")
                .build();
        category2 = categoryRepository.save(category2);

        // Créer un produit lié à category1
        product = ProductDTO.builder()
                .name("Laptop")
                .description("Portable")
                .price(999.0)
                .stockQuantity(10)
                .categoryId(category1.getIdCategory())
                .build();

        product = productService.addProduct(product);
    }

    // ----------------------------------------------------
    // GET /products
    // ----------------------------------------------------
    @Test
    void testGetAllProducts() throws Exception {
        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    // ----------------------------------------------------
    // GET /products/{id}
    // ----------------------------------------------------
    @Test
    void testGetProductById() throws Exception {
        mockMvc.perform(get("/products/" + product.getIdProduct()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Laptop"))
                .andExpect(jsonPath("$.price").value(999.0));
    }

    // ----------------------------------------------------
    // POST /products
    // ----------------------------------------------------
    @Test
    void testCreateProduct() throws Exception {
        ProductDTO newProduct = ProductDTO.builder()
                .name("Phone")
                .description("Smartphone")
                .price(499.0)
                .stockQuantity(15)
                .categoryId(category2.getIdCategory())
                .build();

        String json = objectMapper.writeValueAsString(newProduct);

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Phone"))
                .andExpect(jsonPath("$.price").value(499.0));
    }

    // ----------------------------------------------------
    // PUT /products/{id}
    // ----------------------------------------------------
    @Test
    void testUpdateProduct() throws Exception {
        product.setPrice(899.0);

        String json = objectMapper.writeValueAsString(product);

        mockMvc.perform(put("/products/" + product.getIdProduct())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(899.0));
    }

    // ----------------------------------------------------
    // GET /products/category/{categoryId}
    // ----------------------------------------------------
    @Test
    void testGetProductsByCategory() throws Exception {
        mockMvc.perform(get("/products/category/" + category1.getIdCategory()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].categoryId").value(category1.getIdCategory()));
    }

    // ----------------------------------------------------
    // POST /products/{id}/decreaseStock
    // ----------------------------------------------------
    @Test
    void testDecreaseStock() throws Exception {
        mockMvc.perform(post("/products/" + product.getIdProduct() + "/decreaseStock")
                        .param("quantity", "3"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/products/" + product.getIdProduct()))
                .andExpect(jsonPath("$.stockQuantity").value(7)); // 10 - 3
    }

    // ----------------------------------------------------
    // DELETE /products/{id}
    // ----------------------------------------------------
    @Test
    void testDeleteProduct() throws Exception {
        mockMvc.perform(delete("/products/" + product.getIdProduct()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/products/" + product.getIdProduct()))
                .andExpect(status().isNotFound());
    }
}
