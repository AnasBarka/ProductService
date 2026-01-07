package com.mycompany.productService.repository;

import com.mycompany.productService.entity.Product;
import com.mycompany.productService.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // Récupérer tous les produits appartenant à une catégorie spécifique
    List<Product> findAllByCategory_IdCategory(Long categoryId);

}
