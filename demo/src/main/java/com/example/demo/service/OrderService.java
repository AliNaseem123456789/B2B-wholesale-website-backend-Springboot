package com.example.demo.service;

import com.example.demo.dto.CheckoutRequest;
import com.example.demo.dto.OrderResponseDTO;
import com.example.demo.entity.*;
import com.example.demo.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OrderService {
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private OrderItemRepository orderItemRepository;
    
    @Autowired
    private CartItemRepository cartItemRepository;  
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PaymentHistoryRepository paymentHistoryRepository;
    
    @Transactional
    public Map<String, Object> checkout(Long userId, CheckoutRequest request) {
        System.out.println("=== Starting Checkout ===");
        System.out.println("User ID: " + userId);
        
        // 1. Get cart items with product data (eager fetch)
        List<CartItem> cartItems = cartItemRepository.findCartItemsWithProductByUserId(userId);
        System.out.println("Cart items found: " + cartItems.size());
        
        if (cartItems == null || cartItems.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }
        
        // Debug: Print cart items
        for (CartItem item : cartItems) {
            System.out.println("Product: " + item.getProduct().getTitle() + 
                               ", Quantity: " + item.getQuantity() + 
                               ", Price: " + item.getProduct().getPrice());
        }
        
        // 2. Calculate total
        BigDecimal totalAmount = cartItems.stream()
            .map(item -> {
                BigDecimal price = item.getProduct().getPrice();
                if (price == null) {
                    throw new RuntimeException("Price not set for product: " + item.getProduct().getId());
                }
                return price.multiply(BigDecimal.valueOf(item.getQuantity()));
            })
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        System.out.println("Total amount: " + totalAmount);
        
        // 3. Get user
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        // 4. Create order
        Order order = new Order();
        order.setUser(user);
        order.setShippingAddressId(request.getShippingAddressId());
        order.setBillingAddressId(request.getBillingAddressId() != null ? 
            request.getBillingAddressId() : request.getShippingAddressId());
        order.setBusinessName(request.getBusinessName());
        order.setTotalAmount(totalAmount);
        order.setStatus("pending");
        
        Order savedOrder = orderRepository.save(order);
        System.out.println("Order created with ID: " + savedOrder.getId());
        
        // 5. Create order items from cart items
        List<OrderItem> orderItems = cartItems.stream()
            .map(cartItem -> {
                OrderItem orderItem = new OrderItem();
                orderItem.setOrder(savedOrder);
                orderItem.setProduct(cartItem.getProduct());
                orderItem.setQuantity(cartItem.getQuantity());
                orderItem.setPriceAtTime(cartItem.getProduct().getPrice());
                // Copy flavor if it exists
                // orderItem.setFlavor(cartItem.getFlavor());
                return orderItem;
            })
            .collect(Collectors.toList());
        
        orderItemRepository.saveAll(orderItems);
        System.out.println("Saved " + orderItems.size() + " order items");
        
        try {
            cartItemRepository.deleteByUserId(userId);
            System.out.println("Cart cleared for user: " + userId);
        } catch (Exception e) {
            System.err.println("Error clearing cart: " + e.getMessage());
        }
        
        // 7. Return response
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Order placed successfully!");
        response.put("orderId", savedOrder.getId().toString());
        response.put("totalAmount", totalAmount);
        response.put("status", "pending");
        
        System.out.println("=== Checkout Complete ===");
        return response;
    }
    
  @Transactional(readOnly = true)
public List<OrderResponseDTO> getUserOrders(Long userId) {
    return orderRepository.findByUser_IdOrderByCreatedAtDesc(userId)
        .stream()
        .map(OrderResponseDTO::fromEntity)
        .collect(Collectors.toList());
}
    
    @Transactional(readOnly = true)
    public Order getOrderById(Long orderId) {
        return orderRepository.findById(orderId)
            .orElseThrow(() -> new RuntimeException("Order not found with id: " + orderId));
    }
    
    @Transactional(readOnly = true)
    public Order getOrderWithUser(Long orderId) {
        return orderRepository.findByIdWithUser(orderId)
            .orElseThrow(() -> new RuntimeException("Order not found with id: " + orderId));
    }
    
    @Transactional(readOnly = true)
    public List<PaymentHistory> getPaymentHistory(Long userId) {
        System.out.println("Getting payment history for user: " + userId);
        return paymentHistoryRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
    
    @Transactional
    public Order updateOrderStatus(Long orderId, String status) {
        Order order = getOrderById(orderId);
        order.setStatus(status.toLowerCase());
        return orderRepository.save(order);
    }
    
    @Transactional
    public void cancelOrder(Long orderId) {
        Order order = getOrderById(orderId);
        
        if ("delivered".equalsIgnoreCase(order.getStatus())) {
            throw new RuntimeException("Cannot cancel delivered order");
        }
        
        order.setStatus("cancelled");
        orderRepository.save(order);
        System.out.println("Order " + orderId + " cancelled");
    }
}