package com.store.store.repository;

import com.store.store.model.DiscountCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface DiscountCodeRepository extends JpaRepository<DiscountCode, Long> {
    Optional<DiscountCode> findByCode(String code);
    Optional<DiscountCode> findByCodeAndActiveTrue(String code);
    Optional<DiscountCode> findByCodeAndActiveTrueAndStartDateBeforeAndEndDateAfter(
            String code, LocalDateTime now1, LocalDateTime now2);
}





