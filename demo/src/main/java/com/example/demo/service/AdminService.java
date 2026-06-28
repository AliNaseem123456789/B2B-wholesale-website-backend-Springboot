package com.example.demo.service;

import com.example.demo.dto.ProductCreateRequest;
import com.example.demo.dto.ProductResponse;
import com.example.demo.dto.SiteSettingResponse;
import com.example.demo.dto.UserResponse;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface AdminService {
    // User management
    List<UserResponse> getAllUsers();
    UserResponse updateUserRole(Long userId, String role);
    void deleteUser(Long userId);
    
    // Product management
    ProductResponse createProduct(ProductCreateRequest request);
    ProductResponse updateProduct(Long productId, Map<String, Object> updates);
    Page<ProductResponse> getProducts(int page, int limit, String search);
    void deleteProduct(Long productId);
    
    // Image upload
    String uploadImage(Long productId, MultipartFile file);
    
    // Site settings
    String updateFeatureSection(String slotKey, String link, String existingImage, MultipartFile file);
    List<SiteSettingResponse> getSiteSettings();
}