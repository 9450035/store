package com.store.store.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductFilterResponse {
    private String propertyName;
    private List<String> availableValues;
    private Map<String, Long> valueCounts; // Map of value -> product count

    // Inner class to hold value and count during processing
    @Data
    @AllArgsConstructor
    public static class ValueInfo {
        private String value;
        private Long count;
    }
}
