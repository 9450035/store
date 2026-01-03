package com.store.store.service;

import com.store.store.model.Product;
import com.store.store.repository.GeneralDiscountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Service
public class ProductDiscountService {

    @Autowired
    private GeneralDiscountRepository generalDiscountRepository;

    public BigDecimal getEffectiveDiscountPercentage(Product product) {
        BigDecimal productDiscount = product.getDiscountPercentage();
        BigDecimal generalDiscount = getActiveGeneralDiscountPercentage();
        
        // Use product-specific discount if available, otherwise use general discount
        if (productDiscount != null && productDiscount.compareTo(BigDecimal.ZERO) > 0) {
            return productDiscount;
        }
        return generalDiscount != null ? generalDiscount : BigDecimal.ZERO;
    }

    public BigDecimal calculateDiscountPrice(Product product) {
        BigDecimal price = product.getPrice();
        BigDecimal discountPercentage = getEffectiveDiscountPercentage(product);
        
        if (discountPercentage == null || discountPercentage.compareTo(BigDecimal.ZERO) <= 0) {
            return price;
        }
        
        BigDecimal discountAmount = price.multiply(discountPercentage)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal discountPrice = price.subtract(discountAmount);
        
        return discountPrice.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal getActiveGeneralDiscountPercentage() {
        return generalDiscountRepository.findActiveDiscount(LocalDateTime.now())
                .map(discount -> discount.getDiscountPercentage())
                .orElse(null);
    }
}



