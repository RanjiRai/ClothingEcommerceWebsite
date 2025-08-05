package com.example.clothing.service;

import com.example.clothing.entity.*;
import com.example.clothing.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional
public class AdminService {
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public AdminService(UserRepository userRepository,
                        OrderRepository orderRepository,
                        ProductRepository productRepository) {
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    // User Management
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public List<User> getRecentUsers(int limit) {
        return userRepository.findAll(PageRequest.of(0, limit)).getContent();
    }

    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    public boolean toggleUserStatus(Long userId) {
        return userRepository.findById(userId).map(user -> {
            // Change from isEnabled() to getEnabled()
            user.setEnabled(!user.getEnabled());
            userRepository.save(user);
            return true;
        }).orElse(false);
    }

    public boolean deleteUser(Long userId) {
        if (userRepository.existsById(userId)) {
            userRepository.deleteById(userId);
            return true;
        }
        return false;
    }

    // Analytics Methods
    public Map<String, Object> getSalesAnalytics() {
        Map<String, Object> analytics = new HashMap<>();
        analytics.put("totalRevenue", orderRepository.getTotalRevenueByStatus(OrderStatus.COMPLETED));
        return analytics;
    }

    public Map<String, Object> getUserAnalytics() {
        Map<String, Object> analytics = new HashMap<>();
        analytics.put("totalUsers", userRepository.count());
        return analytics;
    }

    public Map<String, Object> getProductAnalytics() {
        Map<String, Object> analytics = new HashMap<>();
        analytics.put("totalProducts", productRepository.count());
        return analytics;
    }

    // System Settings
    public Map<String, Object> getSystemSettings() {
        Map<String, Object> settings = new HashMap<>();
        settings.put("storeName", "Clothing Store");
        settings.put("currency", "USD");
        settings.put("taxRate", 0.08);
        settings.put("freeShippingThreshold", 50.00);
        return settings;
    }

    public void updateSystemSettings(Map<String, String> settings) {
        // In a real app, you would persist these to database
        System.out.println("Settings updated: " + settings);
    }
}