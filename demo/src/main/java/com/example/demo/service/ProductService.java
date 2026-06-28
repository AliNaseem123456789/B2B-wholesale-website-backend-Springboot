package com.example.demo.service;

import com.example.demo.dto.ProductRequest;
import com.example.demo.dto.ProductResponse;
import com.example.demo.dto.BrandResponse;
import com.example.demo.entity.Product;
import com.example.demo.repository.ProductRepository;
import com.example.demo.repository.BrandRepository;
import com.example.demo.utils.TextNormalizer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService {
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private TextNormalizer textNormalizer;

    @Autowired
    private BrandRepository brandRepository;
    
   
    public List<BrandResponse> getAllBrands() {
        return brandRepository.findAll().stream()
            .map(BrandResponse::new)
            .collect(Collectors.toList());
    }

    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll().stream()
            .map(ProductResponse::new)
            .collect(Collectors.toList());
    }
    
    public List<ProductResponse> getProductsByBrand(String brand) {
        return productRepository.findByBrand(brand).stream()
            .map(ProductResponse::new)
            .collect(Collectors.toList());
    }
    
    public List<ProductResponse> getProductsByCategory(String categoryRaw) {
        String normalizedInput = textNormalizer.normalize(categoryRaw);
        
        List<Product> allProducts = productRepository.findAllProducts();
        
        List<Product> filtered = allProducts.stream()
            .filter(product -> {
                if (product.getCategories() == null) return false;
                for (String cat : product.getCategories()) {
                    if (textNormalizer.matchesNormalized(cat, normalizedInput)) {
                        return true;
                    }
                }
                return false;
            })
            .collect(Collectors.toList());
        
        return filtered.stream()
            .map(ProductResponse::new)
            .collect(Collectors.toList());
    }
    
    public HomeProductsResponse getHomeProducts() {
        // Featured: first 15 products
        List<ProductResponse> featured = productRepository.findFeaturedProducts(15).stream()
            .map(ProductResponse::new)
            .collect(Collectors.toList());
        
        // New Arrivals: newest 10 products
        List<ProductResponse> newArrivals = productRepository.findTop10ByOrderByCreatedAtDesc().stream()
            .map(ProductResponse::new)
            .collect(Collectors.toList());
        
        // Best Sellers: products 15-24 (simulated)
        List<ProductResponse> bestSellers = productRepository.findProductsWithOffset(15, 10).stream()
            .map(ProductResponse::new)
            .collect(Collectors.toList());
        
        return new HomeProductsResponse(featured, newArrivals, bestSellers);
    }
    
    // GET: Product by ID (like fetchProductById)
    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
        return new ProductResponse(product);
    }
    
    // POST: Add product (like addProduct)
    public ProductResponse addProduct(ProductRequest request) {
        // Validate required fields
        if (request.getTitle() == null || request.getBrand() == null) {
            throw new IllegalArgumentException("Title and brand are required");
        }
        
        Product product = new Product();
        product.setTitle(request.getTitle());
        product.setBrand(request.getBrand());
        product.setDescription(request.getDescription());
        product.setSku(request.getSku());
        product.setUrl(request.getUrl());
        product.setPrice(request.getPrice());
        
        // Handle array fields
        if (request.getCategories() != null) {
            product.setCategoriesList(request.getCategories());
        }
        if (request.getFlavors() != null) {
            product.setFlavorsList(request.getFlavors());
        }
        
        Product saved = productRepository.save(product);
        return new ProductResponse(saved);
    }
    
    // Inner class for home page response
    public static class HomeProductsResponse {
        private List<ProductResponse> featured;
        private List<ProductResponse> newArrivals;
        private List<ProductResponse> bestSellers;
        
        public HomeProductsResponse(List<ProductResponse> featured, 
                                     List<ProductResponse> newArrivals,
                                     List<ProductResponse> bestSellers) {
            this.featured = featured;
            this.newArrivals = newArrivals;
            this.bestSellers = bestSellers;
        }
        
        public List<ProductResponse> getFeatured() { return featured; }
        public List<ProductResponse> getNewArrivals() { return newArrivals; }
        public List<ProductResponse> getBestSellers() { return bestSellers; }
    }
}