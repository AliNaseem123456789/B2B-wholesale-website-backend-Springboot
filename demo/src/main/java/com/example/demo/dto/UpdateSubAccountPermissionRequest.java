package com.example.demo.dto;

public class UpdateSubAccountPermissionRequest {
    private Long subAccountId;
    private Boolean canPlaceOrder;
    
    public Long getSubAccountId() { return subAccountId; }
    public void setSubAccountId(Long subAccountId) { this.subAccountId = subAccountId; }
    
    public Boolean getCanPlaceOrder() { return canPlaceOrder; }
    public void setCanPlaceOrder(Boolean canPlaceOrder) { this.canPlaceOrder = canPlaceOrder; }
}