package com.example.demo.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "products", schema = "public")
public class Product {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String title;
    
    @Column(nullable = false)
    private String brand;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(columnDefinition = "TEXT")
private String sku;
    
    // PostgreSQL array for categories
    @Column(columnDefinition = "text[]")
    private String[] categories;
    
    // PostgreSQL array for flavors
    @Column(columnDefinition = "text[]")
    private String[] flavors;
    
    private String url;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    private BigDecimal price;
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<CartItem> cartItems = new ArrayList<>();
    
    // Constructors
    public Product() {
        this.createdAt = LocalDateTime.now();
    }
    
    public Product(String title, String brand, BigDecimal price) {
        this.title = title;
        this.brand = brand;
        this.price = price;
        this.createdAt = LocalDateTime.now();
    }

    public void setCategoriesList(List<String> categoryList) {
        this.categories = categoryList.toArray(new String[0]);
    }
    
    public List<String> getCategoriesList() {
        return this.categories != null ? List.of(this.categories) : new ArrayList<>();
    }
    
    public void setFlavorsList(List<String> flavorList) {
        this.flavors = flavorList.toArray(new String[0]);
    }
    
    public List<String> getFlavorsList() {
        return this.flavors != null ? List.of(this.flavors) : new ArrayList<>();
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    
    public String[] getCategories() { return categories; }
    public void setCategories(String[] categories) { this.categories = categories; }
    
    public String[] getFlavors() { return flavors; }
    public void setFlavors(String[] flavors) { this.flavors = flavors; }
    
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public List<CartItem> getCartItems() { return cartItems; }
    public void setCartItems(List<CartItem> cartItems) { this.cartItems = cartItems; }
}