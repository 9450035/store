package com.store.store.service;

import com.store.store.model.Product;
import com.store.store.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
public class ProductSearchService {

    @Autowired
    private ProductRepository productRepository;

    public Page<Product> searchProducts(String query, Pageable pageable) {
        if (query == null || query.trim().isEmpty()) {
            return productRepository.findByActiveTrue(pageable);
        }
        return productRepository.searchProducts(query.trim(), pageable);
    }

    public Page<Product> searchProductsByCategory(Long categoryId, String query, Pageable pageable) {
        if (query == null || query.trim().isEmpty()) {
            return productRepository.findByCategoryId(categoryId, pageable);
        }
        return productRepository.searchProductsByCategory(categoryId, query.trim(), pageable);
    }

    public Page<Product> filterProductsByProperties(Long categoryId, Map<String, String> propertyFilters, Pageable pageable) {
        // Use database query instead of memory filtering
        return productRepository.searchAndFilterProducts(null, categoryId, propertyFilters, pageable);
    }

    public Page<Product> searchAndFilterProducts(String query, Long categoryId, Map<String, String> propertyFilters, Pageable pageable) {
        // Use database query for all filtering - no memory filtering
        return productRepository.searchAndFilterProducts(query, categoryId, propertyFilters, pageable);
    }
}



