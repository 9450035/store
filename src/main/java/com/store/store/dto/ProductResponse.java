package com.store.store.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponse {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private BigDecimal discountPercentage;
    private BigDecimal discountPrice;
    private Integer stockQuantity;
    private String imageUrl;
    private String code;
    private Long categoryId;
    private String categoryName;
    private List<ProductPropertyResponse> properties;
    private LocalDateTime createdAt;
    private boolean active;
}


