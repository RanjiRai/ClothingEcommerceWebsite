package com.example.clothing.service;

import com.example.clothing.entity.*;
import com.example.clothing.repository.CartRepository;
import com.example.clothing.repository.CartItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
@Transactional
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductService productService;
    private final UserService userService;

    public CartService(CartRepository cartRepository, 
                      CartItemRepository cartItemRepository,
                      ProductService productService,
                      UserService userService) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productService = productService;
        this.userService = userService;
    }

    public Cart getCartByUserId(Long userId) {
        return cartRepository.findByUserId(userId)
                .orElseGet(() -> createNewCart(userId));
    }

    public void addItemToCart(Long userId, Long productId, int quantity) {
        // First verify the product exists
        Product product = productService.getProductById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product with ID " + productId + " not found"));


        Cart cart = getCartByUserId(userId);


        // Check if item already exists in cart
        Optional<CartItem> existingItem = cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst();

        if (existingItem.isPresent()) {
            // Update quantity
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + quantity);
            cartItemRepository.save(item);
        } else {
            // Add new item
            CartItem cartItem = new CartItem();
            cartItem.setCart(cart);
            cartItem.setProduct(product);
            cartItem.setQuantity(quantity);
            cart.getItems().add(cartItem);
            cartItemRepository.save(cartItem);
        }

        updateCartTotal(cart);
        cartRepository.save(cart);
    }

    public void updateItemQuantity(Long userId, Long productId, int quantity) {
        Cart cart = getCartByUserId(userId);
        
        CartItem cartItem = cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Item not found in cart"));

        if (quantity <= 0) {
            removeItemFromCart(userId, productId);
        } else {
            cartItem.setQuantity(quantity);
            cartItemRepository.save(cartItem);
            updateCartTotal(cart);
            cartRepository.save(cart);
        }
    }

    public void removeItemFromCart(Long userId, Long productId) {
        Cart cart = getCartByUserId(userId);
        
        CartItem cartItem = cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Item not found in cart"));

        cart.getItems().remove(cartItem);
        cartItemRepository.delete(cartItem);
        updateCartTotal(cart);
        cartRepository.save(cart);
    }

    public void clearCart(Long userId) {
        Cart cart = getCartByUserId(userId);
        cartItemRepository.deleteAll(cart.getItems());
        cart.getItems().clear();
        updateCartTotal(cart);
        cartRepository.save(cart);
    }

    public Order checkout(Long userId) {
        Cart cart = getCartByUserId(userId);
        User user = userService.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("Cannot checkout empty cart");
        }

        // Create order from cart
        Order order = new Order();
        order.setUser(user);
        order.setOrderDate(java.time.LocalDateTime.now());
        order.setStatus(OrderStatus.PENDING);

        // Convert cart items to order items
        for (CartItem cartItem : cart.getItems()) {
            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(cartItem.getProduct());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPriceAtPurchase(cartItem.getProduct().getPrice());
            orderItem.setOrder(order);
            order.getItems().add(orderItem);
        }

        order.calculateTotal();
        
        // Clear cart after successful checkout
        clearCart(userId);
        
        return order;
    }

    public int getCartItemCount(Long userId) {
        Cart cart = getCartByUserId(userId);
        return cart.getItems().stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }

    public BigDecimal getCartTotal(Long userId) {
        Cart cart = getCartByUserId(userId);
        return cart.getTotalPrice();
    }

    private Cart createNewCart(Long userId) {
        User user = userService.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Cart cart = new Cart();
        cart.setUser(user);
        cart.setTotalPrice(BigDecimal.ZERO);
        return cartRepository.save(cart);
    }

    private void updateCartTotal(Cart cart) {
        BigDecimal total = cart.getItems().stream()
                .map(item -> item.getProduct().getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        cart.setTotalPrice(total);
    }
    public Cart getOrCreateUserCart(Long userId) {
        User user = userService.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));

        return cartRepository.findByUser(user).orElseGet(() -> {
            Cart newCart = new Cart();
            newCart.setUser(user);
            return cartRepository.save(newCart);
        });
    }

    // Additional utility methods
    public boolean isCartEmpty(Long userId) {
        Cart cart = getCartByUserId(userId);
        return cart.getItems().isEmpty();
    }

    public void mergeGuestCart(Long userId, Cart guestCart) {
        if (guestCart != null && !guestCart.getItems().isEmpty()) {
            Cart userCart = getCartByUserId(userId);
            
            for (CartItem guestItem : guestCart.getItems()) {
                addItemToCart(userId, guestItem.getProduct().getId(), guestItem.getQuantity());
            }
        }
    }
}
