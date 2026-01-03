package com.store.store.mapper;

import com.store.store.dto.CartItemResponse;
import com.store.store.dto.CartResponse;
import com.store.store.model.Cart;
import com.store.store.model.CartItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;
import java.util.Set;

@Mapper(componentModel = "spring")
public interface CartMapper {
    
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "items", source = "items", qualifiedByName = "mapCartItems")
    CartResponse toResponse(Cart cart);
    
    @Named("mapCartItems")
    default List<CartItemResponse> mapCartItems(Set<CartItem> items) {
        return toItemResponseList(items);
    }
    
    default CartItemResponse toItemResponse(CartItem item) {
        if (item == null || item.getProduct() == null) {
            return null;
        }
        CartItemResponse response = new CartItemResponse();
        response.setId(item.getId());
        response.setProductId(item.getProduct().getId());
        response.setProductName(item.getProduct().getName());
        response.setProductImageUrl(item.getProduct().getImageUrl());
        response.setProductPrice(item.getProduct().getPrice());
        response.setQuantity(item.getQuantity());
        return response;
    }
    
    default List<CartItemResponse> toItemResponseList(Set<CartItem> items) {
        if (items == null || items.isEmpty()) {
            return null;
        }
        return items.stream()
                .map(this::toItemResponse)
                .filter(item -> item != null)
                .toList();
    }
}

