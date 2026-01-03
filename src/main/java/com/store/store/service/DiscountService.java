package com.store.store.service;

import com.store.store.model.DiscountCode;
import com.store.store.model.GeneralDiscount;
import com.store.store.repository.DiscountCodeRepository;
import com.store.store.repository.GeneralDiscountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
public class DiscountService {

    @Autowired
    private DiscountCodeRepository discountCodeRepository;

    @Autowired
    private GeneralDiscountRepository generalDiscountRepository;

    @Transactional
    public DiscountCode createDiscountCode(String code, BigDecimal discountPercentage,
                                          LocalDateTime startDate, LocalDateTime endDate, Integer maxUses) {
        if (discountCodeRepository.findByCode(code).isPresent()) {
            throw new RuntimeException("Discount code already exists");
        }

        DiscountCode discountCode = new DiscountCode();
        discountCode.setCode(code);
        discountCode.setDiscountPercentage(discountPercentage);
        discountCode.setStartDate(startDate);
        discountCode.setEndDate(endDate);
        discountCode.setMaxUses(maxUses);
        discountCode.setActive(true);

        return discountCodeRepository.save(discountCode);
    }

    public Page<DiscountCode> getAllDiscountCodes(Pageable pageable) {
        return discountCodeRepository.findAll(pageable);
    }

    public DiscountCode getDiscountCodeById(Long id) {
        return discountCodeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Discount code not found"));
    }

    @Transactional
    public DiscountCode updateDiscountCode(Long id, String code, BigDecimal discountPercentage,
                                           LocalDateTime startDate, LocalDateTime endDate, Integer maxUses) {
        DiscountCode discountCode = getDiscountCodeById(id);
        discountCode.setCode(code);
        discountCode.setDiscountPercentage(discountPercentage);
        discountCode.setStartDate(startDate);
        discountCode.setEndDate(endDate);
        discountCode.setMaxUses(maxUses);

        return discountCodeRepository.save(discountCode);
    }

    @Transactional
    public void deleteDiscountCode(Long id) {
        DiscountCode discountCode = getDiscountCodeById(id);
        discountCode.setActive(false);
        discountCodeRepository.save(discountCode);
    }

    @Transactional
    public GeneralDiscount createGeneralDiscount(BigDecimal discountPercentage,
                                                LocalDateTime startDate, LocalDateTime endDate) {
        GeneralDiscount generalDiscount = new GeneralDiscount();
        generalDiscount.setDiscountPercentage(discountPercentage);
        generalDiscount.setStartDate(startDate);
        generalDiscount.setEndDate(endDate);
        generalDiscount.setActive(true);

        return generalDiscountRepository.save(generalDiscount);
    }

    public Page<GeneralDiscount> getAllGeneralDiscounts(Pageable pageable) {
        return generalDiscountRepository.findAll(pageable);
    }

    public GeneralDiscount getActiveGeneralDiscount() {
        return generalDiscountRepository.findActiveDiscount(LocalDateTime.now())
                .orElse(null);
    }
}



