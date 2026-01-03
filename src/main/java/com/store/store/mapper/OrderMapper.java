package com.store.store.mapper;

import com.store.store.dto.OrderItemResponse;
import com.store.store.dto.OrderResponse;
import com.store.store.model.Order;
import com.store.store.model.OrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;
import java.util.Set;

@Mapper(componentModel = "spring")
public interface OrderMapper {
    
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "userName", source = "user.username")
    @Mapping(target = "discountCode", source = "discountCode.code")
    @Mapping(target = "status", source = "status", defaultValue = "PENDING")
    @Mapping(target = "items", source = "items", qualifiedByName = "mapOrderItems")
    OrderResponse toResponse(Order order);
    
    @Named("mapOrderItems")
    default List<OrderItemResponse> mapOrderItems(Set<OrderItem> items) {
        return toItemResponseList(items);
    }
    
    List<OrderResponse> toResponseList(List<Order> orders);
    
    default OrderItemResponse toItemResponse(OrderItem item) {
        if (item == null || item.getProduct() == null) {
            return null;
        }
        OrderItemResponse response = new OrderItemResponse();
        response.setId(item.getId());
        response.setProductId(item.getProduct().getId());
        response.setProductName(item.getProduct().getName());
        response.setQuantity(item.getQuantity());
        response.setUnitPrice(item.getUnitPrice());
        response.setTotalPrice(item.getTotalPrice());
        return response;
    }
    
    default List<OrderItemResponse> toItemResponseList(Set<OrderItem> items) {
        if (items == null || items.isEmpty()) {
            return null;
        }
        return items.stream()
                .map(this::toItemResponse)
                .filter(item -> item != null)
                .toList();
    }
}

