package com.store.store.config;

import com.store.store.model.*;
import com.store.store.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Only initialize if database is empty
        if (adminRepository.count() > 0) {
            return;
        }

        // Create Admin
        Admin admin = new Admin();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setEnabled(true);
        adminRepository.save(admin);
        System.out.println("✓ Admin created - Username: admin, Password: admin123");

        // Create Users
        createUser("user1", "user123", "09123456789", "user1@example.com", "علی", "احمدی");
        createUser("user2", "user123", "09123456790", "user2@example.com", "مریم", "رضایی");
        createUser("user3", "user123", "09123456791", "user3@example.com", "حسین", "کریمی");
        System.out.println("✓ Users created:");
        System.out.println("  - Username: user1, Password: user123");
        System.out.println("  - Username: user2, Password: user123");
        System.out.println("  - Username: user3, Password: user123");

        // Create Categories
        Category electronics = createCategory("الکترونیک", "دسته‌بندی محصولات الکترونیکی", null);
        Category clothing = createCategory("پوشاک", "دسته‌بندی پوشاک و لباس", null);
        Category books = createCategory("کتاب", "دسته‌بندی کتاب‌ها", null);
        Category food = createCategory("غذا", "دسته‌بندی مواد غذایی", null);

        // Subcategories
        Category laptop = createCategory("لپ‌تاپ", "لپ‌تاپ و نوت‌بوک", electronics);
        Category phone = createCategory("موبایل", "گوشی موبایل", electronics);
        Category tablet = createCategory("تبلت", "تبلت و آی‌پد", electronics);

        Category menClothing = createCategory("مردانه", "پوشاک مردانه", clothing);
        Category womenClothing = createCategory("زنانه", "پوشاک زنانه", clothing);
        createCategory("بچه‌گانه", "پوشاک بچه‌گانه", clothing);

        Category fiction = createCategory("داستانی", "کتاب‌های داستانی", books);
        Category technical = createCategory("فنی", "کتاب‌های فنی و مهندسی", books);

        // Create Products - Electronics
        createProduct("لپ‌تاپ لنوو ThinkPad", 
            "لپ‌تاپ حرفه‌ای با پردازنده Intel Core i7، 16GB RAM، 512GB SSD", 
            new BigDecimal("25000000"), 15, "LAP001", laptop,
            Arrays.asList(
                new ProductPropertyData("پردازنده", "Intel Core i7", true),
                new ProductPropertyData("RAM", "16GB", true),
                new ProductPropertyData("حافظه", "512GB SSD", true),
                new ProductPropertyData("صفحه نمایش", "15.6 اینچ", true),
                new ProductPropertyData("سیستم عامل", "Windows 11", false)
            ));

        createProduct("لپ‌تاپ اپل MacBook Pro", 
            "لپ‌تاپ اپل با پردازنده M2، 16GB RAM، 512GB SSD", 
            new BigDecimal("45000000"), 8, "LAP002", laptop,
            Arrays.asList(
                new ProductPropertyData("پردازنده", "Apple M2", true),
                new ProductPropertyData("RAM", "16GB", true),
                new ProductPropertyData("حافظه", "512GB SSD", true),
                new ProductPropertyData("صفحه نمایش", "14.2 اینچ", true)
            ));

        createProduct("گوشی سامسونگ Galaxy S24", 
            "گوشی هوشمند سامسونگ با دوربین 108 مگاپیکسل", 
            new BigDecimal("35000000"), 25, "PHN001", phone,
            Arrays.asList(
                new ProductPropertyData("حافظه داخلی", "256GB", true),
                new ProductPropertyData("RAM", "8GB", true),
                new ProductPropertyData("دوربین", "108MP", true),
                new ProductPropertyData("باتری", "4000mAh", true),
                new ProductPropertyData("صفحه نمایش", "6.7 اینچ", true)
            ));

        createProduct("گوشی آیفون 15 Pro", 
            "گوشی هوشمند اپل با دوربین 48 مگاپیکسل", 
            new BigDecimal("55000000"), 12, "PHN002", phone,
            Arrays.asList(
                new ProductPropertyData("حافظه داخلی", "256GB", true),
                new ProductPropertyData("RAM", "8GB", true),
                new ProductPropertyData("دوربین", "48MP", true),
                new ProductPropertyData("باتری", "3274mAh", true)
            ));

        createProduct("تبلت سامسونگ Galaxy Tab S9", 
            "تبلت سامسونگ با صفحه نمایش 11 اینچ", 
            new BigDecimal("28000000"), 18, "TAB001", tablet,
            Arrays.asList(
                new ProductPropertyData("صفحه نمایش", "11 اینچ", true),
                new ProductPropertyData("حافظه", "128GB", true),
                new ProductPropertyData("RAM", "8GB", true)
            ));

        // Create Products - Clothing
        createProduct("تی‌شرت مردانه پنبه‌ای", 
            "تی‌شرت راحت و با کیفیت از جنس پنبه خالص", 
            new BigDecimal("150000"), 50, "CLT001", menClothing,
            Arrays.asList(
                new ProductPropertyData("جنس", "پنبه", true),
                new ProductPropertyData("سایز", "L", true),
                new ProductPropertyData("رنگ", "آبی", true)
            ));

        createProduct("شلوار جین مردانه", 
            "شلوار جین کلاسیک و راحت", 
            new BigDecimal("450000"), 30, "CLT002", menClothing,
            Arrays.asList(
                new ProductPropertyData("جنس", "جین", true),
                new ProductPropertyData("سایز", "32", true),
                new ProductPropertyData("رنگ", "آبی", true)
            ));

        createProduct("لباس زنانه تابستانی", 
            "لباس زیبا و راحت برای فصل تابستان", 
            new BigDecimal("320000"), 40, "CLT003", womenClothing,
            Arrays.asList(
                new ProductPropertyData("جنس", "پنبه", true),
                new ProductPropertyData("سایز", "M", true),
                new ProductPropertyData("رنگ", "صورتی", true)
            ));

        createProduct("کفش ورزشی نایک", 
            "کفش ورزشی با کیفیت برای دویدن و ورزش", 
            new BigDecimal("1200000"), 20, "CLT004", menClothing,
            Arrays.asList(
                new ProductPropertyData("سایز", "42", true),
                new ProductPropertyData("رنگ", "سفید", true),
                new ProductPropertyData("نوع", "ورزشی", true)
            ));

        // Create Products - Books
        createProduct("کتاب جنگ و صلح", 
            "رمان کلاسیک نوشته لئو تولستوی", 
            new BigDecimal("250000"), 100, "BOK001", fiction,
            Arrays.asList(
                new ProductPropertyData("نویسنده", "لئو تولستوی", true),
                new ProductPropertyData("زبان", "فارسی", true),
                new ProductPropertyData("تعداد صفحات", "1200", false)
            ));

        createProduct("کتاب برنامه‌نویسی Java", 
            "کتاب جامع آموزش برنامه‌نویسی جاوا", 
            new BigDecimal("450000"), 60, "BOK002", technical,
            Arrays.asList(
                new ProductPropertyData("نویسنده", "احمد محمدی", true),
                new ProductPropertyData("زبان", "فارسی", true),
                new ProductPropertyData("تعداد صفحات", "800", false),
                new ProductPropertyData("سطح", "مقدماتی تا پیشرفته", true)
            ));

        createProduct("کتاب طراحی وب", 
            "آموزش کامل HTML, CSS و JavaScript", 
            new BigDecimal("380000"), 45, "BOK003", technical,
            Arrays.asList(
                new ProductPropertyData("نویسنده", "مریم احمدی", true),
                new ProductPropertyData("زبان", "فارسی", true),
                new ProductPropertyData("تعداد صفحات", "600", false)
            ));

        // Create Products - Food
        createProduct("برنج طارم", 
            "برنج با کیفیت طارم درجه یک", 
            new BigDecimal("85000"), 200, "FOD001", food,
            Arrays.asList(
                new ProductPropertyData("وزن", "5 کیلوگرم", true),
                new ProductPropertyData("نوع", "طارم", true)
            ));

        createProduct("روغن آفتابگردان", 
            "روغن آفتابگردان خالص", 
            new BigDecimal("45000"), 150, "FOD002", food,
            Arrays.asList(
                new ProductPropertyData("حجم", "900 میلی‌لیتر", true),
                new ProductPropertyData("نوع", "آفتابگردان", true)
            ));

        createProduct("شکر سفید", 
            "شکر سفید کله قندی", 
            new BigDecimal("35000"), 300, "FOD003", food,
            Arrays.asList(
                new ProductPropertyData("وزن", "1 کیلوگرم", true),
                new ProductPropertyData("نوع", "کله قندی", true)
            ));

        System.out.println("✓ Sample data created successfully!");
        System.out.println("\n=== CREDENTIALS ===");
        System.out.println("ADMIN:");
        System.out.println("  Username: admin");
        System.out.println("  Password: admin123");
        System.out.println("\nUSERS:");
        System.out.println("  Username: user1, Password: user123");
        System.out.println("  Username: user2, Password: user123");
        System.out.println("  Username: user3, Password: user123");
    }

    private User createUser(String username, String password, String phone, String email, String firstName, String lastName) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setPhoneNumber(phone);
        user.setEmail(email);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEnabled(true);
        user = userRepository.save(user);

        // Create cart for user
        Cart cart = new Cart();
        cart.setUser(user);
        cartRepository.save(cart);

        return user;
    }

    private Category createCategory(String name, String description, Category parent) {
        Category category = new Category();
        category.setName(name);
        category.setDescription(description);
        if (parent != null) {
            category.setParentCategory(parent);
        }
        return categoryRepository.save(category);
    }

    private void createProduct(String name, String description, BigDecimal price, Integer stock, 
                              String code, Category category, java.util.List<ProductPropertyData> properties) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setStockQuantity(stock);
        product.setCode(code);
        product.setCategory(category);
        product.setActive(true);
        product = productRepository.save(product);

        // Add properties
        for (ProductPropertyData propData : properties) {
            ProductProperty prop = new ProductProperty();
            prop.setName(propData.name);
            prop.setValue(propData.value);
            prop.setSearchable(propData.searchable);
            prop.setProduct(product);
            product.getProperties().add(prop);
        }
        productRepository.save(product);
    }

    // Helper class for product properties
    private static class ProductPropertyData {
        String name;
        String value;
        boolean searchable;

        ProductPropertyData(String name, String value, boolean searchable) {
            this.name = name;
            this.value = value;
            this.searchable = searchable;
        }
    }
}

