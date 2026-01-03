package com.store.store.repository;

import com.store.store.model.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    Page<Category> findByParentCategoryIsNull(Pageable pageable);
    Page<Category> findByParentCategoryId(Long parentId, Pageable pageable);
    Optional<Category> findByName(String name);
}



