package com.example.clothing.repository;

import com.example.clothing.entity.User;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByUsername(String username);
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);

    // Changed from findByIsEnabled to findByEnabled
    List<User> findByEnabled(Boolean enabled);

    List<User> findByEmailVerified(Boolean emailVerified);
    List<User> findTop10ByOrderByIdDesc();

    @Query("SELECT u FROM User u WHERE u.createdAt >= :startDate")
    List<User> findByCreatedAtAfter(@Param("startDate") LocalDateTime startDate);

    @Query("SELECT u FROM User u WHERE u.lastLogin >= :startDate")
    List<User> findByLastLoginAfter(@Param("startDate") LocalDateTime startDate);

    @Query("SELECT COUNT(u) FROM User u WHERE u.createdAt >= :startDate")
    long countByCreatedAtAfter(@Param("startDate") LocalDateTime startDate);

    @Query("SELECT u FROM User u WHERE u.email LIKE %:email% OR u.username LIKE %:username%")
    List<User> findByEmailOrUsernameContaining(@Param("email") String email, @Param("username") String username);

    // Changed u.isEnabled to u.enabled
    @Query("SELECT u FROM User u WHERE u.enabled = true AND u.emailVerified = true")
    List<User> findActiveVerifiedUsers();

    @Query("SELECT u FROM User u JOIN u.roles r WHERE r.name = :roleName")
    List<User> findByRoleName(@Param("roleName") String roleName);

    // Changed u.isEnabled to u.enabled
    @Query("SELECT u FROM User u WHERE u.enabled = :enabled AND u.emailVerified = :verified")
    List<User> findByEnabledAndEmailVerified(@Param("enabled") Boolean enabled, @Param("verified") Boolean verified);

    @Query("SELECT u FROM User u ORDER BY u.createdAt DESC")
    List<User> findAllOrderByCreatedAtDesc();

    @Query("SELECT u FROM User u WHERE u.lastLogin IS NOT NULL ORDER BY u.lastLogin DESC")
    List<User> findRecentActiveUsers(Pageable pageable);

    @Query("SELECT u FROM User u WHERE u.createdAt BETWEEN :startDate AND :endDate")
    List<User> findByCreatedAtBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COUNT(u) FROM User u WHERE u.createdAt BETWEEN :startDate AND :endDate")
    long countByCreatedAtBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT u FROM User u JOIN u.orders o GROUP BY u ORDER BY SUM(o.totalPrice) DESC")
    List<User> findTopCustomersByOrderValue(Pageable pageable);
}