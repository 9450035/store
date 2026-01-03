package com.store.store.repository;

import com.store.store.model.ProductProperty;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductPropertyRepository extends JpaRepository<ProductProperty, Long> {
    List<ProductProperty> findByProductId(Long productId);
    List<ProductProperty> findByProductIdAndSearchableTrue(Long productId);
    
    /**
     * Get distinct searchable property names for products in a category
     */
    @Query("SELECT DISTINCT pp.name FROM ProductProperty pp " +
           "JOIN pp.product p " +
           "WHERE p.category.id = :categoryId AND p.active = true AND pp.searchable = true " +
           "ORDER BY pp.name")
    List<String> findDistinctSearchablePropertyNamesByCategoryId(@Param("categoryId") Long categoryId);
    
    /**
     * Get distinct values for a specific property in a category
     */
    @Query("SELECT DISTINCT pp.value FROM ProductProperty pp " +
           "JOIN pp.product p " +
           "WHERE p.category.id = :categoryId AND p.active = true AND " +
           "pp.searchable = true AND pp.name = :propertyName " +
           "ORDER BY pp.value")
    List<String> findDistinctValuesByCategoryIdAndPropertyName(
            @Param("categoryId") Long categoryId, 
            @Param("propertyName") String propertyName);
    
    /**
     * Get property name, value, and count of products for each value in a category
     */
    @Query("SELECT pp.name, pp.value, COUNT(DISTINCT p.id) as productCount " +
           "FROM ProductProperty pp " +
           "JOIN pp.product p " +
           "WHERE p.category.id = :categoryId AND p.active = true AND pp.searchable = true " +
           "GROUP BY pp.name, pp.value " +
           "ORDER BY pp.name, pp.value")
    List<Object[]> findPropertyValuesWithCountsByCategoryId(@Param("categoryId") Long categoryId);
}
