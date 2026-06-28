package com.example.demo.repository;

import com.example.demo.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    // Basic queries
    Optional<Product> findById(Long id);
    List<Product> findByBrand(String brand);
    
    // Search by title containing text (case insensitive)
    List<Product> findByTitleContainingIgnoreCase(String title);
    
    // Get newest products first
    List<Product> findAllByOrderByCreatedAtDesc();
    List<Product> findTop10ByOrderByCreatedAtDesc();  // Top 10 newest
    Page<Product> findByTitleContainingIgnoreCase(String title, Pageable pageable);  // This is correct
    
    @Query(value = "SELECT * FROM products LIMIT :limit", nativeQuery = true)
    List<Product> findFeaturedProducts(@Param("limit") int limit);
    
    @Query(value = "SELECT * FROM products OFFSET :offset LIMIT :limit", nativeQuery = true)
    List<Product> findProductsWithOffset(@Param("offset") int offset, @Param("limit") int limit);
    

    @Query(value = "SELECT * FROM products WHERE :category = ANY(categories)", nativeQuery = true)
    List<Product> findByCategoryContaining(@Param("category") String category);    
    @Query("SELECT p FROM Product p")
    List<Product> findAllProducts();      
    long countByBrand(String brand);    
    @Query("SELECT DISTINCT p.brand FROM Product p")
    List<String> findAllDistinctBrands();
}