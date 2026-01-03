package com.store.store.repository;

import com.store.store.model.GeneralDiscount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface GeneralDiscountRepository extends JpaRepository<GeneralDiscount, Long> {
    @Query("SELECT gd FROM GeneralDiscount gd WHERE gd.active = true AND " +
           "gd.startDate <= :now AND gd.endDate >= :now")
    Optional<GeneralDiscount> findActiveDiscount(@Param("now") LocalDateTime now);
}





