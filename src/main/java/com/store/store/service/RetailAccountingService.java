package com.store.store.service;

import com.store.store.model.*;
import com.store.store.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
public class RetailAccountingService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private SupplierRepository supplierRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private StockMovementRepository stockMovementRepository;

    @Autowired
    private UserRepository userRepository;

    // Sales Management
    public Page<Order> getAllSales(Pageable pageable) {
        return orderRepository.findAll(pageable);
    }

    public Order getSaleById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Sale not found"));
    }

    // Inventory Management
    public Page<Product> getAllProducts(Pageable pageable) {
        return productRepository.findAll(pageable);
    }

    public Page<Product> getLowStockProducts(int threshold, Pageable pageable) {
        Page<Product> allProducts = productRepository.findAll(pageable);
        List<Product> lowStock = allProducts.getContent().stream()
                .filter(p -> p.getStockQuantity() <= threshold)
                .collect(Collectors.toList());
        return new org.springframework.data.domain.PageImpl<>(lowStock, pageable, lowStock.size());
    }

    // Customer & Supplier Management
    public Page<User> getAllCustomers(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    public Page<Supplier> getAllSuppliers(Pageable pageable) {
        return supplierRepository.findAll(pageable);
    }

    @Transactional
    public Supplier createSupplier(String name, String contactPerson, String phoneNumber,
                                   String email, String address) {
        Supplier supplier = new Supplier();
        supplier.setName(name);
        supplier.setContactPerson(contactPerson);
        supplier.setPhoneNumber(phoneNumber);
        supplier.setEmail(email);
        supplier.setAddress(address);
        return supplierRepository.save(supplier);
    }

    // Stock In / Stock Out
    @Transactional
    public StockMovement recordStockIn(Long productId, Long supplierId, Integer quantity,
                                       BigDecimal unitPrice, String description) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        StockMovement movement = new StockMovement();
        movement.setProduct(product);
        if (supplierId != null) {
            movement.setSupplier(supplierRepository.findById(supplierId).orElse(null));
        }
        movement.setType(StockMovement.MovementType.STOCK_IN);
        movement.setQuantity(quantity);
        movement.setUnitPrice(unitPrice);
        movement.setDescription(description);

        // Update stock
        product.setStockQuantity(product.getStockQuantity() + quantity);
        productRepository.save(product);

        return stockMovementRepository.save(movement);
    }

    @Transactional
    public StockMovement recordStockOut(Long productId, Integer quantity, String description) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (product.getStockQuantity() < quantity) {
            throw new RuntimeException("Insufficient stock");
        }

        StockMovement movement = new StockMovement();
        movement.setProduct(product);
        movement.setType(StockMovement.MovementType.STOCK_OUT);
        movement.setQuantity(quantity);
        movement.setUnitPrice(product.getPrice());
        movement.setDescription(description);

        // Update stock
        product.setStockQuantity(product.getStockQuantity() - quantity);
        productRepository.save(product);

        return stockMovementRepository.save(movement);
    }

    // Payments & Cash Management
    @Transactional
    public Payment recordCustomerPayment(Long orderId, BigDecimal amount, String description) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setAmount(amount);
        payment.setType(Payment.PaymentType.CUSTOMER_PAYMENT);
        payment.setStatus(Payment.PaymentStatus.COMPLETED);
        payment.setDescription(description);

        return paymentRepository.save(payment);
    }

    @Transactional
    public Payment recordSupplierPayment(Long supplierId, BigDecimal amount, String description) {
        Supplier supplier = supplierRepository.findById(supplierId)
                .orElseThrow(() -> new RuntimeException("Supplier not found"));

        Payment payment = new Payment();
        payment.setSupplier(supplier);
        payment.setAmount(amount);
        payment.setType(Payment.PaymentType.SUPPLIER_PAYMENT);
        payment.setStatus(Payment.PaymentStatus.COMPLETED);
        payment.setDescription(description);

        return paymentRepository.save(payment);
    }

    public BigDecimal getCashRegisterBalance() {
        BigDecimal customerPayments = paymentRepository.getCustomerPaymentsByMonth(
                LocalDateTime.now().getYear(), LocalDateTime.now().getMonthValue());
        BigDecimal supplierPayments = paymentRepository.getSupplierPaymentsByMonth(
                LocalDateTime.now().getYear(), LocalDateTime.now().getMonthValue());

        customerPayments = customerPayments != null ? customerPayments : BigDecimal.ZERO;
        supplierPayments = supplierPayments != null ? supplierPayments : BigDecimal.ZERO;

        return customerPayments.subtract(supplierPayments);
    }

    // Reports
    public Map<String, Object> getSalesReport(LocalDateTime startDate, LocalDateTime endDate) {
        List<Order> orders = orderRepository.findAll().stream()
                .filter(o -> !o.getCreatedAt().isBefore(startDate) && !o.getCreatedAt().isAfter(endDate))
                .filter(o -> o.getStatus() != Order.OrderStatus.CANCELLED)
                .collect(Collectors.toList());

        BigDecimal totalSales = orders.stream()
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> report = new HashMap<>();
        report.put("totalSales", totalSales);
        report.put("totalOrders", orders.size());
        report.put("orders", orders);
        return report;
    }

    public List<Map<String, Object>> getBestSellingProductsReport(LocalDateTime startDate, LocalDateTime endDate) {
        List<Order> orders = orderRepository.findAll().stream()
                .filter(o -> !o.getCreatedAt().isBefore(startDate) && !o.getCreatedAt().isAfter(endDate))
                .filter(o -> o.getStatus() != Order.OrderStatus.CANCELLED)
                .collect(Collectors.toList());

        Map<Long, Integer> productQuantities = new HashMap<>();
        for (Order order : orders) {
            for (OrderItem item : order.getItems()) {
                productQuantities.merge(item.getProduct().getId(), item.getQuantity(), Integer::sum);
            }
        }

        return productQuantities.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .map(entry -> {
                    Product product = productRepository.findById(entry.getKey()).orElse(null);
                    Map<String, Object> map = new HashMap<>();
                    map.put("productId", entry.getKey());
                    map.put("productName", product != null ? product.getName() : "Unknown");
                    map.put("totalQuantity", entry.getValue());
                    return map;
                })
                .collect(Collectors.toList());
    }

    public Page<Product> getCurrentInventoryReport(Pageable pageable) {
        return productRepository.findAll(pageable);
    }
}

