package com.store.store.service;

import com.store.store.model.Product;
import com.store.store.model.ProductProperty;
import com.store.store.repository.CategoryRepository;
import com.store.store.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    private final Path fileStorageLocation;

    public ProductService() {
        this.fileStorageLocation = Paths.get("uploads/products").toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception ex) {
            throw new RuntimeException("Could not create the directory where the uploaded files will be stored.", ex);
        }
    }

    @Transactional
    public Product createProduct(String name, String description, BigDecimal price, Integer stockQuantity,
                                 String code, Long categoryId, MultipartFile image, Map<String, String> properties,
                                 BigDecimal discountPercentage) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setStockQuantity(stockQuantity);
        product.setCode(code);
        product.setDiscountPercentage(discountPercentage);
        product.setCategory(categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found")));

        if (image != null && !image.isEmpty()) {
            String imageUrl = storeFile(image);
            product.setImageUrl(imageUrl);
        }

        product = productRepository.save(product);

        // Add properties
        if (properties != null) {
            for (Map.Entry<String, String> entry : properties.entrySet()) {
                ProductProperty prop = new ProductProperty();
                prop.setName(entry.getKey());
                prop.setValue(entry.getValue());
                prop.setProduct(product);
                product.getProperties().add(prop);
            }
        }

        return productRepository.save(product);
    }

    public Page<Product> getAllProducts(Pageable pageable) {
        return productRepository.findAll(pageable);
    }

    public Page<Product> getActiveProducts(Pageable pageable) {
        return productRepository.findByActiveTrue(pageable);
    }

    public Page<Product> getProductsByCategory(Long categoryId, Pageable pageable) {
        return productRepository.findByCategoryId(categoryId, pageable);
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }

    @Transactional
    public Product updateProduct(Long id, String name, String description, BigDecimal price, Integer stockQuantity,
                                 String code, Long categoryId, MultipartFile image, Map<String, String> properties,
                                 BigDecimal discountPercentage) {
        Product product = getProductById(id);
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setStockQuantity(stockQuantity);
        product.setCode(code);
        if (discountPercentage != null) {
            product.setDiscountPercentage(discountPercentage);
        }
        product.setCategory(categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found")));

        if (image != null && !image.isEmpty()) {
            String imageUrl = storeFile(image);
            product.setImageUrl(imageUrl);
        }

        // Update properties
        if (properties != null) {
            product.getProperties().clear();
            for (Map.Entry<String, String> entry : properties.entrySet()) {
                ProductProperty prop = new ProductProperty();
                prop.setName(entry.getKey());
                prop.setValue(entry.getValue());
                prop.setProduct(product);
                product.getProperties().add(prop);
            }
        }

        return productRepository.save(product);
    }

    @Transactional
    public void deleteProduct(Long id) {
        Product product = getProductById(id);
        product.setActive(false);
        productRepository.save(product);
    }

    @Transactional
    public void updateProductPropertySearchable(Long productId, String propertyName, boolean searchable) {
        Product product = getProductById(productId);
        product.getProperties().stream()
                .filter(p -> p.getName().equals(propertyName))
                .findFirst()
                .ifPresent(p -> p.setSearchable(searchable));
        productRepository.save(product);
    }

    private String storeFile(MultipartFile file) {
        try {
            String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
            Path targetLocation = this.fileStorageLocation.resolve(fileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/products/" + fileName;
        } catch (IOException ex) {
            throw new RuntimeException("Could not store file", ex);
        }
    }
}



