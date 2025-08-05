package com.example.clothing.controller;

import com.example.clothing.entity.Category;
import com.example.clothing.entity.Order;
import com.example.clothing.entity.OrderStatus;
import com.example.clothing.entity.User;
import com.example.clothing.service.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final AdminService adminService;
    private final ProductService productService;
    private final OrderService orderService;
    private final UserService userService;
    private final CategoryService categoryService;

    public AdminController(AdminService adminService,
                           ProductService productService,
                           OrderService orderService,
                           UserService userService,
                           CategoryService categoryService) {
        this.adminService = adminService;
        this.productService = productService;
        this.orderService = orderService;
        this.userService = userService;
        this.categoryService = categoryService;
    }

    @GetMapping("/dashboard")
    public String adminDashboard(Model model) {
        // Fetch orders
        List<Order> orders = orderService.getAllOrders();
        if (orders == null) {
            orders = Collections.emptyList();
        }

        // Fetch categories
        List<Category> categories = categoryService.getAllCategories();
        if (categories == null) {
            categories = Collections.emptyList(); // Ensure categories is never null
        }

        // Calculate counts in controller
        long pendingCount = orders.stream()
                .filter(o -> o.getStatus() == OrderStatus.PENDING)
                .count();
        long confirmedCount = orders.stream()
                .filter(o -> o.getStatus() == OrderStatus.CONFIRMED)
                .count();
        long shippedCount = orders.stream()
                .filter(o -> o.getStatus() == OrderStatus.SHIPPED)
                .count();

        // Add attributes to model
        model.addAttribute("orders", orders);
        model.addAttribute("categories", categories); // Add categories to model
        model.addAttribute("pendingOrdersCount", pendingCount);
        model.addAttribute("confirmedOrdersCount", confirmedCount);
        model.addAttribute("shippedOrdersCount", shippedCount);

        return "admin/dashboard";
    }


    @GetMapping("/products/admin")
    public String manageProducts(Model model) {
        model.addAttribute("products", productService.getAllProducts());
        return "admin/products";
    }

    // User Management Endpoints
    @GetMapping("/users")
    public String manageUsers(Model model) {
        model.addAttribute("users", adminService.getAllUsers());
        return "admin/users";
    }

    @PostMapping("/users/{id}/toggle-status")
    public String toggleUserStatus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        boolean success = adminService.toggleUserStatus(id);
        if (success) {
            redirectAttributes.addFlashAttribute("success", "User status updated successfully");
        } else {
            redirectAttributes.addFlashAttribute("error", "Failed to update user status");
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        boolean success = adminService.deleteUser(id);
        if (success) {
            redirectAttributes.addFlashAttribute("success", "User deleted successfully");
        } else {
            redirectAttributes.addFlashAttribute("error", "Failed to delete user");
        }
        return "redirect:/admin/users";
    }


    // Order Management Endpoints
    @PostMapping("/orders/{id}/approve")
    public String approveOrder(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        orderService.updateOrderStatus(id, OrderStatus.CONFIRMED);
        redirectAttributes.addFlashAttribute("success", "Order approved successfully");
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/orders/{id}/reject")
    public String rejectOrder(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        orderService.updateOrderStatus(id, OrderStatus.CANCELLED);
        redirectAttributes.addFlashAttribute("success", "Order rejected successfully");
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/orders/{id}/process")
    public String processOrder(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        orderService.updateOrderStatus(id, OrderStatus.PROCESSING);
        redirectAttributes.addFlashAttribute("success", "Order processing started");
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/orders/{id}/ship")
    public String shipOrder(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        orderService.updateOrderStatus(id, OrderStatus.SHIPPED);
        redirectAttributes.addFlashAttribute("success", "Order shipped successfully");
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/orders/{id}/complete")
    public String completeOrder(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        orderService.updateOrderStatus(id, OrderStatus.COMPLETED);
        redirectAttributes.addFlashAttribute("success", "Order marked as completed");
        return "redirect:/admin/dashboard";
    }

    // Analytics Endpoints
    @GetMapping("/analytics")
    public String viewAnalytics(Model model) {
        model.addAttribute("salesData", adminService.getSalesAnalytics());
        model.addAttribute("userData", adminService.getUserAnalytics());
        model.addAttribute("productData", adminService.getProductAnalytics());
        return "admin/analytics";
    }

    @GetMapping("/reports")
    public String generateReports(Model model) {
        model.addAttribute("recentOrders", orderService.getRecentOrders(10));
        model.addAttribute("recentUsers", adminService.getRecentUsers(10));
        return "admin/reports";
    }

    // System Settings Endpoints
    @GetMapping("/settings")
    public String viewSettings(Model model) {
        model.addAttribute("settings", adminService.getSystemSettings());
        return "admin/settings";
    }

    @PostMapping("/settings/update")
    public String updateSettings(@RequestParam Map<String, String> settings,
                                 RedirectAttributes redirectAttributes) {
        adminService.updateSystemSettings(settings);
        redirectAttributes.addFlashAttribute("success", "Settings updated successfully");
        return "redirect:/admin/settings";
    }

    // Inventory Management Endpoints
    @GetMapping("/inventory")
    public String manageInventory(Model model) {
        model.addAttribute("products", productService.getAllProducts());
        return "admin/inventory";
    }

    @PostMapping("/inventory/{id}/update-stock")
    public String updateInventoryStock(@PathVariable Long id,
                                       @RequestParam int stockQuantity,
                                       RedirectAttributes redirectAttributes) {
        boolean success = productService.updateStock(id, stockQuantity);
        if (success) {
            redirectAttributes.addFlashAttribute("success", "Stock updated successfully");
        } else {
            redirectAttributes.addFlashAttribute("error", "Failed to update stock");
        }
        return "redirect:/admin/inventory";
    }
}