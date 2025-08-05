package com.example.clothing.service;

import com.example.clothing.entity.*;
import com.example.clothing.exception.InvalidCartException;
import com.example.clothing.exception.ProductNotFoundException;
import com.example.clothing.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.clothing.repository.ProductRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {
    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartService cartService;
    private final ProductService productService;
    private final UserService userService;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    @Autowired
    private ProductRepository productRepository;


    public OrderService(OrderRepository orderRepository,
                        OrderItemRepository orderItemRepository,
                        CartService cartService,
                        ProductService productService,
                        UserService userService,
                        CartRepository cartRepository,
                        CartItemRepository cartItemRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.cartService = cartService;
        this.productService = productService;
        this.userService = userService;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
    }

    // Basic CRUD operations
    @Transactional
    public Order save(Order order) {
        logger.debug("Saving order: {}", order);
        return orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public Order getOrderById(Long id) {
        logger.debug("Fetching order by ID: {}", id);
        if (id == null) {
            logger.error("Attempted to fetch order with null ID");
            throw new IllegalArgumentException("Order ID cannot be null");
        }
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<Order> getAllOrders() {
        logger.debug("Fetching all orders");
        return orderRepository.findAllByOrderByOrderDateDesc();
    }

    @Transactional
    public void deleteOrder(Long id) {
        logger.debug("Deleting order with ID: {}", id);
        if (id == null) {
            logger.error("Attempted to delete order with null ID");
            throw new IllegalArgumentException("Order ID cannot be null");
        }
        orderRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public boolean orderExists(Long id) {
        logger.debug("Checking if order exists with ID: {}", id);
        if (id == null) {
            logger.error("Attempted to check existence of order with null ID");
            throw new IllegalArgumentException("Order ID cannot be null");
        }
        return orderRepository.existsById(id);
    }

    // User-specific operations
    @Transactional(readOnly = true)
    public List<Order> getOrdersByUser(User user) {
        logger.debug("Fetching orders for user: {}", user != null ? user.getId() : "null");
        if (user == null) {
            logger.error("User is null when fetching orders");
            throw new IllegalArgumentException("User cannot be null");
        }
        return orderRepository.findByUserOrderByOrderDateDesc(user);
    }

    @Transactional(readOnly = true)
    public List<Order> getRecentOrders(int limit) {
        logger.debug("Fetching recent orders, limit: {}", limit);
        return orderRepository.findTop10ByOrderByOrderDateDesc();
    }

    // Order processing
    @Transactional
    public Order checkout(Long userId) {
        logger.info("Processing checkout for user ID: {}", userId);
        Cart cart = cartService.getCartByUserId(userId);
        User user = userService.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (cart.getItems().isEmpty()) {
            logger.error("Cannot checkout empty cart for user ID: {}", userId);
            throw new RuntimeException("Cannot checkout empty cart");
        }

        Order order = new Order();
        order.setUser(user);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus(OrderStatus.PENDING);

        for (CartItem cartItem : cart.getItems()) {
            Product product = productRepository.findById(cartItem.getProduct().getId())
                    .orElseThrow(() -> new ProductNotFoundException("Product not found: " + cartItem.getProduct().getId()));

            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPriceAtPurchase(product.getPrice() != null ?
                    product.getPrice() : BigDecimal.ZERO);
            orderItem.setOrder(order);
            order.getItems().add(orderItem);
        }

        order.calculateTotal();
        Order savedOrder = orderRepository.save(order);
        cartService.clearCart(userId);

        logger.info("Checkout completed successfully for user ID: {}, order ID: {}", userId, savedOrder.getId());
        return savedOrder;
    }


    @Transactional
    public Order createOrderFromCart(Long userId, User user, String shippingAddress) {
        logger.info("Starting order creation for userId: {}, shippingAddress: {}", userId, shippingAddress);

        // Validate inputs
        if (userId == null || user == null) {
            logger.error("Invalid input: userId or user is null");
            throw new IllegalArgumentException("User ID and user cannot be null");
        }
        if (!userId.equals(user.getId())) {
            logger.error("UserId {} does not match user.id {}", userId, user.getId());
            throw new IllegalArgumentException("User ID mismatch");
        }

        Cart cart = cartService.getCartByUserId(userId);
        if (cart == null || cart.getItems() == null || cart.getItems().isEmpty()) {
            logger.error("Cannot create order: cart is empty or null for userId: {}", userId);
            throw new InvalidCartException("Cannot create order from empty cart");
        }

        // Validate all products exist
        List<CartItem> invalidItems = cart.getItems().stream()
                .filter(item -> item == null || item.getProduct() == null ||
                        !productRepository.existsById(item.getProduct().getId()))
                .collect(Collectors.toList());

        if (!invalidItems.isEmpty()) {
            cart.getItems().removeAll(invalidItems);
            cartItemRepository.deleteAll(invalidItems);
            cartRepository.save(cart);

            if (cart.getItems().isEmpty()) {
                throw new InvalidCartException("All items in cart were invalid. Order not created.");
            }
        }

        // Create new order
        Order order = new Order();
        order.setUser(user);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus(OrderStatus.PENDING);
        order.setShippingAddress(shippingAddress != null ? shippingAddress : "");
        order.setShippingName(user.getUsername() != null ? user.getUsername() : "Unknown");
        order.setShippingPhone(user.getPhone() != null ? user.getPhone() : "");

        // Process each cart item
        for (CartItem cartItem : cart.getItems()) {
            Product product = productRepository.findById(cartItem.getProduct().getId())
                    .orElseThrow(() -> new ProductNotFoundException("Product not found: " + cartItem.getProduct().getId()));

            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPriceAtPurchase(product.getPrice() != null ? product.getPrice() : BigDecimal.ZERO);
            orderItem.setOrder(order);
            order.getItems().add(orderItem);
        }

        order.calculateTotal();
        Order savedOrder = orderRepository.save(order);

        // Save order items
        order.getItems().forEach(orderItem -> {
            orderItem.setOrder(savedOrder);
            orderItemRepository.save(orderItem);
        });

        // Clear cart only after successful order creation
        cartService.clearCart(userId);

        logger.info("Order created successfully with ID: {} for userId: {}", savedOrder.getId(), userId);
        return savedOrder;
    }
    @Transactional
    public void cleanInvalidCartItems(Long userId) {
        Cart cart = cartService.getCartByUserId(userId);
        if (cart == null || cart.getItems() == null) return;

        List<CartItem> invalidItems = cart.getItems().stream()
                .filter(item -> item == null ||
                        item.getProduct() == null ||
                        !productService.isProductAvailable(item.getProduct().getId()))
                .collect(Collectors.toList());

        if (!invalidItems.isEmpty()) {
            cart.getItems().removeAll(invalidItems);
            cartItemRepository.deleteAll(invalidItems);
            cartRepository.save(cart);
            logger.info("Cleaned {} invalid items from cart for user {}", invalidItems.size(), userId);
        }
    }

    // Status management
    @Transactional
    public void updateOrderStatus(Long orderId, OrderStatus status) {
        logger.debug("Updating order status for orderId: {} to {}", orderId, status);
        if (orderId == null) {
            logger.error("Invalid order ID: null");
            throw new IllegalArgumentException("Order ID cannot be null");
        }
        Order order = getOrderById(orderId);
        order.setStatus(status);

        if (status == OrderStatus.SHIPPED && order.getTrackingNumber() == null) {
            order.setTrackingNumber(generateTrackingNumber());
        }

        orderRepository.save(order);
    }

    @Transactional
    public void updateOrderStatus(Long orderId, String status) {
        logger.debug("Updating order status for orderId: {} to {}", orderId, status);
        if (orderId == null) {
            logger.error("Invalid order ID: null");
            throw new IllegalArgumentException("Order ID cannot be null");
        }
        try {
            OrderStatus orderStatus = OrderStatus.valueOf(status.toUpperCase());
            updateOrderStatus(orderId, orderStatus);
        } catch (IllegalArgumentException e) {
            logger.error("Invalid order status: {} for orderId: {}", status, orderId);
            throw new RuntimeException("Invalid order status: " + status);
        }
    }

    @Transactional
    public void addTrackingNumber(Long orderId, String trackingNumber) {
        logger.debug("Adding tracking number for orderId: {}", orderId);
        if (orderId == null) {
            logger.error("Invalid order ID: null");
            throw new IllegalArgumentException("Order ID cannot be null");
        }
        Order order = getOrderById(orderId);
        order.setTrackingNumber(trackingNumber);
        orderRepository.save(order);
    }

    @Transactional
    public boolean cancelOrder(Long orderId) {
        logger.debug("Attempting to cancel orderId: {}", orderId);
        if (orderId == null) {
            logger.error("Invalid order ID: null");
            throw new IllegalArgumentException("Order ID cannot be null");
        }
        Order order = getOrderById(orderId);

        if (order.getStatus() == OrderStatus.PENDING || order.getStatus() == OrderStatus.CONFIRMED) {
            order.setStatus(OrderStatus.CANCELLED);
            orderRepository.save(order);
            logger.info("OrderId: {} cancelled successfully", orderId);
            return true;
        }

        logger.warn("OrderId: {} cannot be cancelled, current status: {}", orderId, order.getStatus());
        return false;
    }

    @Transactional
    public boolean completeOrder(Long orderId) {
        logger.debug("Attempting to complete orderId: {}", orderId);
        if (orderId == null) {
            logger.error("Invalid order ID: null");
            throw new IllegalArgumentException("Order ID cannot be null");
        }
        Order order = getOrderById(orderId);

        if (order.getStatus() == OrderStatus.SHIPPED) {
            order.setStatus(OrderStatus.COMPLETED);
            orderRepository.save(order);
            logger.info("OrderId: {} completed successfully", orderId);
            return true;
        }

        logger.warn("OrderId: {} cannot be completed, current status: {}", orderId, order.getStatus());
        return false;
    }

    // Status-specific queries
    @Transactional(readOnly = true)
    public List<Order> getOrdersByStatus(OrderStatus status) {
        logger.debug("Fetching orders by status: {}", status);
        return orderRepository.findByStatusOrderByOrderDateDesc(status);
    }

    // Reporting
    @Transactional(readOnly = true)
    public BigDecimal getTotalRevenue() {
        logger.debug("Calculating total revenue");
        return orderRepository.findByStatus(OrderStatus.COMPLETED)
                .stream()
                .map(Order::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Transactional(readOnly = true)
    public BigDecimal getMonthlyRevenue() {
        logger.debug("Calculating monthly revenue");
        LocalDateTime startOfMonth = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        return orderRepository.findByStatusAndOrderDateAfter(OrderStatus.COMPLETED, startOfMonth)
                .stream()
                .map(Order::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Transactional(readOnly = true)
    public long getOrderCount() {
        logger.debug("Counting total orders");
        return orderRepository.count();
    }

    @Transactional(readOnly = true)
    public long getOrderCountByStatus(OrderStatus status) {
        logger.debug("Counting orders by status: {}", status);
        return orderRepository.countByStatus(status);
    }

    // Helper methods
    private String generateTrackingNumber() {
        String trackingNumber = "VP" + System.currentTimeMillis() + String.format("%04d", (int)(Math.random() * 10000));
        logger.debug("Generated tracking number: {}", trackingNumber);
        return trackingNumber;
    }

    // Convenience methods for status updates
    @Transactional
    public void processOrder(Long orderId) {
        updateOrderStatus(orderId, OrderStatus.PROCESSING);
    }

    @Transactional
    public void shipOrder(Long orderId) {
        updateOrderStatus(orderId, OrderStatus.SHIPPED);
    }

    @Transactional
    public void approveOrder(Long orderId) {
        updateOrderStatus(orderId, OrderStatus.CONFIRMED);
    }

    @Transactional
    public void rejectOrder(Long orderId) {
        updateOrderStatus(orderId, OrderStatus.CANCELLED);
    }
}