package com.example.clothing.controller;

import com.example.clothing.entity.*;
import com.example.clothing.repository.OrderRepository;
import com.example.clothing.service.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final ProductService productService;
    private final OrderService orderService;
    private final UserService userService;
    private final CartService cartService;
    private final OrderRepository orderRepository;

    public CartController(ProductService productService,
                          OrderService orderService,
                          UserService userService,
                          CartService cartService,
                          OrderRepository orderRepository) {
        this.productService = productService;
        this.orderService = orderService;
        this.userService = userService;
        this.cartService = cartService;
        this.orderRepository = orderRepository;
    }

    @PostMapping("/add/{productId}")
    public String addToCart(@PathVariable Long productId,
                            @RequestParam(defaultValue = "1") int quantity,
                            @AuthenticationPrincipal UserDetails userDetails,
                            RedirectAttributes redirectAttributes) {
        try {
            User user = getAuthenticatedUser(userDetails);
            cartService.addItemToCart(user.getId(), productId, quantity);
            redirectAttributes.addFlashAttribute("success", "Product added to cart!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to add product to cart");
        }
        return "redirect:/products";
    }

    @GetMapping
    public String viewCart(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = getAuthenticatedUser(userDetails);
        model.addAttribute("cart", cartService.getCartByUserId(user.getId()));

        // Fetch latest pending/processing orders for user
        List<Order> userOrders = orderService.getOrdersByUser(user);
        model.addAttribute("orders", userOrders);

        return "cart";
    }

    @PostMapping("/update/{productId}")
    public String updateQuantity(@PathVariable Long productId,
                                 @RequestParam int quantity,
                                 @AuthenticationPrincipal UserDetails userDetails) {
        User user = getAuthenticatedUser(userDetails);
        cartService.updateItemQuantity(user.getId(), productId, quantity);
        return "redirect:/cart";
    }

    @PostMapping("/remove/{productId}")
    public String removeItem(@PathVariable Long productId,
                             @AuthenticationPrincipal UserDetails userDetails) {
        User user = getAuthenticatedUser(userDetails);
        cartService.removeItemFromCart(user.getId(), productId);
        return "redirect:/cart";
    }

    @PostMapping("/clear")
    public String clearCart(@AuthenticationPrincipal UserDetails userDetails) {
        User user = getAuthenticatedUser(userDetails);
        cartService.clearCart(user.getId());
        return "redirect:/cart";
    }

    @GetMapping("/checkout")
    public String checkoutPage(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = getAuthenticatedUser(userDetails);
        Cart cart = cartService.getCartByUserId(user.getId());

        if (cart.getItems().isEmpty()) {
            return "redirect:/cart";
        }

        model.addAttribute("cart", cart);
        model.addAttribute("order", new Order());
        return "checkout";
    }

    @PostMapping("/checkout")
    public String checkout(@AuthenticationPrincipal UserDetails userDetails,
                           RedirectAttributes redirectAttributes) {
        try {
            User user = getAuthenticatedUser(userDetails);
            Cart cart = cartService.getCartByUserId(user.getId());

            if (cart.getItems().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Cannot checkout empty cart");
                return "redirect:/cart";
            }

            Order order = orderService.createOrderFromCart(user.getId(), user, "");
            if (order == null || order.getId() == null) {
                redirectAttributes.addFlashAttribute("error", "Failed to create order");
                return "redirect:/cart";
            }

            redirectAttributes.addFlashAttribute("success", "Order created successfully!");
            return "redirect:/cart/order-summary?id=" + order.getId();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Checkout failed: " + e.getMessage());
            return "redirect:/cart";
        }
    }

    @GetMapping("/order-summary")
    public String orderSummary(@RequestParam(value = "id", required = false) Long orderId,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        try {
            if (orderId == null) {
                redirectAttributes.addFlashAttribute("error", "Order ID is required");
                return "redirect:/cart";
            }

            Order order = orderService.getOrderById(orderId);
            model.addAttribute("order", order);
            return "order-summary";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Order not found: " + e.getMessage());
            return "redirect:/cart";
        }
    }

    private User getAuthenticatedUser(UserDetails userDetails) {
        if (userDetails == null) {
            throw new IllegalStateException("User is not authenticated");
        }
        return userService.findByEmail(userDetails.getUsername());
    }
}