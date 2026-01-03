package com.store.store.service;

import com.store.store.dto.ProductResponse;
import com.store.store.mapper.ProductMapper;
import com.store.store.model.BestSell;
import com.store.store.model.Order;
import com.store.store.model.OrderItem;
import com.store.store.model.Product;
import com.store.store.repository.BestSellRepository;
import com.store.store.repository.OrderRepository;
import com.store.store.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class BestSellService {

    @Autowired
    private BestSellRepository bestSellRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private ProductDiscountService productDiscountService;

    /**
     * Get best-selling products for a specific interval (week, month, year)
     * Combines actual sales data with manually added products
     */
    public Page<ProductResponse> getBestSellingProducts(String interval, int limit, Pageable pageable) {
        LocalDateTime startDate = getStartDateForInterval(interval);
        LocalDateTime endDate = LocalDateTime.now();

        // Get actual best-selling products from orders
        List<Object[]> salesResults = orderRepository.getTopSellingProductsByDateRange(startDate, endDate);
        
        // Convert to map for easy lookup
        Map<Long, Long> productSalesMap = new HashMap<>();
        for (Object[] result : salesResults) {
            if (productSalesMap.size() >= limit) break;
            Long productId = (Long) result[0];
            Long quantity = ((Number) result[1]).longValue();
            productSalesMap.put(productId, quantity);
        }

        // Get manually added best sells
        List<BestSell> manualBestSells = bestSellRepository.findByActiveTrueOrderByDisplayOrderAsc();
        Set<Long> manualProductIds = manualBestSells.stream()
                .map(bs -> bs.getProduct().getId())
                .collect(Collectors.toSet());

        // Combine: manual products first, then actual best sellers
        List<Long> combinedProductIds = new ArrayList<>();
        
        // Add manual products first
        for (BestSell bestSell : manualBestSells) {
            combinedProductIds.add(bestSell.getProduct().getId());
        }
        
        // Add actual best sellers that aren't already in manual list
        for (Object[] result : salesResults) {
            Long productId = (Long) result[0];
            if (!manualProductIds.contains(productId) && combinedProductIds.size() < limit) {
                combinedProductIds.add(productId);
            }
        }

        // Fetch products
        List<Product> products = productRepository.findAllById(combinedProductIds);
        
        // Sort: manual products first (by displayOrder), then by sales quantity
        products.sort((p1, p2) -> {
            boolean p1Manual = manualProductIds.contains(p1.getId());
            boolean p2Manual = manualProductIds.contains(p2.getId());
            
            if (p1Manual && !p2Manual) return -1;
            if (!p1Manual && p2Manual) return 1;
            if (p1Manual && p2Manual) {
                // Both manual - sort by displayOrder
                BestSell bs1 = manualBestSells.stream()
                        .filter(bs -> bs.getProduct().getId().equals(p1.getId()))
                        .findFirst().orElse(null);
                BestSell bs2 = manualBestSells.stream()
                        .filter(bs -> bs.getProduct().getId().equals(p2.getId()))
                        .findFirst().orElse(null);
                if (bs1 != null && bs2 != null) {
                    return Integer.compare(bs1.getDisplayOrder(), bs2.getDisplayOrder());
                }
            }
            
            // Both from sales - sort by quantity
            Long qty1 = productSalesMap.getOrDefault(p1.getId(), 0L);
            Long qty2 = productSalesMap.getOrDefault(p2.getId(), 0L);
            return Long.compare(qty2, qty1); // Descending
        });

        // Convert to ProductResponse with discount info
        List<ProductResponse> responses = products.stream()
                .map(p -> {
                    ProductResponse response = productMapper.toResponse(p);
                    response.setDiscountPercentage(productDiscountService.getEffectiveDiscountPercentage(p));
                    response.setDiscountPrice(productDiscountService.calculateDiscountPrice(p));
                    return response;
                })
                .collect(Collectors.toList());

        // Create a page from the list
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), responses.size());
        List<ProductResponse> pageContent = start < responses.size() ? responses.subList(start, end) : Collections.emptyList();
        
        return new org.springframework.data.domain.PageImpl<>(
                pageContent, 
                pageable, 
                responses.size()
        );
    }

    /**
     * Add a product to best sells manually
     */
    @Transactional
    public BestSell addProductToBestSells(Long productId, Integer displayOrder) {
        if (bestSellRepository.existsByProductId(productId)) {
            throw new RuntimeException("Product is already in best sells");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        BestSell bestSell = new BestSell();
        bestSell.setProduct(product);
        bestSell.setDisplayOrder(displayOrder != null ? displayOrder : getNextDisplayOrder());
        bestSell.setActive(true);

        return bestSellRepository.save(bestSell);
    }

    /**
     * Remove a product from best sells
     */
    @Transactional
    public void removeProductFromBestSells(Long productId) {
        BestSell bestSell = bestSellRepository.findByProductId(productId)
                .orElseThrow(() -> new RuntimeException("Product is not in best sells"));
        bestSellRepository.delete(bestSell);
    }

    /**
     * Update display order of a product in best sells
     */
    @Transactional
    public BestSell updateDisplayOrder(Long productId, Integer displayOrder) {
        BestSell bestSell = bestSellRepository.findByProductId(productId)
                .orElseThrow(() -> new RuntimeException("Product is not in best sells"));
        bestSell.setDisplayOrder(displayOrder);
        return bestSellRepository.save(bestSell);
    }

    /**
     * Get all manually added best sells
     */
    public List<ProductResponse> getAllManualBestSells() {
        List<BestSell> bestSells = bestSellRepository.findByActiveTrueOrderByDisplayOrderAsc();
        return bestSells.stream()
                .map(bs -> {
                    ProductResponse response = productMapper.toResponse(bs.getProduct());
                    response.setDiscountPercentage(productDiscountService.getEffectiveDiscountPercentage(bs.getProduct()));
                    response.setDiscountPrice(productDiscountService.calculateDiscountPrice(bs.getProduct()));
                    return response;
                })
                .collect(Collectors.toList());
    }

    private LocalDateTime getStartDateForInterval(String interval) {
        LocalDateTime now = LocalDateTime.now();
        switch (interval.toUpperCase()) {
            case "WEEK":
                return now.minusWeeks(1);
            case "MONTH":
                return now.minusMonths(1);
            case "YEAR":
                return now.minusYears(1);
            default:
                throw new RuntimeException("Invalid interval. Use: WEEK, MONTH, or YEAR");
        }
    }

    private Integer getNextDisplayOrder() {
        Optional<BestSell> lastBestSell = bestSellRepository.findByActiveTrueOrderByDisplayOrderAsc()
                .stream()
                .max(Comparator.comparing(BestSell::getDisplayOrder));
        return lastBestSell.map(bs -> bs.getDisplayOrder() + 1).orElse(0);
    }
}

