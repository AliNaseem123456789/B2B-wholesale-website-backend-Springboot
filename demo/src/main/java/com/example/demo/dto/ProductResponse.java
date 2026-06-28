
// ProductResponse DTO
package com.example.demo.dto;

import com.example.demo.entity.Product;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class ProductResponse {
    private Long id;
    private String title;
    private String brand;
    private String description;
    private String sku;
    private List<String> categories;
    private List<String> flavors;
    private String url;
    private BigDecimal price;
    private String createdAt;
    
    public ProductResponse(Product product) {
        this.id = product.getId();
        this.title = product.getTitle();
        this.brand = product.getBrand();
        this.description = product.getDescription();
        this.sku = product.getSku();
        this.categories = product.getCategoriesList();
        this.flavors = product.getFlavorsList();
        this.url = product.getUrl();
        this.price = product.getPrice();
        this.createdAt = product.getCreatedAt() != null ? product.getCreatedAt().toString() : null;
    }
    
    // Getters only (no setters needed for response)
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getBrand() { return brand; }
    public String getDescription() { return description; }
    public String getSku() { return sku; }
    public List<String> getCategories() { return categories; }
    public List<String> getFlavors() { return flavors; }
    public String getUrl() { return url; }
    public BigDecimal getPrice() { return price; }
    public String getCreatedAt() { return createdAt; }
}