// ProductRequest DTO (for creating/updating)
package com.example.demo.dto;
import java.math.BigDecimal;
import java.util.List;

import com.example.demo.entity.Product;
public class ProductRequest {
    private String title;
    private String brand;
    private String description;
    private String sku;
    private List<String> categories;
    private List<String> flavors;
    private String url;
    private BigDecimal price;
    
    // Constructors
    public ProductRequest() {}
    
    // Getters and Setters
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    
    public List<String> getCategories() { return categories; }
    public void setCategories(List<String> categories) { this.categories = categories; }
    
    public List<String> getFlavors() { return flavors; }
    public void setFlavors(List<String> flavors) { this.flavors = flavors; }
    
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
}
