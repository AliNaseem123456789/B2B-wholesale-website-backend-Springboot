package com.example.demo.service;

import com.example.demo.dto.*;
import com.example.demo.entity.Product;
import com.example.demo.entity.User;
import com.example.demo.entity.Role;
import com.example.demo.repository.ProductRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class AdminServiceImpl implements AdminService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Value("${supabase.storage.url:https://your-project.supabase.co/storage/v1/object/public}")
    private String storageUrl;

    @Value("${supabase.storage.bucket:product-images}")
    private String storageBucket;

    // ============ USER MANAGEMENT ============

    @Override
    public List<UserResponse> getAllUsers() {
        List<User> users = userRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
        
        return users.stream()
            .map(user -> new UserResponse(user))
            .toList();
    }

    @Override
    @Transactional
    public UserResponse updateUserRole(Long userId, String role) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        try {
            user.setRole(Role.valueOf(role.toUpperCase()));
            User updated = userRepository.save(user);
            return new UserResponse(updated);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid role: " + role);
        }
    }

    @Override
    @Transactional
    public void deleteUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("User not found");
        }
        userRepository.deleteById(userId);
    }

    // ============ PRODUCT MANAGEMENT ============

    @Override
    @Transactional
    public ProductResponse createProduct(ProductCreateRequest request) {
        Product product = new Product();
        product.setTitle(request.getTitle());
        product.setBrand(request.getBrand());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setSku(request.getSku());
        
        if (request.getCategories() != null && !request.getCategories().isEmpty()) {
            product.setCategories(request.getCategories().toArray(new String[0]));
        }
        
        if (request.getFlavors() != null && !request.getFlavors().isEmpty()) {
            product.setFlavors(request.getFlavors().toArray(new String[0]));
        }
        
        product.setUrl(request.getUrl());
        product.setCreatedAt(LocalDateTime.now());
        
        Product saved = productRepository.save(product);
        return new ProductResponse(saved);
    }

    @Override
    @Transactional
    public ProductResponse updateProduct(Long productId, Map<String, Object> updates) {
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new RuntimeException("Product not found"));
        
        updates.forEach((key, value) -> {
            switch (key) {
                case "title" -> product.setTitle((String) value);
                case "brand" -> product.setBrand((String) value);
                case "description" -> product.setDescription((String) value);
                case "price" -> {
                    if (value instanceof Number) {
                        product.setPrice(BigDecimal.valueOf(((Number) value).doubleValue()));
                    } else if (value instanceof String) {
                        product.setPrice(new BigDecimal((String) value));
                    }
                }
                case "sku" -> product.setSku((String) value);
                case "url", "image_url" -> product.setUrl((String) value);
                case "categories" -> {
                    if (value instanceof List) {
                        @SuppressWarnings("unchecked")
                        List<String> categoryList = (List<String>) value;
                        product.setCategories(categoryList.toArray(new String[0]));
                    } else if (value instanceof String[]) {
                        product.setCategories((String[]) value);
                    } else if (value instanceof String) {
                        product.setCategories(new String[]{(String) value});
                    }
                }
                case "flavors" -> {
                    if (value instanceof List) {
                        @SuppressWarnings("unchecked")
                        List<String> flavorList = (List<String>) value;
                        product.setFlavors(flavorList.toArray(new String[0]));
                    } else if (value instanceof String[]) {
                        product.setFlavors((String[]) value);
                    } else if (value instanceof String) {
                        product.setFlavors(new String[]{(String) value});
                    }
                }
            }
        });
        
        Product updated = productRepository.save(product);
        return new ProductResponse(updated);
    }

    @Override
    public Page<ProductResponse> getProducts(int page, int limit, String search) {
        try {
            System.out.println("=== AdminServiceImpl.getProducts ===");
            System.out.println("Page: " + page);
            System.out.println("Limit: " + limit);
            System.out.println("Search: " + search);
            
            Pageable pageable = PageRequest.of(page - 1, limit, Sort.by(Sort.Direction.DESC, "createdAt"));
            
            Page<Product> productPage;
            if (search != null && !search.isEmpty()) {
                // Search by title containing the search term (case insensitive)
                productPage = productRepository.findByTitleContainingIgnoreCase(search, pageable);
                System.out.println("Searching for: " + search);
            } else {
                productPage = productRepository.findAll(pageable);
                System.out.println("Fetching all products");
            }
            
            System.out.println("Found: " + productPage.getTotalElements() + " products");
            return productPage.map(ProductResponse::new);
            
        } catch (Exception e) {
            System.err.println("Error in getProducts: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to fetch products: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public void deleteProduct(Long productId) {
        if (!productRepository.existsById(productId)) {
            throw new RuntimeException("Product not found");
        }
        productRepository.deleteById(productId);
    }

    // ============ IMAGE UPLOAD ============

    @Override
    public String uploadImage(Long productId, MultipartFile file) {
        try {
            String filePath = productId + "/1.webp";
            // TODO: Implement Supabase storage upload
            return storageUrl + "/" + storageBucket + "/" + filePath;
        } catch (Exception e) {
            throw new RuntimeException("Failed to upload image: " + e.getMessage());
        }
    }

    // ============ SITE SETTINGS ============

    @Override
    public String updateFeatureSection(String slotKey, String link, String existingImage, MultipartFile file) {
        try {
            String imageUrl = existingImage;
            
            if (file != null && !file.isEmpty()) {
                String filePath = "features/" + slotKey + ".webp";
                imageUrl = storageUrl + "/" + storageBucket + "/" + filePath + "?t=" + System.currentTimeMillis();
            }
            
            return imageUrl;
        } catch (Exception e) {
            throw new RuntimeException("Failed to update feature: " + e.getMessage());
        }
    }

    @Override
    public List<SiteSettingResponse> getSiteSettings() {
        // Return empty list for now
        return new ArrayList<>();
    }
}