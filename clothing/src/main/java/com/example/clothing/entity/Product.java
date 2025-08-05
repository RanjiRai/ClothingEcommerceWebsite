package com.example.clothing.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal price;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "image_url")
    private String imageUrl;

    @Column(name = "sku", unique = true)
    private String sku;

    @Column(name = "stock_quantity", nullable = false)
    private Integer stockQuantity = 0;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(name = "weight_grams")
    private Integer weightGrams;

    @Column(name = "dimensions")
    private String dimensions; // Format: "LxWxH in cm"

    @Column(name = "brand")
    private String brand;

    @Column(name = "material")
    private String material;

    @Column(name = "care_instructions")
    private String careInstructions;

    @Column(name = "featured", nullable = false)
    private Boolean featured = false;

    @Column(name = "discount_percentage")
    private Integer discountPercentage = 0;

    @Column(name = "discount_price")
    private BigDecimal discountPrice;

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public BigDecimal getFinalPrice() {
        if (discountPercentage > 0 && discountPrice != null) {
            return discountPrice;
        }
        return price;
    }

    public boolean isInStock() {
        return stockQuantity > 0;
    }

    public boolean isOnSale() {
        return discountPercentage > 0;
    }

    public void updateStock(int quantity) {
        this.stockQuantity = Math.max(0, this.stockQuantity + quantity);
    }

    public boolean canAddToCart(int quantity) {
        return Boolean.TRUE.equals(isActive) && stockQuantity >= quantity;
    }
}
