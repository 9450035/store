package com.store.store.service;

import com.store.store.model.*;
import com.store.store.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private DiscountCodeRepository discountCodeRepository;

    @Autowired
    private GeneralDiscountRepository generalDiscountRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public Order checkout(Long userId, String discountCode, BigDecimal taxRate) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Cart is empty"));

        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        Order order = new Order();
        order.setOrderNumber("ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        order.setUser(userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found")));
        order.setStatus(Order.OrderStatus.PENDING);

        BigDecimal subtotal = BigDecimal.ZERO;

        // Create order items and calculate subtotal
        for (CartItem cartItem : cart.getItems()) {
            Product product = cartItem.getProduct();
            
            if (product.getStockQuantity() < cartItem.getQuantity()) {
                throw new RuntimeException("Insufficient stock for product: " + product.getName());
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setUnitPrice(product.getPrice());
            orderItem.setTotalPrice(product.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
            
            order.getItems().add(orderItem);
            subtotal = subtotal.add(orderItem.getTotalPrice());

            // Update stock
            product.setStockQuantity(product.getStockQuantity() - cartItem.getQuantity());
            productRepository.save(product);
        }

        // Apply discount code if provided
        BigDecimal discountAmount = BigDecimal.ZERO;
        if (discountCode != null && !discountCode.isEmpty()) {
            DiscountCode code = discountCodeRepository
                    .findByCodeAndActiveTrueAndStartDateBeforeAndEndDateAfter(
                            discountCode, LocalDateTime.now(), LocalDateTime.now())
                    .orElse(null);

            if (code != null && code.getCurrentUses() < code.getMaxUses()) {
                discountAmount = subtotal.multiply(code.getDiscountPercentage())
                        .divide(BigDecimal.valueOf(100));
                order.setDiscountCode(code);
                code.setCurrentUses(code.getCurrentUses() + 1);
                discountCodeRepository.save(code);
            }
        } else {
            // Apply general discount if available
            GeneralDiscount generalDiscount = generalDiscountRepository
                    .findActiveDiscount(LocalDateTime.now())
                    .orElse(null);

            if (generalDiscount != null) {
                discountAmount = subtotal.multiply(generalDiscount.getDiscountPercentage())
                        .divide(BigDecimal.valueOf(100));
            }
        }

        // Calculate tax
        BigDecimal taxableAmount = subtotal.subtract(discountAmount);
        BigDecimal taxAmount = taxableAmount.multiply(taxRate != null ? taxRate : BigDecimal.ZERO)
                .divide(BigDecimal.valueOf(100));

        order.setTotalAmount(subtotal.subtract(discountAmount).add(taxAmount));
        order.setDiscountAmount(discountAmount);
        order.setTaxAmount(taxAmount);

        order = orderRepository.save(order);

        // Clear cart
        cartItemRepository.deleteByCartId(cart.getId());

        return order;
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }

    public Order getOrderByOrderNumber(String orderNumber) {
        return orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }

    @Transactional
    public Order updateOrderStatus(Long id, Order.OrderStatus status) {
        Order order = getOrderById(id);
        order.setStatus(status);
        return orderRepository.save(order);
    }
}





