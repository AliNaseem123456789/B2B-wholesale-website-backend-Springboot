package com.example.demo.repository;

import com.example.demo.entity.SavedCart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface SavedCartRepository extends JpaRepository<SavedCart, Long> {
    List<SavedCart> findByUserIdOrderByCreatedAtDesc(Long userId);
     Optional<SavedCart> findTopByUserIdOrderByCreatedAtDesc(Long userId);
}