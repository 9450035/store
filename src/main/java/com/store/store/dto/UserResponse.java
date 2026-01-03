package com.store.store.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private Long id;
    private String username;
    private String phoneNumber;
    private String email;
    private String firstName;
    private String lastName;
    private String address;
    private boolean enabled;
    private LocalDateTime createdAt;
}




