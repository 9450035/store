package com.store.store.repository;

import com.store.store.model.BestSell;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BestSellRepository extends JpaRepository<BestSell, Long> {
    Optional<BestSell> findByProductId(Long productId);
    
    List<BestSell> findByActiveTrueOrderByDisplayOrderAsc();
    
    boolean existsByProductId(Long productId);
}


