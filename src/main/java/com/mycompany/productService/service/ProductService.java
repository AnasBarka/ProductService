package com.mycompany.productService.service;

import com.mycompany.productService.dao.impl.CategoryDAO;
import com.mycompany.productService.dao.impl.ProductDAO;
import com.mycompany.productService.dto.ProductDTO;
import com.mycompany.productService.entity.Category;
import com.mycompany.productService.entity.Product;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/*
 EXAMEN - PRODUCT SERVICE
 =======================

 RÔLE :
 - Contient toute la logique métier liée aux produits
 - Gère :
   • les produits
   • les catégories
   • le stock
 - Service appelé par un AUTRE microservice (OrderService)

 À L’EXAMEN :
 - Cette classe est critique pour la communication inter-services
 - Si le prof parle de "vérifier le stock" → c’est ici
*/
@Service
public class ProductService {

    /*
     EXAMEN :
     - ProductDAO : accès aux produits
     - CategoryDAO : accès aux catégories
     - Le Service ne communique JAMAIS directement avec les Repository
    */
    private final ProductDAO productDAO;
    private final CategoryDAO categoryDAO;

    // Injection des DAO (et non plus des Repository)
    public ProductService(ProductDAO productDAO, CategoryDAO categoryDAO) {
        this.productDAO = productDAO;
        this.categoryDAO = categoryDAO;
    }

    // =========================================================================
    // AJOUTER UN PRODUIT
    // =========================================================================

    /*
     EXAMEN - CREATE
     ---------------
     - Crée un nouveau produit
     - Reçoit un ProductDTO depuis le Controller
     - Vérifie que la catégorie existe
     - Associe le produit à sa catégorie
    */
    public ProductDTO addProduct(ProductDTO dto) {

        /*
         EXAMEN :
         - Mapping DTO → Entity
         - L’entité JPA n’est jamais exposée au Controller
        */
        Product product = mapToEntity(dto);

        // Vérifier que la catégorie existe via DAO
        Category category = categoryDAO.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        /*
         EXAMEN :
         - Vérification métier obligatoire
         - Empêche l’insertion d’un produit avec une catégorie invalide
        */

        // Associer la catégorie
        product.setCategory(category);

        // Sauvegarde via DAO
        Product saved = productDAO.save(product);

        /*
         EXAMEN :
         - Retour d’un DTO
         - L’API ne renvoie jamais l’entité
        */
        return mapToDTO(saved);
    }

    // =========================================================================
    // METTRE À JOUR UN PRODUIT
    // =========================================================================

    /*
     EXAMEN - UPDATE
     ---------------
     - Mise à jour d’un produit existant
     - L’ID est obligatoire
     - On recharge l’entité avant modification
    */
    public ProductDTO updateProduct(ProductDTO dto) {

        // Vérifier le produit via DAO
        Product existing = productDAO.findById(dto.getIdProduct())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        /*
         EXAMEN :
         - Bonne pratique : modifier l’entité existante
         - Évite les erreurs JPA (merge incorrect)
        */

        // Mettre à jour les attributs
        existing.setName(dto.getName());
        existing.setDescription(dto.getDescription());
        existing.setPrice(dto.getPrice());
        existing.setStockQuantity(dto.getStockQuantity());

        // Mettre à jour la catégorie
        Category category = categoryDAO.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        existing.setCategory(category);

        /*
         EXAMEN :
         - Toute validation métier se fait AVANT le save
        */

        Product updated = productDAO.save(existing);

        return mapToDTO(updated);
    }

    // =========================================================================
    // SUPPRIMER UN PRODUIT
    // =========================================================================

    /*
     EXAMEN - DELETE
     ---------------
     - Vérifie l’existence avant suppression
     - Évite les suppressions silencieuses
    */
    public void deleteProduct(Long id) {

        if (!productDAO.existsById(id)) {
            throw new RuntimeException("Product not found");
        }

        productDAO.deleteById(id);
    }

    // =========================================================================
    // OBTENIR TOUS LES PRODUITS
    // =========================================================================

