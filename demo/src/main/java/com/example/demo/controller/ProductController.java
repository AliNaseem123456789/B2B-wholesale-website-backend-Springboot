package com.example.demo.controller;

import com.example.demo.dto.ProductRequest;
import com.example.demo.dto.ProductResponse;
import com.example.demo.dto.BrandResponse;
import com.example.demo.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
@RestController
@RequestMapping("/api/products")
public class ProductController {
    
    @Autowired
    private ProductService productService;
    
   @GetMapping("/displayBrands")
    public ResponseEntity<Map<String, Object>> displayBrands() {
        // Call service method instead of directly using repository
        List<BrandResponse> brands = productService.getAllBrands();
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Supabase connected");
        response.put("data", brands);
        
        return ResponseEntity.ok(response);
    }
    @GetMapping("/display")
    public ResponseEntity<Map<String, Object>> fetchProducts() {
        List<ProductResponse> products = productService.getAllProducts();
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Supabase connected");
        response.put("data", products);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/brand/{brand}")
    public ResponseEntity<Map<String, Object>> fetchProductsByBrand(
            @PathVariable String brand) {
        
        // Decode URL encoded brand name (Node.js had decodeURIComponent)
        String decodedBrand = java.net.URLDecoder.decode(brand, java.nio.charset.StandardCharsets.UTF_8);
        
        List<ProductResponse> products = productService.getProductsByBrand(decodedBrand);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Products fetched");
        response.put("data", products);
        
        return ResponseEntity.ok(response);
    }
    
    // GET: /api/products/category/:category
    @GetMapping("/category/{category}")
    public ResponseEntity<Map<String, Object>> fetchProductsByCategory(
            @PathVariable String category) {
        
        String decodedCategory = java.net.URLDecoder.decode(category, java.nio.charset.StandardCharsets.UTF_8);
        
        List<ProductResponse> products = productService.getProductsByCategory(decodedCategory);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Products fetched by category");
        response.put("data", products);
        
        if (products.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/home")
    public ResponseEntity<Map<String, Object>> fetchHomeProducts() {
        ProductService.HomeProductsResponse homeProducts = productService.getHomeProducts();
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Home products fetched in parallel");
        response.put("data", Map.of(
            "featured", homeProducts.getFeatured(),
            "newArrivals", homeProducts.getNewArrivals(),
            "bestSellers", homeProducts.getBestSellers()
        ));
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/product/{id}")
    public ResponseEntity<Map<String, Object>> fetchProductById(@PathVariable Long id) {
        try {
            ProductResponse product = productService.getProductById(id);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Product fetched");
            response.put("data", product);
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("message", "Product not found");
            errorResponse.put("error", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }
    }
    
    @PostMapping("/addProducts")
    public ResponseEntity<Map<String, Object>> addProduct(@RequestBody ProductRequest request) {
        try {
            ProductResponse saved = productService.addProduct(request);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Product added successfully");
            response.put("product", saved);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Server error");
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}