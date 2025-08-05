package com.example.clothing.service;

import com.example.clothing.entity.Category;
import com.example.clothing.entity.Product;
import com.example.clothing.repository.CategoryRepository;
import com.example.clothing.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public List<Product> getProductsByCategoryId(int categoryId) {
        Category category = categoryRepository.findById((long) categoryId).orElse(null);
        return productRepository.findByCategory(category);
    }

    public void saveProduct(Product product) {
        productRepository.save(product);
    }

    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    public boolean productExists(Long productId) {
        return productRepository.existsById(productId);
    }

    public boolean updateStock(Long productId, int newStock) {
        Optional<Product> optionalProduct = productRepository.findById(productId);
        if (optionalProduct.isPresent()) {
            Product product = optionalProduct.get();
            product.setStockQuantity(newStock);
            productRepository.save(product);
            return true;
        }
        return false;
    }

    public boolean isProductAvailable(Long productId) {
        return productRepository.existsByIdAndIsActiveTrue(productId);
    }

    public void deleteProductById(Long id) {
        productRepository.deleteById(id);
    }
}
