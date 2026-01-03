package com.store.store.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddressResponse {
    private Long id;
    private Long userId;
    private String state;
    private String city;
    private String street;
    private String homeNumber;
    private String postalCode;
    private String description;
    private Boolean defaultAddress;
    private LocalDateTime createdAt;
    private boolean active;
}

