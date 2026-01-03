package com.store.store.controller;

import com.store.store.dto.AddressResponse;
import com.store.store.dto.BannerResponse;
import com.store.store.dto.CartResponse;
import com.store.store.dto.CategoryFiltersResponse;
import com.store.store.dto.CategoryResponse;
import com.store.store.dto.OrderResponse;
import com.store.store.dto.ProductResponse;
import com.store.store.dto.UserResponse;
import com.store.store.mapper.BannerMapper;
import com.store.store.mapper.CartMapper;
import com.store.store.mapper.CategoryMapper;
import com.store.store.mapper.OrderMapper;
import com.store.store.mapper.ProductMapper;
import com.store.store.model.Cart;
import com.store.store.model.Order;
import com.store.store.model.Product;
import com.store.store.model.User;
import com.store.store.repository.OrderRepository;
import com.store.store.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private ProductSearchService productSearchService;

    @Autowired
    private CartService cartService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private com.store.store.util.UserUtil userUtil;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private CartMapper cartMapper;

    @Autowired
    private com.store.store.service.ProductDiscountService productDiscountService;

    @Autowired
    private com.store.store.service.BestSellService bestSellService;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private com.store.store.service.BannerService bannerService;

    @Autowired
    private BannerMapper bannerMapper;

    @Autowired
    private com.store.store.service.ProductService productService;

    @Autowired
    private com.store.store.mapper.UserMapper userMapper;

    @Autowired
    private com.store.store.service.AddressService addressService;

    @Autowired
    private com.store.store.service.ProductFilterService productFilterService;

    // Banner API (Public)
    @GetMapping("/banners")
    public ResponseEntity<Page<BannerResponse>> getActiveBanners(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<com.store.store.model.Banner> banners = bannerService.getActiveBanners(pageable);
        return ResponseEntity.ok(banners.map(bannerMapper::toResponse));
    }

    // Product Browsing
    @GetMapping("/products")
    public ResponseEntity<Page<ProductResponse>> getProducts(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Product> products;
        if (categoryId != null) {
            products = productSearchService.searchProductsByCategory(categoryId, query, pageable);
        } else {
            products = productSearchService.searchProducts(query, pageable);
        }
        return ResponseEntity.ok(products.map(p -> {
            ProductResponse response = productMapper.toResponse(p);
            response.setDiscountPercentage(productDiscountService.getEffectiveDiscountPercentage(p));
            response.setDiscountPrice(productDiscountService.calculateDiscountPrice(p));
            return response;
        }));
    }

    @GetMapping("/products/search")
    public ResponseEntity<Page<ProductResponse>> searchAndFilterProducts(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Map<String, String> propertyFilters,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Product> products = productSearchService.searchAndFilterProducts(query, categoryId, propertyFilters, pageable);
        return ResponseEntity.ok(products.map(p -> {
            ProductResponse response = productMapper.toResponse(p);
            response.setDiscountPercentage(productDiscountService.getEffectiveDiscountPercentage(p));
            response.setDiscountPrice(productDiscountService.calculateDiscountPrice(p));
            return response;
        }));
    }

    // Product Filters
    @GetMapping("/products/filters")
    public ResponseEntity<CategoryFiltersResponse> getAvailableFilters(
            @RequestParam Long categoryId) {
        return ResponseEntity.ok(productFilterService.getAvailableFiltersForCategory(categoryId));
    }

    @GetMapping("/products/filters/all")
    public ResponseEntity<List<CategoryFiltersResponse>> getAllAvailableFilters() {
        return ResponseEntity.ok(productFilterService.getAvailableFiltersForAllCategories());
    }

    @GetMapping("/products/{id}")
    public ResponseEntity<ProductResponse> getProduct(@PathVariable Long id) {
        Product product = productService.getProductById(id);
        ProductResponse response = productMapper.toResponse(product);
        response.setDiscountPercentage(productDiscountService.getEffectiveDiscountPercentage(product));
        response.setDiscountPrice(productDiscountService.calculateDiscountPrice(product));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/categories")
    public ResponseEntity<Page<CategoryResponse>> getMainCategories(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<com.store.store.model.Category> categories = categoryService.getMainCategories(pageable);
        return ResponseEntity.ok(categories.map(categoryMapper::toResponse));
    }

    @GetMapping("/categories/{id}/subcategories")
    public ResponseEntity<Page<CategoryResponse>> getSubCategories(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<com.store.store.model.Category> categories = categoryService.getSubCategories(id, pageable);
        return ResponseEntity.ok(categories.map(categoryMapper::toResponse));
    }

    // Cart Management
    @GetMapping("/cart")
    public ResponseEntity<CartResponse> getCart(Authentication authentication) {
        Long userId = getUserIdFromAuth(authentication);
        Cart cart = cartService.getCartByUserId(userId);
        return ResponseEntity.ok(cartMapper.toResponse(cart));
    }

    @PostMapping("/cart/items")
    public ResponseEntity<CartResponse> addToCart(
            @RequestParam Long productId,
            @RequestParam Integer quantity,
            Authentication authentication) {
        Long userId = getUserIdFromAuth(authentication);
        Cart cart = cartService.addItemToCart(userId, productId, quantity);
        return ResponseEntity.ok(cartMapper.toResponse(cart));
    }

    @PutMapping("/cart/items/{itemId}")
    public ResponseEntity<CartResponse> updateCartItem(
            @PathVariable Long itemId,
            @RequestParam Integer quantity,
            Authentication authentication) {
        Long userId = getUserIdFromAuth(authentication);
        Cart cart = cartService.updateCartItem(userId, itemId, quantity);
        return ResponseEntity.ok(cartMapper.toResponse(cart));
    }

    @DeleteMapping("/cart/items/{itemId}")
    public ResponseEntity<CartResponse> removeFromCart(
            @PathVariable Long itemId,
            Authentication authentication) {
        Long userId = getUserIdFromAuth(authentication);
        Cart cart = cartService.removeItemFromCart(userId, itemId);
        return ResponseEntity.ok(cartMapper.toResponse(cart));
    }

    @DeleteMapping("/cart")
    public ResponseEntity<Void> clearCart(Authentication authentication) {
        Long userId = getUserIdFromAuth(authentication);
        cartService.clearCart(userId);
        return ResponseEntity.ok().build();
    }

    // Checkout
    @PostMapping("/checkout")
    public ResponseEntity<OrderResponse> checkout(
            @RequestParam(required = false) String discountCode,
            @RequestParam(required = false) BigDecimal taxRate,
            Authentication authentication) {
        Long userId = getUserIdFromAuth(authentication);
        Order order = orderService.checkout(userId, discountCode, taxRate);
        return ResponseEntity.ok(orderMapper.toResponse(order));
    }

    @GetMapping("/orders")
    public ResponseEntity<Page<OrderResponse>> getUserOrders(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        User user = userUtil.getCurrentUser(authentication);
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Order> orders = orderRepository.findByUserId(user.getId(), pageable);
        return ResponseEntity.ok(orders.map(orderMapper::toResponse));
    }

    @GetMapping("/orders/{id}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable Long id, Authentication authentication) {
        Order order = orderService.getOrderById(id);
        return ResponseEntity.ok(orderMapper.toResponse(order));
    }

    private Long getUserIdFromAuth(Authentication authentication) {
        com.store.store.model.User user = userUtil.getCurrentUser(authentication);
        return user.getId();
    }

    // Best Sells for Users
    @GetMapping("/best-sells")
    public ResponseEntity<Page<ProductResponse>> getBestSellingProducts(
            @RequestParam String interval, // WEEK, MONTH, YEAR
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(bestSellService.getBestSellingProducts(interval, limit, pageable));
    }

    // User Profile
    @GetMapping("/profile")
    public ResponseEntity<UserResponse> getUserProfile(Authentication authentication) {
        User user = userUtil.getCurrentUser(authentication);
        return ResponseEntity.ok(userMapper.toResponse(user));
    }

    // Address Management
    @GetMapping("/addresses")
    public ResponseEntity<List<AddressResponse>> getUserAddresses(Authentication authentication) {
        User user = userUtil.getCurrentUser(authentication);
        return ResponseEntity.ok(addressService.getUserAddresses(user.getId()));
    }

    @GetMapping("/addresses/{addressId}")
    public ResponseEntity<AddressResponse> getAddressById(
            @PathVariable Long addressId,
            Authentication authentication) {
        User user = userUtil.getCurrentUser(authentication);
        return ResponseEntity.ok(addressService.getAddressById(user.getId(), addressId));
    }

    @GetMapping("/addresses/default")
    public ResponseEntity<AddressResponse> getDefaultAddress(Authentication authentication) {
        User user = userUtil.getCurrentUser(authentication);
        return ResponseEntity.ok(addressService.getDefaultAddress(user.getId()));
    }

    @PostMapping("/addresses")
    public ResponseEntity<AddressResponse> createAddress(
            @RequestParam String state,
            @RequestParam String city,
            @RequestParam String street,
            @RequestParam String homeNumber,
            @RequestParam String postalCode,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) Boolean isDefault,
            Authentication authentication) {
        User user = userUtil.getCurrentUser(authentication);
        return ResponseEntity.ok(addressService.createAddress(
                user.getId(), state, city, street, homeNumber, postalCode, description, isDefault));
    }

    @PutMapping("/addresses/{addressId}")
    public ResponseEntity<AddressResponse> updateAddress(
            @PathVariable Long addressId,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String street,
            @RequestParam(required = false) String homeNumber,
            @RequestParam(required = false) String postalCode,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) Boolean isDefault,
            Authentication authentication) {
        User user = userUtil.getCurrentUser(authentication);
        return ResponseEntity.ok(addressService.updateAddress(
                user.getId(), addressId, state, city, street, homeNumber, postalCode, description, isDefault));
    }

    @DeleteMapping("/addresses/{addressId}")
    public ResponseEntity<Map<String, String>> deleteAddress(
            @PathVariable Long addressId,
            Authentication authentication) {
        User user = userUtil.getCurrentUser(authentication);
        addressService.deleteAddress(user.getId(), addressId);
        Map<String, String> response = new java.util.HashMap<>();
        response.put("message", "Address deleted successfully");
        return ResponseEntity.ok(response);
    }

    @PutMapping("/addresses/{addressId}/set-default")
    public ResponseEntity<AddressResponse> setDefaultAddress(
            @PathVariable Long addressId,
            Authentication authentication) {
        User user = userUtil.getCurrentUser(authentication);
        return ResponseEntity.ok(addressService.setDefaultAddress(user.getId(), addressId));
    }
}

