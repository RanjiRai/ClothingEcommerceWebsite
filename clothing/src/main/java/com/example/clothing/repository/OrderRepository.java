package com.example.clothing.repository;

import com.example.clothing.entity.Order;
import com.example.clothing.entity.OrderStatus;
import com.example.clothing.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    // Keep all your existing methods
    List<Order> findByUserOrderByOrderDateDesc(User user);
    List<Order> findByStatusOrderByOrderDateDesc(OrderStatus status);
    List<Order> findByStatusAndOrderDateAfter(OrderStatus status, LocalDateTime date);
    List<Order> findByStatusAndOrderDateBetween(OrderStatus status, LocalDateTime startDate, LocalDateTime endDate);
    List<Order> findAllByOrderByOrderDateDesc();
    List<Order> findTop10ByOrderByOrderDateDesc();
    long countByStatus(OrderStatus status);

    @Query("SELECT o FROM Order o WHERE o.status = :status")
    List<Order> findByStatus(@Param("status") OrderStatus status);

    // Add this new method to fix the error
    @Query("SELECT COALESCE(SUM(o.totalPrice), 0) FROM Order o WHERE o.status = 'COMPLETED'")
    BigDecimal sumCompletedOrderValues();

    @Query("SELECT SUM(o.totalPrice) FROM Order o WHERE o.status = :status")
    BigDecimal getTotalRevenueByStatus(@Param("status") OrderStatus status);

    @Query("SELECT COUNT(o) FROM Order o WHERE o.status = :status AND o.orderDate >= :startDate")
    long countByStatusAndOrderDateAfter(@Param("status") OrderStatus status, @Param("startDate") LocalDateTime startDate);

    @Query("SELECT o FROM Order o WHERE o.user = :user AND o.status = :status ORDER BY o.orderDate DESC")
    List<Order> findByUserAndStatus(@Param("user") User user, @Param("status") OrderStatus status);

    @Query("SELECT o FROM Order o WHERE o.trackingNumber IS NOT NULL AND o.trackingNumber = :trackingNumber")
    Order findByTrackingNumber(@Param("trackingNumber") String trackingNumber);

    @Query("SELECT o FROM Order o WHERE o.orderDate >= :startDate ORDER BY o.orderDate DESC")
    List<Order> findRecentOrders(@Param("startDate") LocalDateTime startDate);

    @Query("SELECT o FROM Order o WHERE o.totalPrice >= :minAmount ORDER BY o.totalPrice DESC")
    List<Order> findHighValueOrders(@Param("minAmount") BigDecimal minAmount);

    @Query("SELECT o FROM Order o WHERE o.user = :user AND o.orderDate >= :startDate ORDER BY o.orderDate DESC")
    List<Order> findUserRecentOrders(@Param("user") User user, @Param("startDate") LocalDateTime startDate);
}