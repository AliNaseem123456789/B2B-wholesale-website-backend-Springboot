package com.example.demo.dto;

import com.example.demo.entity.Product;
import java.math.BigDecimal;
import java.util.List;

public class CartResponseDTO {
    private Integer quantity;
    private Long product_id;
    private ProductInfo products;  // Nested object like Node.js
    
    public CartResponseDTO(Product product, Integer quantity) {
        this.quantity = quantity;
        this.product_id = product.getId();
        this.products = new ProductInfo(product);
    }
    
    // Getters and Setters
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    
    public Long getProduct_id() { return product_id; }
    public void setProduct_id(Long product_id) { this.product_id = product_id; }
    
    public ProductInfo getProducts() { return products; }
    public void setProducts(ProductInfo products) { this.products = products; }
    
    // Inner class for nested product info
    public static class ProductInfo {
        private Long id;
        private String title;
        private String brand;
        private BigDecimal price;
        private String description;
        private String url;
        private List<String> flavors;
        private List<String> categories;
        
        public ProductInfo(Product product) {
            this.id = product.getId();
            this.title = product.getTitle();
            this.brand = product.getBrand();
            this.price = product.getPrice();
            this.description = product.getDescription();
            this.url = product.getUrl();
            this.flavors = product.getFlavorsList();
            this.categories = product.getCategoriesList();
        }
        
        // Getters
        public Long getId() { return id; }
        public String getTitle() { return title; }
        public String getBrand() { return brand; }
        public BigDecimal getPrice() { return price; }
        public String getDescription() { return description; }
        public String getUrl() { return url; }
        public List<String> getFlavors() { return flavors; }
        public List<String> getCategories() { return categories; }
    }
}