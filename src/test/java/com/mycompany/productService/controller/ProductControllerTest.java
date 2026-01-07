package com.mycompany.productService.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.productService.dto.ProductDTO;
import com.mycompany.productService.service.ProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * TEST UNITAIRE DU ProductController
 * ------------------------------------------------------
 * Objectif : tester les endpoints REST du controller
 * sans toucher à la base de données.
 */

@ExtendWith(SpringExtension.class)
@WebMvcTest(ProductController.class)
public class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @Autowired
    private ObjectMapper objectMapper;

    // ==============================================================
    // TEST GET /products
    // ==============================================================
    @Test
    void testGetAllProducts() throws Exception {

        Mockito.when(productService.getAllProducts())
                .thenReturn(List.of(
                        new ProductDTO(1L, "PC", "Portable", 1200.0, 10, 1L),
                        new ProductDTO(2L, "Téléphone", "Smartphone", 800.0, 20, 2L)
                ));

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("PC"))
                .andExpect(jsonPath("$[1].name").value("Téléphone"));
    }

    // ==============================================================
    // TEST POST /products
    // ==============================================================
    @Test
    void testAddProduct() throws Exception {

        ProductDTO input = new ProductDTO(null, "PC", "Portable", 999.0, 12, 1L);
        ProductDTO output = new ProductDTO(1L, "PC", "Portable", 999.0, 12, 1L);

        Mockito.when(productService.addProduct(any(ProductDTO.class)))
                .thenReturn(output);

        mockMvc.perform(
                        post("/products")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(input))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idProduct").value(1));
    }

    // ==============================================================
    // TEST PUT /products/{id}
    // ==============================================================
    @Test
    void testUpdateProduct() throws Exception {

        ProductDTO input = new ProductDTO(null, "PC Gamer", "RTX 4090", 3000.0, 5, 1L);
        ProductDTO output = new ProductDTO(1L, "PC Gamer", "RTX 4090", 3000.0, 5, 1L);

        Mockito.when(productService.updateProduct(any(ProductDTO.class)))
                .thenReturn(output);

        mockMvc.perform(
                        put("/products/1")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(input))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idProduct").value(1))
                .andExpect(jsonPath("$.name").value("PC Gamer"));
    }

    // ==============================================================
    // TEST DELETE /products/{id}
    // ==============================================================
    @Test
    void testDeleteProduct() throws Exception {

        mockMvc.perform(delete("/products/1"))
                .andExpect(status().isOk());

        Mockito.verify(productService).deleteProduct(1L);
    }

    // ==============================================================
    // TEST GET /products/category/{id}
    // ==============================================================
    @Test
    void testGetProductsByCategory() throws Exception {

        Mockito.when(productService.getProductsByCategory(1L))
                .thenReturn(List.of(
                        new ProductDTO(1L, "PC", "Portable", 999.0, 12, 1L)
                ));

        mockMvc.perform(get("/products/category/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].categoryId").value(1L));
    }

    // ==============================================================
    // TEST POST /products/{id}/decreaseStock
    // ==============================================================
    @Test
    void testDecreaseStock() throws Exception {

        mockMvc.perform(
                        post("/products/1/decreaseStock?quantity=3")
                )
                .andExpect(status().isOk());

        Mockito.verify(productService)
                .decreaseStock(1L, 3);
    }
}
