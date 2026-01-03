package com.store.store.service;

import com.store.store.model.Category;
import com.store.store.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    private final Path fileStorageLocation;

    public CategoryService() {
        this.fileStorageLocation = Paths.get("uploads/categories").toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception ex) {
            throw new RuntimeException("Could not create the directory where the uploaded files will be stored.", ex);
        }
    }

    @Transactional
    public Category createCategory(String name, String description, Long parentCategoryId, MultipartFile image) {
        Category category = new Category();
        category.setName(name);
        category.setDescription(description);

        if (parentCategoryId != null) {
            Category parent = categoryRepository.findById(parentCategoryId)
                    .orElseThrow(() -> new RuntimeException("Parent category not found"));
            category.setParentCategory(parent);
        }

        if (image != null && !image.isEmpty()) {
            String imageUrl = storeFile(image);
            category.setImageUrl(imageUrl);
        }

        return categoryRepository.save(category);
    }

    public Page<Category> getAllCategories(Pageable pageable) {
        return categoryRepository.findAll(pageable);
    }

    public Page<Category> getMainCategories(Pageable pageable) {
        return categoryRepository.findByParentCategoryIsNull(pageable);
    }

    public Page<Category> getSubCategories(Long parentId, Pageable pageable) {
        return categoryRepository.findByParentCategoryId(parentId, pageable);
    }

    public Category getCategoryById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found"));
    }

    @Transactional
    public Category updateCategory(Long id, String name, String description, Long parentCategoryId, MultipartFile image) {
        Category category = getCategoryById(id);
        category.setName(name);
        category.setDescription(description);

        if (parentCategoryId != null) {
            Category parent = categoryRepository.findById(parentCategoryId)
                    .orElseThrow(() -> new RuntimeException("Parent category not found"));
            category.setParentCategory(parent);
        } else {
            category.setParentCategory(null);
        }

        if (image != null && !image.isEmpty()) {
            String imageUrl = storeFile(image);
            category.setImageUrl(imageUrl);
        }

        return categoryRepository.save(category);
    }

    @Transactional
    public void deleteCategory(Long id) {
        Category category = getCategoryById(id);
        if (!category.getSubCategories().isEmpty()) {
            throw new RuntimeException("Cannot delete category with subcategories");
        }
        categoryRepository.delete(category);
    }

    private String storeFile(MultipartFile file) {
        try {
            String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
            Path targetLocation = this.fileStorageLocation.resolve(fileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/categories/" + fileName;
        } catch (IOException ex) {
            throw new RuntimeException("Could not store file", ex);
        }
    }
}


