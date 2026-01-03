package com.store.store.service;

import com.store.store.model.Banner;
import com.store.store.repository.BannerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
public class BannerService {

    @Autowired
    private BannerRepository bannerRepository;

    private final Path fileStorageLocation;

    public BannerService() {
        this.fileStorageLocation = Paths.get("uploads/banners").toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception ex) {
            throw new RuntimeException("Could not create the directory where the uploaded files will be stored.", ex);
        }
    }

    @Transactional
    public Banner createBanner(String action, LocalDateTime releaseTime, LocalDateTime expireTime, MultipartFile image) {
        if (image == null || image.isEmpty()) {
            throw new RuntimeException("Banner image is required");
        }

        String imageUrl = storeFile(image);

        Banner banner = new Banner();
        banner.setImageUrl(imageUrl);
        banner.setAction(action);
        banner.setReleaseTime(releaseTime);
        banner.setExpireTime(expireTime);
        banner.setActive(true);

        return bannerRepository.save(banner);
    }

    public Page<Banner> getAllBanners(Pageable pageable) {
        return bannerRepository.findAllByOrderByCreatedAtDesc(pageable);
    }

    public Page<Banner> getActiveBanners(Pageable pageable) {
        return bannerRepository.findActiveBanners(LocalDateTime.now(), pageable);
    }

    public Banner getBannerById(Long id) {
        return bannerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Banner not found"));
    }

    @Transactional
    public Banner updateBanner(Long id, String action, LocalDateTime releaseTime, 
                               LocalDateTime expireTime, MultipartFile image, Boolean active) {
        Banner banner = getBannerById(id);
        
        if (action != null) {
            banner.setAction(action);
        }
        if (releaseTime != null) {
            banner.setReleaseTime(releaseTime);
        }
        if (expireTime != null) {
            banner.setExpireTime(expireTime);
        }
        if (active != null) {
            banner.setActive(active);
        }
        if (image != null && !image.isEmpty()) {
            String imageUrl = storeFile(image);
            banner.setImageUrl(imageUrl);
        }
        
        banner.setUpdatedAt(LocalDateTime.now());
        return bannerRepository.save(banner);
    }

    @Transactional
    public void deleteBanner(Long id) {
        Banner banner = getBannerById(id);
        bannerRepository.delete(banner);
    }

    private String storeFile(MultipartFile file) {
        try {
            String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
            Path targetLocation = this.fileStorageLocation.resolve(fileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/banners/" + fileName;
        } catch (IOException ex) {
            throw new RuntimeException("Could not store file", ex);
        }
    }
}


