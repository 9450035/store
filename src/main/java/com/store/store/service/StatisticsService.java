package com.store.store.service;

import com.store.store.model.Product;
import com.store.store.repository.OrderRepository;
import com.store.store.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatisticsService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    public BigDecimal getAccountBalanceByMonth(int year, int month) {
        BigDecimal amount = orderRepository.getTotalAmountByMonth(year, month);
        return amount != null ? amount : BigDecimal.ZERO;
    }

    public BigDecimal getAccountBalanceByYear(int year) {
        BigDecimal amount = orderRepository.getTotalAmountByYear(year);
        return amount != null ? amount : BigDecimal.ZERO;
    }

    public BigDecimal getAccountBalanceBySeason(int year, String season) {
        LocalDateTime startDate;
        LocalDateTime endDate;

        switch (season.toUpperCase()) {
            case "SPRING":
                startDate = LocalDateTime.of(year, 3, 1, 0, 0);
                endDate = LocalDateTime.of(year, 5, 31, 23, 59);
                break;
            case "SUMMER":
                startDate = LocalDateTime.of(year, 6, 1, 0, 0);
                endDate = LocalDateTime.of(year, 8, 31, 23, 59);
                break;
            case "FALL":
            case "AUTUMN":
                startDate = LocalDateTime.of(year, 9, 1, 0, 0);
                endDate = LocalDateTime.of(year, 11, 30, 23, 59);
                break;
            case "WINTER":
                startDate = LocalDateTime.of(year, 12, 1, 0, 0);
                endDate = LocalDateTime.of(year + 1, 2, 28, 23, 59);
                break;
            default:
                throw new RuntimeException("Invalid season");
        }

        BigDecimal amount = orderRepository.getTotalAmountByDateRange(startDate, endDate);
        return amount != null ? amount : BigDecimal.ZERO;
    }

    public List<Map<String, Object>> getTopSellingProductsByMonth(int year, int month, int limit) {
        List<Object[]> results = orderRepository.getTopSellingProductsByMonth(year, month);
        return formatProductStatistics(results, limit, "quantity");
    }

    public List<Map<String, Object>> getTopSellingProductsByYear(int year, int limit) {
        List<Object[]> results = orderRepository.getTopSellingProductsByYear(year);
        return formatProductStatistics(results, limit, "quantity");
    }

    public List<Map<String, Object>> getTopSellingProductsBySeason(int year, String season, int limit) {
        LocalDateTime startDate;
        LocalDateTime endDate;

        switch (season.toUpperCase()) {
            case "SPRING":
                startDate = LocalDateTime.of(year, 3, 1, 0, 0);
                endDate = LocalDateTime.of(year, 5, 31, 23, 59);
                break;
            case "SUMMER":
                startDate = LocalDateTime.of(year, 6, 1, 0, 0);
                endDate = LocalDateTime.of(year, 8, 31, 23, 59);
                break;
            case "FALL":
            case "AUTUMN":
                startDate = LocalDateTime.of(year, 9, 1, 0, 0);
                endDate = LocalDateTime.of(year, 11, 30, 23, 59);
                break;
            case "WINTER":
                startDate = LocalDateTime.of(year, 12, 1, 0, 0);
                endDate = LocalDateTime.of(year + 1, 2, 28, 23, 59);
                break;
            default:
                throw new RuntimeException("Invalid season");
        }

        // This would need a custom query, simplified here
        return Collections.emptyList();
    }

    public List<Map<String, Object>> getTopProfitableProductsByMonth(int year, int month, int limit) {
        List<Object[]> results = orderRepository.getTopProfitableProductsByMonth(year, month);
        return formatProductStatistics(results, limit, "profit");
    }

    public List<Map<String, Object>> getTopProfitableProductsByYear(int year, int limit) {
        List<Object[]> results = orderRepository.getTopProfitableProductsByYear(year);
        return formatProductStatistics(results, limit, "profit");
    }

    private List<Map<String, Object>> formatProductStatistics(List<Object[]> results, int limit, String type) {
        return results.stream()
                .limit(limit)
                .map(result -> {
                    Long productId = (Long) result[0];
                    Number value = (Number) result[1];
                    Product product = productRepository.findById(productId).orElse(null);

                    Map<String, Object> map = new HashMap<>();
                    map.put("productId", productId);
                    map.put("productName", product != null ? product.getName() : "Unknown");
                    map.put(type, value);
                    return map;
                })
                .collect(Collectors.toList());
    }
}





