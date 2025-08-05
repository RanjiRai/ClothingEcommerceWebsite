package com.example.clothing.repository;

import com.example.clothing.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    Category findByCategoryname(String categoryname);

}
