package com.store.store.controller;

import com.store.store.dto.BannerResponse;
import com.store.store.dto.CategoryResponse;
import com.store.store.dto.ProductResponse;
import com.store.store.dto.UserResponse;
import com.store.store.mapper.BannerMapper;
import com.store.store.mapper.CategoryMapper;
import com.store.store.mapper.OrderMapper;
import com.store.store.mapper.ProductMapper;
import com.store.store.mapper.UserMapper;
import com.store.store.model.Category;
import com.store.store.model.DiscountCode;
import com.store.store.model.GeneralDiscount;
import com.store.store.model.Product;
import com.store.store.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private ProductService productService;

    @Autowired
    private DiscountService discountService;

    @Autowired
    private StatisticsService statisticsService;

    @Autowired
    private RetailAccountingService retailAccountingService;

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private com.store.store.service.ProductDiscountService productDiscountService;

    @Autowired
    private com.store.store.service.BestSellService bestSellService;

    @Autowired
    private com.store.store.service.BannerService bannerService;

    @Autowired
    private BannerMapper bannerMapper;

    @Autowired
    private OrderMapper orderMapper;

    // Banner Management
    @PostMapping("/banners")
    public ResponseEntity<BannerResponse> createBanner(
            @RequestParam String action,
            @RequestParam String releaseTime,
            @RequestParam String expireTime,
            @RequestParam MultipartFile image) {
        com.store.store.model.Banner banner = bannerService.createBanner(
                action,
                java.time.LocalDateTime.parse(releaseTime),
                java.time.LocalDateTime.parse(expireTime),
                image);
        return ResponseEntity.ok(bannerMapper.toResponse(banner));
    }

    @GetMapping("/banners")
    public ResponseEntity<Page<BannerResponse>> getAllBanners(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<com.store.store.model.Banner> banners = bannerService.getAllBanners(pageable);
        return ResponseEntity.ok(banners.map(bannerMapper::toResponse));
    }

    @GetMapping("/banners/active")
    public ResponseEntity<Page<BannerResponse>> getActiveBanners(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<com.store.store.model.Banner> banners = bannerService.getActiveBanners(pageable);
        return ResponseEntity.ok(banners.map(bannerMapper::toResponse));
    }

    @GetMapping("/banners/{id}")
    public ResponseEntity<BannerResponse> getBanner(@PathVariable Long id) {
        com.store.store.model.Banner banner = bannerService.getBannerById(id);
        return ResponseEntity.ok(bannerMapper.toResponse(banner));
    }

    @PutMapping("/banners/{id}")
    public ResponseEntity<BannerResponse> updateBanner(
            @PathVariable Long id,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String releaseTime,
            @RequestParam(required = false) String expireTime,
            @RequestParam(required = false) MultipartFile image,
            @RequestParam(required = false) Boolean active) {
        com.store.store.model.Banner banner = bannerService.updateBanner(
                id,
                action,
                releaseTime != null ? java.time.LocalDateTime.parse(releaseTime) : null,
                expireTime != null ? java.time.LocalDateTime.parse(expireTime) : null,
                image,
                active);
        return ResponseEntity.ok(bannerMapper.toResponse(banner));
    }

    @DeleteMapping("/banners/{id}")
    public ResponseEntity<Void> deleteBanner(@PathVariable Long id) {
        bannerService.deleteBanner(id);
        return ResponseEntity.ok().build();
    }

    // Category Management
    @PostMapping("/categories")
    public ResponseEntity<CategoryResponse> createCategory(
            @RequestParam String name,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) Long parentCategoryId,
            @RequestParam(required = false) MultipartFile image) {
        Category category = categoryService.createCategory(name, description, parentCategoryId, image);
        return ResponseEntity.ok(categoryMapper.toResponse(category));
    }

    @GetMapping("/categories")
    public ResponseEntity<Page<CategoryResponse>> getAllCategories(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Category> categories = categoryService.getAllCategories(pageable);
        return ResponseEntity.ok(categories.map(categoryMapper::toResponse));
    }

    @GetMapping("/categories/{id}")
    public ResponseEntity<CategoryResponse> getCategory(@PathVariable Long id) {
        Category category = categoryService.getCategoryById(id);
        return ResponseEntity.ok(categoryMapper.toResponse(category));
    }

    @PutMapping("/categories/{id}")
    public ResponseEntity<CategoryResponse> updateCategory(
            @PathVariable Long id,
            @RequestParam String name,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) Long parentCategoryId,
            @RequestParam(required = false) MultipartFile image) {
        Category category = categoryService.updateCategory(id, name, description, parentCategoryId, image);
        return ResponseEntity.ok(categoryMapper.toResponse(category));
    }

    @DeleteMapping("/categories/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.ok().build();
    }

    // Product Management
    @PostMapping("/products")
    public ResponseEntity<ProductResponse> createProduct(
            @RequestParam String name,
            @RequestParam(required = false) String description,
            @RequestParam BigDecimal price,
            @RequestParam Integer stockQuantity,
            @RequestParam(required = false) String code,
            @RequestParam Long categoryId,
            @RequestParam(required = false) MultipartFile image,
            @RequestParam(required = false) Map<String, String> properties,
            @RequestParam(required = false) BigDecimal discountPercentage) {
        Product product = productService.createProduct(name, description, price, stockQuantity,
                code, categoryId, image, properties, discountPercentage);
        ProductResponse response = productMapper.toResponse(product);
        response.setDiscountPercentage(productDiscountService.getEffectiveDiscountPercentage(product));
        response.setDiscountPrice(productDiscountService.calculateDiscountPrice(product));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/products")
    public ResponseEntity<Page<ProductResponse>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Product> products = productService.getAllProducts(pageable);
        return ResponseEntity.ok(products.map(p -> {
            ProductResponse response = productMapper.toResponse(p);
            response.setDiscountPercentage(productDiscountService.getEffectiveDiscountPercentage(p));
            response.setDiscountPrice(productDiscountService.calculateDiscountPrice(p));
            return response;
        }));
    }

    @GetMapping("/products/{id}")
    public ResponseEntity<ProductResponse> getProduct(@PathVariable Long id) {
        Product product = productService.getProductById(id);
        ProductResponse response = productMapper.toResponse(product);
        response.setDiscountPercentage(productDiscountService.getEffectiveDiscountPercentage(product));
        response.setDiscountPrice(productDiscountService.calculateDiscountPrice(product));
        return ResponseEntity.ok(response);
    }

    @PutMapping("/products/{id}")
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable Long id,
            @RequestParam String name,
            @RequestParam(required = false) String description,
            @RequestParam BigDecimal price,
            @RequestParam Integer stockQuantity,
            @RequestParam(required = false) String code,
            @RequestParam Long categoryId,
            @RequestParam(required = false) MultipartFile image,
            @RequestParam(required = false) Map<String, String> properties,
            @RequestParam(required = false) BigDecimal discountPercentage) {
        Product product = productService.updateProduct(id, name, description, price, stockQuantity,
                code, categoryId, image, properties, discountPercentage);
        ProductResponse response = productMapper.toResponse(product);
        response.setDiscountPercentage(productDiscountService.getEffectiveDiscountPercentage(product));
        response.setDiscountPrice(productDiscountService.calculateDiscountPrice(product));
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/products/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/products/{id}/properties/{propertyName}/searchable")
    public ResponseEntity<Void> updatePropertySearchable(
            @PathVariable Long id,
            @PathVariable String propertyName,
            @RequestParam boolean searchable) {
        productService.updateProductPropertySearchable(id, propertyName, searchable);
        return ResponseEntity.ok().build();
    }

    // Discount Management
    @PostMapping("/discount-codes")
    public ResponseEntity<DiscountCode> createDiscountCode(
            @RequestParam String code,
            @RequestParam BigDecimal discountPercentage,
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestParam Integer maxUses) {
        return ResponseEntity.ok(discountService.createDiscountCode(code, discountPercentage,
                LocalDateTime.parse(startDate), LocalDateTime.parse(endDate), maxUses));
    }

    @GetMapping("/discount-codes")
    public ResponseEntity<Page<DiscountCode>> getAllDiscountCodes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<DiscountCode> discountCodes = discountService.getAllDiscountCodes(pageable);
        return ResponseEntity.ok(discountCodes);
    }

    @PostMapping("/general-discounts")
    public ResponseEntity<GeneralDiscount> createGeneralDiscount(
            @RequestParam BigDecimal discountPercentage,
            @RequestParam String startDate,
            @RequestParam String endDate) {
        return ResponseEntity.ok(discountService.createGeneralDiscount(discountPercentage,
                LocalDateTime.parse(startDate), LocalDateTime.parse(endDate)));
    }

    // Statistics
    @GetMapping("/statistics/balance/month")
    public ResponseEntity<BigDecimal> getBalanceByMonth(@RequestParam int year, @RequestParam int month) {
        return ResponseEntity.ok(statisticsService.getAccountBalanceByMonth(year, month));
    }

    @GetMapping("/statistics/balance/year")
    public ResponseEntity<BigDecimal> getBalanceByYear(@RequestParam int year) {
        return ResponseEntity.ok(statisticsService.getAccountBalanceByYear(year));
    }

    @GetMapping("/statistics/balance/season")
    public ResponseEntity<BigDecimal> getBalanceBySeason(@RequestParam int year, @RequestParam String season) {
        return ResponseEntity.ok(statisticsService.getAccountBalanceBySeason(year, season));
    }

    @GetMapping("/statistics/top-selling/month")
    public ResponseEntity<List<Map<String, Object>>> getTopSellingByMonth(
            @RequestParam int year, @RequestParam int month, @RequestParam int limit) {
        return ResponseEntity.ok(statisticsService.getTopSellingProductsByMonth(year, month, limit));
    }

    @GetMapping("/statistics/top-selling/year")
    public ResponseEntity<List<Map<String, Object>>> getTopSellingByYear(
            @RequestParam int year, @RequestParam int limit) {
        return ResponseEntity.ok(statisticsService.getTopSellingProductsByYear(year, limit));
    }

    @GetMapping("/statistics/top-profitable/month")
    public ResponseEntity<List<Map<String, Object>>> getTopProfitableByMonth(
            @RequestParam int year, @RequestParam int month, @RequestParam int limit) {
        return ResponseEntity.ok(statisticsService.getTopProfitableProductsByMonth(year, month, limit));
    }

    @GetMapping("/statistics/top-profitable/year")
    public ResponseEntity<List<Map<String, Object>>> getTopProfitableByYear(
            @RequestParam int year, @RequestParam int limit) {
        return ResponseEntity.ok(statisticsService.getTopProfitableProductsByYear(year, limit));
    }

    // Retail Accounting
    @GetMapping("/accounting/sales")
    public ResponseEntity<Page<com.store.store.dto.OrderResponse>> getAllSales(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<com.store.store.model.Order> orders = retailAccountingService.getAllSales(pageable);
        return ResponseEntity.ok(orders.map(orderMapper::toResponse));
    }

    @GetMapping("/accounting/inventory")
    public ResponseEntity<Page<ProductResponse>> getInventory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Product> products = retailAccountingService.getAllProducts(pageable);
        return ResponseEntity.ok(products.map(p -> {
            ProductResponse response = productMapper.toResponse(p);
            response.setDiscountPercentage(productDiscountService.getEffectiveDiscountPercentage(p));
            response.setDiscountPrice(productDiscountService.calculateDiscountPrice(p));
            return response;
        }));
    }

    @GetMapping("/accounting/inventory/low-stock")
    public ResponseEntity<Page<ProductResponse>> getLowStockProducts(
            @RequestParam int threshold,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Product> products = retailAccountingService.getLowStockProducts(threshold, pageable);
        return ResponseEntity.ok(products.map(p -> {
            ProductResponse response = productMapper.toResponse(p);
            response.setDiscountPercentage(productDiscountService.getEffectiveDiscountPercentage(p));
            response.setDiscountPrice(productDiscountService.calculateDiscountPrice(p));
            return response;
        }));
    }

    @GetMapping("/accounting/customers")
    public ResponseEntity<Page<UserResponse>> getAllCustomers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<com.store.store.model.User> users = retailAccountingService.getAllCustomers(pageable);
        return ResponseEntity.ok(users.map(userMapper::toResponse));
    }

    @PostMapping("/accounting/suppliers")
    public ResponseEntity<com.store.store.model.Supplier> createSupplier(
            @RequestParam String name,
            @RequestParam(required = false) String contactPerson,
            @RequestParam(required = false) String phoneNumber,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String address) {
        return ResponseEntity.ok(retailAccountingService.createSupplier(name, contactPerson, phoneNumber, email, address));
    }

    @GetMapping("/accounting/suppliers")
    public ResponseEntity<Page<com.store.store.model.Supplier>> getAllSuppliers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<com.store.store.model.Supplier> suppliers = retailAccountingService.getAllSuppliers(pageable);
        return ResponseEntity.ok(suppliers);
    }

    @PostMapping("/accounting/stock-in")
    public ResponseEntity<com.store.store.model.StockMovement> recordStockIn(
            @RequestParam Long productId,
            @RequestParam(required = false) Long supplierId,
            @RequestParam Integer quantity,
            @RequestParam BigDecimal unitPrice,
            @RequestParam(required = false) String description) {
        return ResponseEntity.ok(retailAccountingService.recordStockIn(productId, supplierId, quantity, unitPrice, description));
    }

    @PostMapping("/accounting/stock-out")
    public ResponseEntity<com.store.store.model.StockMovement> recordStockOut(
            @RequestParam Long productId,
            @RequestParam Integer quantity,
            @RequestParam(required = false) String description) {
        return ResponseEntity.ok(retailAccountingService.recordStockOut(productId, quantity, description));
    }

    @PostMapping("/accounting/payments/customer")
    public ResponseEntity<com.store.store.model.Payment> recordCustomerPayment(
            @RequestParam Long orderId,
            @RequestParam BigDecimal amount,
            @RequestParam(required = false) String description) {
        return ResponseEntity.ok(retailAccountingService.recordCustomerPayment(orderId, amount, description));
    }

    @PostMapping("/accounting/payments/supplier")
    public ResponseEntity<com.store.store.model.Payment> recordSupplierPayment(
            @RequestParam Long supplierId,
            @RequestParam BigDecimal amount,
            @RequestParam(required = false) String description) {
        return ResponseEntity.ok(retailAccountingService.recordSupplierPayment(supplierId, amount, description));
    }

    @GetMapping("/accounting/cash-register")
    public ResponseEntity<BigDecimal> getCashRegisterBalance() {
        return ResponseEntity.ok(retailAccountingService.getCashRegisterBalance());
    }

    @GetMapping("/accounting/reports/sales")
    public ResponseEntity<Map<String, Object>> getSalesReport(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        return ResponseEntity.ok(retailAccountingService.getSalesReport(
                LocalDateTime.parse(startDate), LocalDateTime.parse(endDate)));
    }

    @GetMapping("/accounting/reports/best-selling")
    public ResponseEntity<List<Map<String, Object>>> getBestSellingProductsReport(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        return ResponseEntity.ok(retailAccountingService.getBestSellingProductsReport(
                LocalDateTime.parse(startDate), LocalDateTime.parse(endDate)));
    }

    @GetMapping("/accounting/reports/inventory")
    public ResponseEntity<Page<ProductResponse>> getInventoryReport(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Product> products = retailAccountingService.getCurrentInventoryReport(pageable);
        return ResponseEntity.ok(products.map(p -> {
            ProductResponse response = productMapper.toResponse(p);
            response.setDiscountPercentage(productDiscountService.getEffectiveDiscountPercentage(p));
            response.setDiscountPrice(productDiscountService.calculateDiscountPrice(p));
            return response;
        }));
    }

    // Best Sells Management
    @GetMapping("/best-sells")
    public ResponseEntity<Page<ProductResponse>> getBestSellingProducts(
            @RequestParam String interval, // WEEK, MONTH, YEAR
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(bestSellService.getBestSellingProducts(interval, limit, pageable));
    }

    @PostMapping("/best-sells/products/{productId}")
    public ResponseEntity<Map<String, String>> addProductToBestSells(
            @PathVariable Long productId,
            @RequestParam(required = false) Integer displayOrder) {
        bestSellService.addProductToBestSells(productId, displayOrder);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Product added to best sells successfully");
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/best-sells/products/{productId}")
    public ResponseEntity<Map<String, String>> removeProductFromBestSells(@PathVariable Long productId) {
        bestSellService.removeProductFromBestSells(productId);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Product removed from best sells successfully");
        return ResponseEntity.ok(response);
    }

    @PutMapping("/best-sells/products/{productId}/order")
    public ResponseEntity<Map<String, String>> updateBestSellOrder(
            @PathVariable Long productId,
            @RequestParam Integer displayOrder) {
        bestSellService.updateDisplayOrder(productId, displayOrder);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Display order updated successfully");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/best-sells/manual")
    public ResponseEntity<List<ProductResponse>> getAllManualBestSells() {
        return ResponseEntity.ok(bestSellService.getAllManualBestSells());
    }
}


