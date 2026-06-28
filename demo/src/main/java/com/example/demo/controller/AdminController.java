package com.example.demo.controller;
import java.util.Arrays; 
import com.example.demo.dto.ProductCreateRequest;
import com.example.demo.dto.ProductResponse;
import com.example.demo.dto.SiteSettingResponse;
import com.example.demo.dto.UserResponse;
import com.example.demo.service.AdminService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    private Long getUserIdFromRequest(HttpServletRequest request) {
        Object userId = request.getAttribute("userId");
        if (userId == null) {
            throw new RuntimeException("User not authenticated");
        }
        return (Long) userId;
    }

    // GET: /api/admin/users - EXACT match with Node.js getAllUsers
    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers(HttpServletRequest req) {
        try {
            Long userId = getUserIdFromRequest(req);
            List<UserResponse> users = adminService.getAllUsers();            
            return ResponseEntity.ok(users);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Error fetching users from database");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
    @PutMapping("/users/{id}")
    public ResponseEntity<?> updateUserRole(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        try {
            String role = request.get("role");
            UserResponse updatedUser = adminService.updateUserRole(id, role);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "User role updated");
            response.put("user", updatedUser);
            
            return ResponseEntity.ok(response);
            
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Failed to update role");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        try {
            adminService.deleteUser(id);
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "User deleted successfully");
            
            return ResponseEntity.ok(response);
            
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Failed to delete user");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
    @PostMapping("/products")
    public ResponseEntity<?> createProduct(@RequestBody ProductCreateRequest request) {
        try {
            ProductResponse createdProduct = adminService.createProduct(request);            
            return ResponseEntity.status(HttpStatus.CREATED).body(createdProduct);
            
        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("message", "Database insertion failed");
            error.put("details", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Internal Server Error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
    @PutMapping("/products/{id}")
    public ResponseEntity<?> updateProduct(
            @PathVariable Long id,
            @RequestBody Map<String, Object> updates) {
        try {
            if (updates.containsKey("image_url")) {
                updates.put("url", updates.remove("image_url"));
            }
            
            ProductResponse updatedProduct = adminService.updateProduct(id, updates);
            
            return ResponseEntity.ok(updatedProduct);
            
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
     @GetMapping("/products")
    public ResponseEntity<?> getProducts(
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "10") int limit,
        @RequestParam(defaultValue = "") String search) {
    try {
        System.out.println("=== GET /api/admin/products ===");
        System.out.println("Page: " + page);
        System.out.println("Limit: " + limit);
        System.out.println("Search: " + search);
        
        Page<ProductResponse> productPage = adminService.getProducts(page, limit, search);
        
        Map<String, Object> response = new HashMap<>();
        response.put("products", productPage.getContent());
        response.put("totalCount", productPage.getTotalElements());
        response.put("totalPages", productPage.getTotalPages());
        response.put("currentPage", page);
        
        return ResponseEntity.ok(response);
        
    } catch (Exception e) {
        e.printStackTrace();
        System.err.println("ERROR: " + e.getMessage());
        System.err.println("ERROR TYPE: " + e.getClass().getName());        
        Map<String, String> error = new HashMap<>();
        error.put("message", e.getMessage());
        error.put("type", e.getClass().getSimpleName());
        error.put("stacktrace", Arrays.toString(e.getStackTrace()));
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
    @DeleteMapping("/products/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id) {
        try {
            adminService.deleteProduct(id);
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "Product deleted successfully");
            
            return ResponseEntity.ok(response);
            
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Failed to delete product");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
    @PostMapping("/upload-image")
    public ResponseEntity<?> uploadImage(
            @RequestParam("productId") Long productId,
            @RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "No file uploaded");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }
            
            String imageUrl = adminService.uploadImage(productId, file);
            
            Map<String, String> response = new HashMap<>();
            response.put("url", imageUrl);
            
            return ResponseEntity.ok(response);
            
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Upload failed");
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
    @PostMapping("/update-feature")
    public ResponseEntity<?> updateFeatureSection(
            @RequestParam("slotKey") String slotKey,
            @RequestParam(value = "link", required = false) String link,
            @RequestParam(value = "existingImage", required = false) String existingImage,
            @RequestParam(value = "file", required = false) MultipartFile file) {
        try {
            String imageUrl = adminService.updateFeatureSection(slotKey, link, existingImage, file);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Feature updated");
            response.put("url", imageUrl);
            
            return ResponseEntity.ok(response);
            
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("message", "Update failed");
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
    @GetMapping("/settings")
    public ResponseEntity<?> getSiteSettings() {
        try {
            List<SiteSettingResponse> settings = adminService.getSiteSettings();            
            return ResponseEntity.ok(settings);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}