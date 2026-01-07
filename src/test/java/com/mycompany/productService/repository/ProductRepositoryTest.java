package com.mycompany.productService.repository;

import com.mycompany.productService.entity.Category;
import com.mycompany.productService.entity.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * TEST UNITAIRE DU ProductRepository (100% MOCK)
 *
 * Ici on teste uniquement la couche Repository.
 * Comme demandé par ton professeur, on n'utilise PAS de base de données H2.
 * On simule le comportement du repository grâce à Mockito.
 *
 * ⚠️ Le but du test :
 * - Vérifier que le repository renvoie bien ce que nous simulons
 * - Vérifier que la méthode findAllByCategoryId est bien appelée avec le bon paramètre
 */

@ExtendWith(MockitoExtension.class)
public class ProductRepositoryTest {

    @Mock
    private ProductRepository productRepository; // Repository simulé (mock)

    private Category testCategory;
    private Product product1;
    private Product product2;

    @BeforeEach
    void setUp() {
        // Création d’une catégorie fictive (sans DB)
        testCategory = new Category();
        testCategory.setIdCategory(10L);
        testCategory.setName("Informatique");

        // Création de deux produits fictifs appartenant à la même catégorie
        product1 = new Product();
        product1.setIdProduct(1L);
        product1.setName("Clavier mécanique");
        product1.setPrice(89.99);
        product1.setCategory(testCategory);

        product2 = new Product();
        product2.setIdProduct(2L);
        product2.setName("Souris gaming");
        product2.setPrice(49.99);
        product2.setCategory(testCategory);
    }

    @Test
    void testFindAllByCategoryId() {
        // LISTE SIMULÉE : c’est ce que le repository doit renvoyer
        List<Product> fakeProducts = Arrays.asList(product1, product2);

        // MOCKING :
        // Quand la méthode findAllByCategoryId(10L) sera appelée,
        // nous décidons que le repository renverra "fakeProducts".
        when(productRepository.findAllByCategory_IdCategory(10L)).thenReturn(fakeProducts);

        // APPEL DE LA MÉTHODE
        List<Product> result = productRepository.findAllByCategory_IdCategory(10L);

        // VALIDATION (Assertions)
        assertNotNull(result, "Le résultat ne doit pas être null");
        assertEquals(2, result.size(), "La catégorie doit contenir 2 produits");
        assertEquals("Clavier mécanique", result.get(0).getName(), "Le premier produit doit être Clavier mécanique");
        assertEquals("Souris gaming", result.get(1).getName(), "Le deuxième produit doit être Souris gaming");

        // Vérifie que la méthode a été appelée exactement 1 fois avec le bon ID
        verify(productRepository, times(1)).findAllByCategory_IdCategory(10L);
    }

    @Test
    void testFindAllByCategoryId_NoResults() {
        // Cas où aucun produit n'appartient à cette catégorie
        when(productRepository.findAllByCategory_IdCategory(999L)).thenReturn(List.of());

        // Appel
        List<Product> result = productRepository.findAllByCategory_IdCategory(999L);

        // Validation
        assertTrue(result.isEmpty(), "La liste doit être vide si aucun produit n'existe pour cette catégorie");

        // Vérifie l'appel correct
        verify(productRepository, times(1)).findAllByCategory_IdCategory(999L);
    }
}
