package com.store.store.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BannerResponse {
    private Long id;
    private String imageUrl;
    private String action;
    private LocalDateTime releaseTime;
    private LocalDateTime expireTime;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}




