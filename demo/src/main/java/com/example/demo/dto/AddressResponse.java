package com.example.demo.dto;

import com.example.demo.entity.Address;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.format.DateTimeFormatter;

public class AddressResponse {
    private Long id;
    
    @JsonProperty("user_id")
    private String userId;
    
    @JsonProperty("full_name")
    private String fullName;
    
    @JsonProperty("address_line1")
    private String addressLine1;
    
    @JsonProperty("address_line2")
    private String addressLine2;
    
    private String city;
    private String state;
    
    @JsonProperty("postal_code")
    private String postalCode;
    
    private String country;
    private String phone;
    
    @JsonProperty("address_type")
    private String addressType;
    
    @JsonProperty("is_default")
    private Boolean isDefault;
    
    @JsonProperty("created_at")
    private String createdAt;
    
    public AddressResponse(Address address) {
        this.id = address.getId();
        this.userId = address.getUser() != null ? address.getUser().getId().toString() : null;
        this.fullName = address.getFullName();
        this.addressLine1 = address.getAddressLine1();
        this.addressLine2 = address.getAddressLine2();
        this.city = address.getCity();
        this.state = address.getState();
        this.postalCode = address.getPostalCode();
        this.country = address.getCountry();
        this.phone = address.getPhone();
        this.addressType = address.getAddressType() != null ? 
            address.getAddressType().toLowerCase() : "shipping";
        this.isDefault = address.getIsDefault();
        this.createdAt = address.getCreatedAt() != null ? 
            address.getCreatedAt().toString() : null;
    }
    
    public Long getId() { return id; }
    public String getUserId() { return userId; }
    public String getFullName() { return fullName; }
    public String getAddressLine1() { return addressLine1; }
    public String getAddressLine2() { return addressLine2; }
    public String getCity() { return city; }
    public String getState() { return state; }
    public String getPostalCode() { return postalCode; }
    public String getCountry() { return country; }
    public String getPhone() { return phone; }
    public String getAddressType() { return addressType; }
    public Boolean getIsDefault() { return isDefault; }
    public String getCreatedAt() { return createdAt; }
}