    /*
     EXAMEN - GET ALL
     ----------------
     - Retourne tous les produits
     - Mapping Entity → DTO via Stream
    */
    public List<ProductDTO> getAllProducts() {

        List<Product> products = productDAO.findAll();

        return products.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // =========================================================================
    // OBTENIR TOUS LES PRODUITS D'UNE CATÉGORIE
    // =========================================================================

    /*
     EXAMEN :
     - Cas classique d’énoncé :
       "Lister les produits d’une catégorie"
     - Vérification métier obligatoire
    */
    public List<ProductDTO> getProductsByCategory(Long categoryId) {

        // Vérification que la catégorie existe
        if (!categoryDAO.existsById(categoryId)) {
            throw new RuntimeException("Category not found");
        }

        List<Product> products = productDAO.findAllByCategoryId(categoryId);

        return products.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // =========================================================================
    // OBTENIR UN PRODUIT PAR ID
    // =========================================================================

    /*
     EXAMEN :
     - Récupération simple par ID
     - Retourne un DTO
    */
    public ProductDTO getProductById(Long id) {
        Product product = productDAO.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        return mapToDTO(product);
    }

    // =========================================================================
    // DÉCRÉMENTER LE STOCK
    // =========================================================================

    /*
     EXAMEN - MÉTHODE CRITIQUE MICROSERVICES
     --------------------------------------
     - Appelée par OrderService via REST
     - Vérifie la quantité disponible
     - Lance une exception si stock insuffisant
     - Protégée par une transaction
    */
    @Transactional
    public void decreaseStock(Long productId, int quantity) {

        Product product = productDAO.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        /*
         EXAMEN :
         - Vérification métier centrale
         - Empêche le stock négatif
        */
        if (product.getStockQuantity() < quantity) {
            throw new RuntimeException("Not enough stock");
        }

        product.setStockQuantity(product.getStockQuantity() - quantity);

        /*
         EXAMEN :
         - Pas besoin de save()
         - @Transactional gère le flush automatiquement
         - Très bon point à expliquer à l’oral
        */
    }

    // =========================================================================
    // 🎯 MAPPER DTO <-> ENTITY
    // =========================================================================
    /*
 =========================================================================
 EXAMEN - UTILISATION DES mapToEntity() ET mapToDTO()
 =========================================================================

 OBJECTIF :
 - Séparer la représentation des données de l’API REST (DTO)
   de la représentation des données en base (Entity JPA)

 RÈGLE D’OR :
 - Les ENTITÉS JPA ne sortent JAMAIS de la couche Service / DAO
 - Les DTO sont utilisés pour communiquer avec :
     • le Controller
     • le Front-end / Client REST

 QUAND UTILISER mapToEntity(...) ?
 --------------------------------
 - Lorsqu’on reçoit un DTO depuis le Controller
 - Avant toute opération de persistance (save, update)
 - Permet de transformer :
     DTO  →  Entity (utilisable par JPA)

 QUAND UTILISER mapToDTO(...) ?
 ------------------------------
 - Lorsqu’on récupère une entité depuis la base de données
 - Juste avant de renvoyer une réponse vers le Controller
 - Permet de transformer :
     Entity  →  DTO (exposé par l’API REST)

 POURQUOI NE PAS EXPOSER LES ENTITÉS ?
 -----------------------------------
 - Sécurité (ne pas exposer toute la structure interne)
 - Éviter les problèmes JPA (lazy loading, relations)
 - Faciliter les évolutions de l’API sans toucher à la base

 À L’EXAMEN :
 -----------
 - L’utilisation de ces méthodes montre une bonne
   compréhension de l’architecture Spring Boot
 - Si l’API change, seul le mapping est impacté
 =========================================================================
*/

    /*
     EXAMEN :
     - Centralise la conversion DTO → Entity
     - Facilite les évolutions si l’API change
    */
    private Product mapToEntity(ProductDTO dto) {
        return Product.builder()
                .idProduct(dto.getIdProduct())
                .name(dto.getName())
                .description(dto.getDescription())
                .price(dto.getPrice())
                .stockQuantity(dto.getStockQuantity())
                .build();
    }

    /*
     EXAMEN :
     - Conversion Entity → DTO
     - L’API REST ne renvoie JAMAIS l’entité JPA
    */
    private ProductDTO mapToDTO(Product product) {
        return ProductDTO.builder()
                .idProduct(product.getIdProduct())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stockQuantity(product.getStockQuantity())
                .categoryId(product.getCategory().getIdCategory())
                .build();
    }
}
