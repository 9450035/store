package com.store.store.mapper;

import com.store.store.dto.AddressResponse;
import com.store.store.model.Address;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AddressMapper {
    
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "defaultAddress", source = "defaultAddress")
    AddressResponse toResponse(Address address);
    
    List<AddressResponse> toResponseList(List<Address> addresses);
}

