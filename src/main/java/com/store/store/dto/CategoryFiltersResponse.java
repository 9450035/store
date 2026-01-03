package com.store.store.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryFiltersResponse {
    private Long categoryId;
    private String categoryName;
    private List<ProductFilterResponse> filters;
}


