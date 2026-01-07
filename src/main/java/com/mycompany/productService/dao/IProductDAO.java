package com.mycompany.productService.dao;

import com.mycompany.productService.entity.Product;
import java.util.List;
import java.util.Optional;

public interface IProductDAO {
    Product save(Product p);
    Optional<Product> findById(Long id);
    List<Product> findAll();
    List<Product> findAllByCategoryId(Long categoryId);
    void deleteById(Long id);
    boolean existsById(Long id);
}
