package com.example.demo.controller;

import com.example.demo.entity.CartItem;
import com.example.demo.dto.*;
import com.example.demo.entity.SavedCart;
import com.example.demo.service.CartService;
import tools.jackson.databind.json.JsonMapper;  // ← Changed from ObjectMapper
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
@RestController
@RequestMapping("/api/cart")
public class CartController {
    
    @Autowired
    private CartService cartService;
    
    @Autowired
    private JsonMapper jsonMapper; 
    private Long getUserIdFromRequest(HttpServletRequest request) {
        Object userId = request.getAttribute("userId");
        if (userId == null) {
            throw new RuntimeException("User not authenticated");
        }
        return Long.parseLong(userId.toString());
    }    
    @GetMapping("/")    
    public ResponseEntity<?> fetchCartProducts(HttpServletRequest request) {
        try {
            Long userId = getUserIdFromRequest(request);
            List<CartResponseDTO> cartItems = cartService.fetchCartProducts(userId);
            return ResponseEntity.ok(cartItems);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }    
    @PostMapping("/add")
    public ResponseEntity<?> addToCart(@RequestBody AddToCartRequest request, HttpServletRequest req) {
        try {
            Long userId = getUserIdFromRequest(req);
            CartItem cartItem = cartService.addToCart(userId, request.getProductId(), request.getQuantity());
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Item added to cart");
            response.put("data", cartItem);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }    
    @PutMapping("/{productId}")
    public ResponseEntity<?> updateQuantity(@PathVariable Long productId, 
                                            @RequestBody UpdateQuantityRequest request,
                                            HttpServletRequest req) {
        try {
            Long userId = getUserIdFromRequest(req);
            CartItem updated = cartService.updateQuantity(userId, productId, request.getQuantity());
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }    
    @DeleteMapping("/{productId}")
    public ResponseEntity<?> removeFromCart(@PathVariable Long productId, HttpServletRequest req) {
        try {
            Long userId = getUserIdFromRequest(req);
            cartService.removeFromCart(userId, productId);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }    
   @PostMapping("/save-cart-template")
public ResponseEntity<?> saveCartTemplate(@RequestBody Map<String, Object> request, HttpServletRequest req) {
    try {
        Long userId = getUserIdFromRequest(req);
        
        String cartName = (String) request.get("cartName");
        if (cartName == null || cartName.trim().isEmpty()) {
            throw new RuntimeException("Cart name is required");
        }        
        Object itemsObj = request.get("items");
        if (itemsObj == null) {
            throw new RuntimeException("Items are required");
        }        
        String itemsJson;
        try {
            itemsJson = jsonMapper.writeValueAsString(itemsObj);
        } catch (Exception e) {
            itemsJson = itemsObj.toString();
        }        
        Object totalObj = request.get("totalAmount");
        if (totalObj == null) {
            throw new RuntimeException("Total amount is required");
        }
        
        BigDecimal totalAmount;
        try {
            totalAmount = new BigDecimal(totalObj.toString());
        } catch (NumberFormatException e) {
            totalAmount = BigDecimal.ZERO;
        }
        
        SavedCart savedCart = cartService.saveCartTemplate(userId, cartName, itemsJson, totalAmount);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Saved!");
        response.put("savedCart", savedCart);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
        
    } catch (Exception e) {
        e.printStackTrace();
        Map<String, String> error = new HashMap<>();
        error.put("message", e.getMessage());
        error.put("error", "Failed to save cart template");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
}
    
    @GetMapping("/saved-cart-templates")
    public ResponseEntity<?> fetchSavedTemplates(HttpServletRequest req) {
        try {
            Long userId = getUserIdFromRequest(req);
            List<SavedCart> templates = cartService.fetchSavedTemplates(userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("data", templates);
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }
    
    @GetMapping("/saved-cart-templates-details/{id}")
    public ResponseEntity<?> fetchSavedTemplateDetails(@PathVariable Long id) {
        try {
            SavedCart template = cartService.fetchSavedTemplateDetails(id);
            
            Map<String, Object> response = new HashMap<>();
            response.put("data", template);
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }
}