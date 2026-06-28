package com.example.demo.controller;

import com.example.demo.dto.CheckoutRequest;
import com.example.demo.dto.OrderResponseDTO;
import com.example.demo.entity.PaymentHistory;
import com.example.demo.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
@RestController
@RequestMapping("/api/orders")
public class OrderController {
    
    @Autowired
    private OrderService orderService;
    
    private Long getUserIdFromRequest(HttpServletRequest request) {
        Object userId = request.getAttribute("userId");
        if (userId == null) {
            throw new RuntimeException("User not authenticated");
        }
        return (Long) userId;
    }    
    @GetMapping("/my-orders")
    public ResponseEntity<?> getMyOrders(HttpServletRequest req) {
        try {
            Long userId = getUserIdFromRequest(req);            
            List<OrderResponseDTO> orders = orderService.getUserOrders(userId);
            System.out.println("Found " + orders.size() + " orders for user: " + userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("data", orders);
            response.put("message", "Orders retrieved successfully");
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            System.out.println("Error getting orders: " + e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }
    }
    @GetMapping
    public ResponseEntity<?> getUserOrders(HttpServletRequest req) {
        return getMyOrders(req);
    }    
    @GetMapping("/{id}")
    public ResponseEntity<?> getOrderById(@PathVariable Long id) {
        try {
            Order order = orderService.getOrderById(id);
            OrderResponseDTO orderDTO = OrderResponseDTO.fromEntity(order);
            
            Map<String, Object> response = new HashMap<>();
            response.put("data", orderDTO);
            response.put("message", "Order retrieved successfully");
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }
    
    @PostMapping("/checkout")
    public ResponseEntity<?> checkout(@RequestBody CheckoutRequest request, HttpServletRequest req) {
        try {
            Long userId = getUserIdFromRequest(req);
            Map<String, Object> response = orderService.checkout(userId, request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            System.out.println("Checkout failed: " + e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }
    
    @GetMapping("/payment-history")
    public ResponseEntity<?> getPaymentHistory(HttpServletRequest req) {
        try {
            Long userId = getUserIdFromRequest(req);
            List<PaymentHistory> payments = orderService.getPaymentHistory(userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("data", payments);
            response.put("message", "Payment history retrieved");
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }
    }
}