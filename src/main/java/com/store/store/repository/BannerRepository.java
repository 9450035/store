package com.store.store.repository;

import com.store.store.model.Banner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface BannerRepository extends JpaRepository<Banner, Long> {
    
    @Query("SELECT b FROM Banner b WHERE b.active = true AND " +
           "b.releaseTime <= :currentTime AND b.expireTime >= :currentTime " +
           "ORDER BY b.createdAt DESC")
    Page<Banner> findActiveBanners(@Param("currentTime") LocalDateTime currentTime, Pageable pageable);
    
    Page<Banner> findAllByOrderByCreatedAtDesc(Pageable pageable);
}


