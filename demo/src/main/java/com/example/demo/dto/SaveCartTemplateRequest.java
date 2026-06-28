package com.example.demo.dto;

import java.math.BigDecimal;
import java.util.List;

public class SaveCartTemplateRequest {
    private String cartName;
    private List<CartItemDTO> items;
    private BigDecimal totalAmount;
    
    public static class CartItemDTO {
        private Long productId;
        private Integer quantity;
        
        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }
        
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
    }
    
    public String getCartName() { return cartName; }
    public void setCartName(String cartName) { this.cartName = cartName; }
    
    public List<CartItemDTO> getItems() { return items; }
    public void setItems(List<CartItemDTO> items) { this.items = items; }
    
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
}