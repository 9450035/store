package com.store.store.repository;

import com.store.store.model.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    Page<Order> findByUserId(Long userId, Pageable pageable);
    Optional<Order> findByOrderNumber(String orderNumber);
    
    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.status != 'CANCELLED' AND " +
           "YEAR(o.createdAt) = :year AND MONTH(o.createdAt) = :month")
    BigDecimal getTotalAmountByMonth(@Param("year") int year, @Param("month") int month);
    
    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.status != 'CANCELLED' AND " +
           "YEAR(o.createdAt) = :year")
    BigDecimal getTotalAmountByYear(@Param("year") int year);
    
    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.status != 'CANCELLED' AND " +
           "o.createdAt BETWEEN :startDate AND :endDate")
    BigDecimal getTotalAmountByDateRange(@Param("startDate") LocalDateTime startDate, 
                                         @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT oi.product.id, SUM(oi.quantity) as totalQuantity " +
           "FROM OrderItem oi JOIN oi.order o " +
           "WHERE o.status != 'CANCELLED' AND " +
           "YEAR(o.createdAt) = :year AND MONTH(o.createdAt) = :month " +
           "GROUP BY oi.product.id ORDER BY totalQuantity DESC")
    List<Object[]> getTopSellingProductsByMonth(@Param("year") int year, @Param("month") int month);
    
    @Query("SELECT oi.product.id, SUM(oi.quantity) as totalQuantity " +
           "FROM OrderItem oi JOIN oi.order o " +
           "WHERE o.status != 'CANCELLED' AND YEAR(o.createdAt) = :year " +
           "GROUP BY oi.product.id ORDER BY totalQuantity DESC")
    List<Object[]> getTopSellingProductsByYear(@Param("year") int year);
    
    @Query("SELECT oi.product.id, SUM(oi.totalPrice) as totalProfit " +
           "FROM OrderItem oi JOIN oi.order o " +
           "WHERE o.status != 'CANCELLED' AND " +
           "YEAR(o.createdAt) = :year AND MONTH(o.createdAt) = :month " +
           "GROUP BY oi.product.id ORDER BY totalProfit DESC")
    List<Object[]> getTopProfitableProductsByMonth(@Param("year") int year, @Param("month") int month);
    
    @Query("SELECT oi.product.id, SUM(oi.totalPrice) as totalProfit " +
           "FROM OrderItem oi JOIN oi.order o " +
           "WHERE o.status != 'CANCELLED' AND YEAR(o.createdAt) = :year " +
           "GROUP BY oi.product.id ORDER BY totalProfit DESC")
    List<Object[]> getTopProfitableProductsByYear(@Param("year") int year);
    
    @Query("SELECT oi.product.id, SUM(oi.quantity) as totalQuantity " +
           "FROM OrderItem oi JOIN oi.order o " +
           "WHERE o.status != 'CANCELLED' AND o.createdAt >= :startDate AND o.createdAt <= :endDate " +
           "GROUP BY oi.product.id ORDER BY totalQuantity DESC")
    List<Object[]> getTopSellingProductsByDateRange(@Param("startDate") LocalDateTime startDate, 
                                                      @Param("endDate") LocalDateTime endDate);
}



