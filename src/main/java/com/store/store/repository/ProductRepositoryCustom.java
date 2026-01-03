package com.store.store.repository;

import com.store.store.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Map;

public interface ProductRepositoryCustom {
    Page<Product> searchAndFilterProducts(String query, Long categoryId, Map<String, String> propertyFilters, Pageable pageable);
}



