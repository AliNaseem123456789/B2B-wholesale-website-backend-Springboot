package com.example.demo.dto;

import com.example.demo.entity.Order;
import com.example.demo.entity.User;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class OrderResponseDTO {
    
    private Long id;
    private Long userId;
    private String userEmail;
    private String status;
    private BigDecimal totalAmount;
    private String businessName;
    private Long shippingAddressId;
    private Long billingAddressId;
    private LocalDateTime createdAt;
    
    public OrderResponseDTO() {
    }
    
    public OrderResponseDTO(Long id, Long userId, String userEmail, String status, 
                            BigDecimal totalAmount, String businessName, 
                            Long shippingAddressId, Long billingAddressId, 
                            LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.userEmail = userEmail;
        this.status = status;
        this.totalAmount = totalAmount;
        this.businessName = businessName;
        this.shippingAddressId = shippingAddressId;
        this.billingAddressId = billingAddressId;
        this.createdAt = createdAt;
    }
    
    // ✅ Factory method: Converts Entity → Response DTO
    public static OrderResponseDTO fromEntity(Order order) {
        if (order == null) {
            return null;
        }
        
        OrderResponseDTO dto = new OrderResponseDTO();
        dto.id = order.getId();
        dto.status = order.getStatus();
        dto.totalAmount = order.getTotalAmount();
        dto.businessName = order.getBusinessName();
        dto.shippingAddressId = order.getShippingAddressId();
        dto.billingAddressId = order.getBillingAddressId();
        dto.createdAt = order.getCreatedAt();
        
        User user = order.getUser();
        if (user != null) {
            dto.userId = user.getId();
            dto.userEmail = user.getEmail();
        }
        
        return dto;
    }
    
    // ============================================
    // Getters and Setters
    // ============================================
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    
    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    
    public String getBusinessName() { return businessName; }
    public void setBusinessName(String businessName) { this.businessName = businessName; }
    
    public Long getShippingAddressId() { return shippingAddressId; }
    public void setShippingAddressId(Long shippingAddressId) { this.shippingAddressId = shippingAddressId; }
    
    public Long getBillingAddressId() { return billingAddressId; }
    public void setBillingAddressId(Long billingAddressId) { this.billingAddressId = billingAddressId; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}