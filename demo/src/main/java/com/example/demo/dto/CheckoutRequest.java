package com.example.demo.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class CheckoutRequest {
    @JsonProperty("shipping_address_id")
    private Long shippingAddressId;
    
    @JsonProperty("billing_address_id")
    private Long billingAddressId;
    
    @JsonProperty("business_name")
    private String businessName;
    
    // Getters and Setters
    public Long getShippingAddressId() { return shippingAddressId; }
    public void setShippingAddressId(Long shippingAddressId) { this.shippingAddressId = shippingAddressId; }
    
    public Long getBillingAddressId() { return billingAddressId; }
    public void setBillingAddressId(Long billingAddressId) { this.billingAddressId = billingAddressId; }
    
    public String getBusinessName() { return businessName; }
    public void setBusinessName(String businessName) { this.businessName = businessName; }
}