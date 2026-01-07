package com.mycompany.productService.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.productService.dto.CategoryDTO;
import com.mycompany.productService.service.CategoryService;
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
 * TEST UNITAIRE DU CategoryController
 * ------------------------------------------------------
 * Ici, on utilise WebMvcTest :
 *  - On initialise uniquement le controller
 *  - Le service est mocké
 *  - Aucun contexte Spring complet, aucun accès à la BD
 */

@ExtendWith(SpringExtension.class)
@WebMvcTest(CategoryController.class)
public class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc; // Permet de simuler des appels HTTP

    @MockBean
    private CategoryService categoryService; // Mock du service

    @Autowired
    private ObjectMapper objectMapper; // Convertir objets <-> JSON

    // ==============================================================
    // TEST GET /categories
    // ==============================================================
    @Test
    void testGetAllCategories() throws Exception {

        // On simule la réponse du service
        Mockito.when(categoryService.getAllCategories())
                .thenReturn(List.of(
                        new CategoryDTO(1L, "PC", "Ordinateurs"),
                        new CategoryDTO(2L, "Téléphone", "Mobiles")
                ));

        // Simule un appel HTTP GET
        mockMvc.perform(get("/categories"))
                .andExpect(status().isOk()) // Vérifie status 200
                .andExpect(jsonPath("$.length()").value(2)) // 2 éléments retournés
                .andExpect(jsonPath("$[0].name").value("PC"))
                .andExpect(jsonPath("$[1].name").value("Téléphone"));
    }

    // ==============================================================
    // TEST POST /categories
    // ==============================================================
    @Test
    void testAddCategory() throws Exception {

        CategoryDTO input = new CategoryDTO(null, "PC", "Ordinateurs");
        CategoryDTO output = new CategoryDTO(1L, "PC", "Ordinateurs");

        Mockito.when(categoryService.addCategory(any(CategoryDTO.class)))
                .thenReturn(output);

        mockMvc.perform(
                        post("/categories")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(input))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idCategory").value(1))
                .andExpect(jsonPath("$.name").value("PC"));
    }

    // ==============================================================
    // TEST PUT /categories/{id}
    // ==============================================================
    @Test
    void testUpdateCategory() throws Exception {

        CategoryDTO input = new CategoryDTO(null, "NouvelleCat", "Updated");
        CategoryDTO output = new CategoryDTO(1L, "NouvelleCat", "Updated");

        Mockito.when(categoryService.updateCategory(any(CategoryDTO.class)))
                .thenReturn(output);

        mockMvc.perform(
                        put("/categories/1")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(input))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idCategory").value(1))
                .andExpect(jsonPath("$.name").value("NouvelleCat"));
    }

    // ==============================================================
    // TEST DELETE /categories/{id}
    // ==============================================================
    @Test
    void testDeleteCategory() throws Exception {

        mockMvc.perform(delete("/categories/1"))
                .andExpect(status().isOk());

        // Vérifie que la méthode delete est bien appelée
        Mockito.verify(categoryService).deleteCategory(1L);
    }
}
