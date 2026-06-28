package com.example.demo.service;

import com.example.demo.dto.*;
import com.example.demo.entity.*;
import com.example.demo.repository.*;
// Remove this: import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import tools.jackson.databind.json.JsonMapper;  // Jackson 3
import com.fasterxml.jackson.core.type.TypeReference;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query; 
@Service
public class CartService {
    
    @Autowired
    private CartItemRepository cartItemRepository;
    
    @Autowired
    private SavedCartRepository savedCartRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired  // ADD THIS BACK
    private JsonMapper jsonMapper;  // Use JsonMapper, not ObjectMapper
    @Autowired
    private EntityManager entityManager;
    // GET: Fetch cart products
    public List<CartResponseDTO> fetchCartProducts(Long userId) {
    List<CartItem> cartItems = cartItemRepository.findCartItemsWithProductByUserId(userId);
    
    return cartItems.stream()
        .map(item -> new CartResponseDTO(item.getProduct(), item.getQuantity()))
        .collect(Collectors.toList());
}
    
    // POST: Add to cart (UPSERT)
    @Transactional
    public CartItem addToCart(Long userId, Long productId, Integer quantity) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new RuntimeException("Product not found"));
        
        CartItem existingItem = cartItemRepository.findByUserAndProduct(user, product)
            .orElse(null);
        
        if (existingItem != null) {
            // Update existing
            existingItem.setQuantity(existingItem.getQuantity() + quantity);
            return cartItemRepository.save(existingItem);
        } else {
            // Create new
            CartItem cartItem = new CartItem(user, product, quantity);
            return cartItemRepository.save(cartItem);
        }
    }
    
    // PUT: Update quantity
    @Transactional
    public CartItem updateQuantity(Long userId, Long productId, Integer quantity) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new RuntimeException("Product not found"));
        
        CartItem cartItem = cartItemRepository.findByUserAndProduct(user, product)
            .orElseThrow(() -> new RuntimeException("Cart item not found"));
        
        cartItem.setQuantity(quantity);
        return cartItemRepository.save(cartItem);
    }
    
    // DELETE: Remove from cart
    @Transactional
    public void removeFromCart(Long userId, Long productId) {
        cartItemRepository.deleteByUserIdAndProductId(userId, productId);
    }
    
    @Transactional
    public SavedCart saveCartTemplate(Long userId, String cartName, String itemsJson, BigDecimal totalAmount) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Use native query to cast string to jsonb
        String sql = "INSERT INTO saved_carts (cart_name, created_at, items, total_amount, user_id) " +
                     "VALUES (:cartName, :createdAt, CAST(:items AS jsonb), :totalAmount, :userId)";
        
        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("cartName", cartName);
        query.setParameter("createdAt", LocalDateTime.now());
        query.setParameter("items", itemsJson);
        query.setParameter("totalAmount", totalAmount);
        query.setParameter("userId", userId);
        query.executeUpdate();
        
        // Get the saved cart (find the most recent one for this user)
        return savedCartRepository.findTopByUserIdOrderByCreatedAtDesc(userId)
            .orElseThrow(() -> new RuntimeException("Failed to retrieve saved cart"));
    }

    // GET: Fetch saved templates
    public List<SavedCart> fetchSavedTemplates(Long userId) {
        return savedCartRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
    
    // GET: Fetch saved template details
    public SavedCart fetchSavedTemplateDetails(Long templateId) {
        return savedCartRepository.findById(templateId)
            .orElseThrow(() -> new RuntimeException("Template not found"));
    }
}