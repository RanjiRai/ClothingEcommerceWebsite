package com.example.clothing.controller;

import com.example.clothing.entity.Order;
import com.example.clothing.entity.User;
import com.example.clothing.service.OrderService;
import com.example.clothing.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/orders")
public class OrderController {
    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);

    private final OrderService orderService;
    private final UserService userService;

    public OrderController(OrderService orderService, UserService userService) {
        this.orderService = orderService;
        this.userService = userService;
    }

    @GetMapping
    public String orderHistory(@AuthenticationPrincipal UserDetails userDetails, Model model, RedirectAttributes redirectAttributes) {
        logger.debug("Fetching order history for user: {}", userDetails != null ? userDetails.getUsername() : "null");
        try {
            User user = getAuthenticatedUser(userDetails);
            List<Order> orders = orderService.getOrdersByUser(user);
            model.addAttribute("orders", orders);
            return "order-summary";
        } catch (Exception e) {
            logger.error("Error fetching order history: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("error", "Failed to load order history: " + e.getMessage());
            return "redirect:/cart";
        }
    }

    @GetMapping("/{id}")
    public String orderDetails(@PathVariable("id") Long id,
                               @AuthenticationPrincipal UserDetails userDetails,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        logger.debug("Fetching order details for orderId: {}", id);
        if (id == null) {
            logger.error("Invalid order ID: null in orderDetails");
            redirectAttributes.addFlashAttribute("error", "Invalid order ID");
            return "redirect:/orders";
        }
        try {
            User user = getAuthenticatedUser(userDetails);
            Order order = orderService.getOrderById(id);

            if (!order.getUser().getId().equals(user.getId())) {
                logger.warn("User {} attempted to access order {} not belonging to them", user.getId(), id);
                redirectAttributes.addFlashAttribute("error", "You can only view your own orders.");
                return "redirect:/orders";
            }

            model.addAttribute("order", order);
            return "order-detail";
        } catch (Exception e) {
            logger.error("Error fetching order details for orderId: {}", id, e);
            redirectAttributes.addFlashAttribute("error", "Failed to load order details: " + e.getMessage());
            return "redirect:/orders";
        }
    }

    @GetMapping("/admin")
    public String adminOrderList(Model model, RedirectAttributes redirectAttributes) {
        logger.debug("Fetching all orders for admin");
        try {
            List<Order> orders = orderService.getAllOrders();
            model.addAttribute("orders", orders);
            return "admin-orders";
        } catch (Exception e) {
            logger.error("Error fetching admin order list: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("error", "Failed to load orders: " + e.getMessage());
            return "redirect:/admin/dashboard";
        }
    }

    @GetMapping("/admin/{id}")
    public String adminOrderDetails(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        logger.debug("Fetching admin order details for orderId: {}", id);
        if (id == null) {
            logger.error("Invalid order ID: null in adminOrderDetails");
            redirectAttributes.addFlashAttribute("error", "Invalid order ID");
            return "redirect:/admin/dashboard";
        }
        try {
            Order order = orderService.getOrderById(id);
            model.addAttribute("order", order);
            return "admin-order-detail";
        } catch (Exception e) {
            logger.error("Error fetching admin order details for orderId: {}", id, e);
            redirectAttributes.addFlashAttribute("error", "Failed to load order details: " + e.getMessage());
            return "redirect:/admin/dashboard";
        }
    }

    @PostMapping("/admin/{id}/status")
    public String updateOrderStatus(@PathVariable("id") Long id,
                                    @RequestParam String status,
                                    RedirectAttributes redirectAttributes) {
        logger.debug("Updating status for orderId: {} to {}", id, status);
        if (id == null) {
            logger.error("Invalid order ID: null in updateOrderStatus");
            redirectAttributes.addFlashAttribute("error", "Invalid order ID");
            return "redirect:/admin/dashboard";
        }
        try {
            orderService.updateOrderStatus(id, status);
            redirectAttributes.addFlashAttribute("success", "Order status updated successfully.");
        } catch (Exception e) {
            logger.error("Failed to update status for orderId: {}", id, e);
            redirectAttributes.addFlashAttribute("error", "Failed to update order status: " + e.getMessage());
        }
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/admin/{id}/tracking")
    public String addTrackingNumber(@PathVariable("id") Long id,
                                    @RequestParam String trackingNumber,
                                    RedirectAttributes redirectAttributes) {
        logger.debug("Adding tracking number for orderId: {}", id);
        if (id == null) {
            logger.error("Invalid order ID: null in addTrackingNumber");
            redirectAttributes.addFlashAttribute("error", "Invalid order ID");
            return "redirect:/admin/dashboard";
        }
        try {
            orderService.addTrackingNumber(id, trackingNumber);
            redirectAttributes.addFlashAttribute("success", "Tracking number added successfully.");
        } catch (Exception e) {
            logger.error("Failed to add tracking number for orderId: {}", id, e);
            redirectAttributes.addFlashAttribute("error", "Failed to add tracking number: " + e.getMessage());
        }
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/{id}/cancel")
    public String cancelOrder(@PathVariable("id") Long id,
                              @AuthenticationPrincipal UserDetails userDetails,
                              RedirectAttributes redirectAttributes) {
        logger.debug("Attempting to cancel orderId: {}", id);
        if (id == null) {
            logger.error("Invalid order ID: null in cancelOrder");
            redirectAttributes.addFlashAttribute("error", "Invalid order ID");
            return "redirect:/orders";
        }
        try {
            User user = getAuthenticatedUser(userDetails);
            Order order = orderService.getOrderById(id);

            if (!order.getUser().getId().equals(user.getId())) {
                logger.warn("User {} attempted to cancel order {} not belonging to them", user.getId(), id);
                redirectAttributes.addFlashAttribute("error", "You can only cancel your own orders.");
                return "redirect:/orders";
            }

            if (orderService.cancelOrder(id)) {
                redirectAttributes.addFlashAttribute("success", "Order cancelled successfully.");
            } else {
                redirectAttributes.addFlashAttribute("error", "Order cannot be cancelled at this stage.");
            }
        } catch (Exception e) {
            logger.error("Error cancelling orderId: {}", id, e);
            redirectAttributes.addFlashAttribute("error", "Failed to cancel order: " + e.getMessage());
        }
        return "redirect:/orders";
    }

    @GetMapping("/{id}/track")
    public String trackOrder(@PathVariable("id") Long id,
                             @AuthenticationPrincipal UserDetails userDetails,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        logger.debug("Tracking orderId: {}", id);
        if (id == null) {
            logger.error("Invalid order ID: null in trackOrder");
            redirectAttributes.addFlashAttribute("error", "Invalid order ID");
            return "redirect:/orders";
        }
        try {
            User user = getAuthenticatedUser(userDetails);
            Order order = orderService.getOrderById(id);

            if (!order.getUser().getId().equals(user.getId())) {
                logger.warn("User {} attempted to track order {} not belonging to them", user.getId(), id);
                redirectAttributes.addFlashAttribute("error", "You can only track your own orders.");
                return "redirect:/orders";
            }

            model.addAttribute("order", order);
            return "order-tracking";
        } catch (Exception e) {
            logger.error("Error tracking orderId: {}", id, e);
            redirectAttributes.addFlashAttribute("error", "Failed to track order: " + e.getMessage());
            return "redirect:/orders";
        }
    }

    private User getAuthenticatedUser(UserDetails userDetails) {
        if (userDetails == null) {
            logger.error("User is not authenticated");
            throw new IllegalStateException("User is not authenticated");
        }
        logger.debug("Authenticated user: {}", userDetails.getUsername());
        User user = userService.findByEmail(userDetails.getUsername());
        if (user == null) {
            logger.error("User not found for email: {}", userDetails.getUsername());
            throw new IllegalStateException("User not found: " + userDetails.getUsername());
        }
        return user;
    }
}