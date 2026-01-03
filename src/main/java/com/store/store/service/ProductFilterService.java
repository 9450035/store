package com.store.store.service;

import com.store.store.dto.CategoryFiltersResponse;
import com.store.store.dto.ProductFilterResponse;
import com.store.store.model.Category;
import com.store.store.repository.CategoryRepository;
import com.store.store.repository.ProductPropertyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ProductFilterService {

    @Autowired
    private ProductPropertyRepository productPropertyRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    /**
     * Get available filters for a specific category
     * Returns all searchable properties with their available values
     */
    public CategoryFiltersResponse getAvailableFiltersForCategory(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        // Get property values with counts
        List<Object[]> propertyData = productPropertyRepository.findPropertyValuesWithCountsByCategoryId(categoryId);

        // Group by property name
        Map<String, List<ProductFilterResponse.ValueInfo>> propertyMap = new LinkedHashMap<>();
        
        for (Object[] row : propertyData) {
            String propertyName = (String) row[0];
            String value = (String) row[1];
            Long count = ((Number) row[2]).longValue();
            
            propertyMap.computeIfAbsent(propertyName, k -> new ArrayList<>())
                    .add(new ProductFilterResponse.ValueInfo(value, count));
        }

        // Convert to ProductFilterResponse list
        List<ProductFilterResponse> filters = propertyMap.entrySet().stream()
                .map(entry -> {
                    ProductFilterResponse filter = new ProductFilterResponse();
                    filter.setPropertyName(entry.getKey());
                    filter.setAvailableValues(
                            entry.getValue().stream()
                                    .map(ProductFilterResponse.ValueInfo::getValue)
                                    .collect(Collectors.toList())
                    );
                    // Store value counts as a map for potential future use
                    Map<String, Long> valueCounts = entry.getValue().stream()
                            .collect(Collectors.toMap(
                                    ProductFilterResponse.ValueInfo::getValue,
                                    ProductFilterResponse.ValueInfo::getCount
                            ));
                    filter.setValueCounts(valueCounts);
                    return filter;
                })
                .collect(Collectors.toList());

        CategoryFiltersResponse response = new CategoryFiltersResponse();
        response.setCategoryId(categoryId);
        response.setCategoryName(category.getName());
        response.setFilters(filters);

        return response;
    }

    /**
     * Get available filters for all categories (or root categories)
     */
    public List<CategoryFiltersResponse> getAvailableFiltersForAllCategories() {
        List<Category> categories = categoryRepository.findAll();
        return categories.stream()
                .map(category -> getAvailableFiltersForCategory(category.getId()))
                .filter(response -> !response.getFilters().isEmpty()) // Only return categories with filters
                .collect(Collectors.toList());
    }
}


