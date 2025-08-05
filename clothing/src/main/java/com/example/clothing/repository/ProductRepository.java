package com.example.clothing.repository;

import com.example.clothing.entity.Product;
import com.example.clothing.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findById(Long id);

    List<Product> findByCategory(Category category);

    long countByStockQuantityLessThan(int quantity);

    // ✅ Let Spring Data JPA create the query automatically
    boolean existsByIdAndIsActiveTrue(Long productId);
}
