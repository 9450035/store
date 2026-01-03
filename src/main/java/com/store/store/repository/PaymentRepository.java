package com.store.store.repository;

import com.store.store.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByOrderId(Long orderId);
    List<Payment> findBySupplierId(Long supplierId);
    
    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.type = 'CUSTOMER_PAYMENT' AND " +
           "p.status = 'COMPLETED' AND YEAR(p.createdAt) = :year AND MONTH(p.createdAt) = :month")
    BigDecimal getCustomerPaymentsByMonth(@Param("year") int year, @Param("month") int month);
    
    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.type = 'SUPPLIER_PAYMENT' AND " +
           "p.status = 'COMPLETED' AND YEAR(p.createdAt) = :year AND MONTH(p.createdAt) = :month")
    BigDecimal getSupplierPaymentsByMonth(@Param("year") int year, @Param("month") int month);
}





