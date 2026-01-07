package com.mycompany.productService.controller;

import com.mycompany.productService.dto.ProductDTO;
import com.mycompany.productService.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // GET /products
    @GetMapping
    public List<ProductDTO> getAllProducts() {
        return productService.getAllProducts();
    }

    // GET /products/{id}
    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO> getProductById(@PathVariable Long id) {
        try {
            ProductDTO product = productService.getProductById(id);
            return ResponseEntity.ok(product);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // POST /products
    @PostMapping
    public ProductDTO addProduct(@RequestBody ProductDTO productDTO) {
        return productService.addProduct(productDTO);
    }
    /*
 EXAMEN - UPDATE PRODUCT (PUT)
 =============================

 ENDPOINT :
 - PUT /products/{id}

 RÔLE :
 - Met à jour un produit existant
 - L’ID du produit vient de l’URL
 - Les nouvelles données viennent du body (JSON)

 POURQUOI UTILISER UN DTO ICI ?
 ------------------------------
 - On ne reçoit PAS directement l'entité Product
 - Le DTO représente les données échangées via l’API
 - Plus sécurisé et plus flexible si l’énoncé change

 POURQUOI SETTER L'ID MANUELLEMENT ?
 ----------------------------------
 - L’ID est fourni dans l’URL (@PathVariable)
 - Le body ne contient pas forcément l’ID
 - On force la cohérence : URL = ID mis à jour
 - Bonne pratique attendue à l’examen

 À L’EXAMEN :
 - Si le prof demande "modifier un produit" → C’EST CET ENDPOINT
 - Si l’ID est dans le body → ce setId peut disparaître
 - La logique métier reste dans ProductService
*/

    // PUT /products/{id}
    @PutMapping("/{id}")
    public ProductDTO updateProduct(@PathVariable Long id, @RequestBody ProductDTO productDTO) {
        // EXAMEN : on associe l’ID de l’URL au DTO
        productDTO.setIdProduct(id);
        // EXAMEN : la mise à jour réelle (vérifications, save, etc.)
        // se fait dans la couche Service
        return productService.updateProduct(productDTO);
    }

    // DELETE /products/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        try {
            productService.deleteProduct(id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // GET /products/category/{categoryId}
    @GetMapping("/category/{categoryId}")
    public List<ProductDTO> getProductsByCategory(@PathVariable Long categoryId) {
        return productService.getProductsByCategory(categoryId);
    }

    // POST /products/{id}/decreaseStock
    @PostMapping("/{id}/decreaseStock")
    public ProductDTO decreaseStock(@PathVariable Long id, @RequestParam int quantity) {
        productService.decreaseStock(id, quantity);
        return productService.getProductById(id); // retourne le produit mis à jour
    }

}
