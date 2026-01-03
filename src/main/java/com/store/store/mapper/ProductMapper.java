package com.store.store.mapper;

import com.store.store.dto.ProductPropertyResponse;
import com.store.store.dto.ProductResponse;
import com.store.store.model.Product;
import com.store.store.model.ProductProperty;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;
import java.util.Set;

@Mapper(componentModel = "spring")
public interface ProductMapper {
    
    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "categoryName", source = "category.name")
    @Mapping(target = "properties", source = "properties", qualifiedByName = "mapProperties")
    @Mapping(target = "discountPercentage", ignore = true)
    @Mapping(target = "discountPrice", ignore = true)
    ProductResponse toResponse(Product product);
    
    @Named("mapProperties")
    default List<ProductPropertyResponse> mapProperties(Set<ProductProperty> properties) {
        return toPropertyResponseList(properties);
    }
    
    List<ProductResponse> toResponseList(List<Product> products);
    
    default ProductPropertyResponse toPropertyResponse(ProductProperty property) {
        if (property == null) {
            return null;
        }
        ProductPropertyResponse response = new ProductPropertyResponse();
        response.setId(property.getId());
        response.setName(property.getName());
        response.setValue(property.getValue());
        response.setSearchable(property.isSearchable());
        return response;
    }
    
    default List<ProductPropertyResponse> toPropertyResponseList(Set<ProductProperty> properties) {
        if (properties == null || properties.isEmpty()) {
            return null;
        }
        return properties.stream()
                .map(this::toPropertyResponse)
                .toList();
    }
}

