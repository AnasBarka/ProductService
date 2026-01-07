package com.mycompany.productService.dao;

import com.mycompany.productService.entity.Category;
import java.util.List;
import java.util.Optional;

public interface ICategoryDAO {
    Category save(Category category);
    Optional<Category> findById(Long id);
    List<Category> findAll();
    void deleteById(Long id);
    boolean existsById(Long id);
}
