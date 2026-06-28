package com.example.demo.dto;

import com.example.demo.entity.Brand;

public class BrandResponse {
    private Long id;
    private String name;
    
    public BrandResponse(Brand brand) {
        this.id = brand.getId();
        this.name = brand.getName();
    }
    
    public Long getId() {
        return id;
    }
    
    public String getName() {
        return name;
    }
}