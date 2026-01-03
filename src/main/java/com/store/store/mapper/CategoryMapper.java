package com.store.store.mapper;

import com.store.store.dto.CategoryResponse;
import com.store.store.model.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;
import java.util.Set;

@Mapper(componentModel = "spring")
public interface CategoryMapper {
    
    @Mapping(target = "parentCategoryId", source = "parentCategory.id")
    @Mapping(target = "parentCategoryName", source = "parentCategory.name")
    @Mapping(target = "subCategories", source = "subCategories", qualifiedByName = "mapSubCategories")
    CategoryResponse toResponse(Category category);
    
    List<CategoryResponse> toResponseList(List<Category> categories);
    
    @Named("mapSubCategories")
    default List<CategoryResponse> mapSubCategories(Set<Category> subCategories) {
        if (subCategories == null || subCategories.isEmpty()) {
            return null;
        }
        // Map subcategories without their subcategories to prevent infinite recursion
        return subCategories.stream()
                .map(sub -> {
                    CategoryResponse response = new CategoryResponse();
                    response.setId(sub.getId());
                    response.setName(sub.getName());
                    response.setDescription(sub.getDescription());
                    response.setImageUrl(sub.getImageUrl());
                    if (sub.getParentCategory() != null) {
                        response.setParentCategoryId(sub.getParentCategory().getId());
                        response.setParentCategoryName(sub.getParentCategory().getName());
                    }
                    response.setCreatedAt(sub.getCreatedAt());
                    response.setSubCategories(null); // Don't include nested subcategories to prevent infinite loop
                    return response;
                })
                .toList();
    }
}

