package com.example.demo.utils;

import org.springframework.stereotype.Component;

@Component
public class TextNormalizer {
    
    public String normalize(String text) {
        if (text == null || text.trim().isEmpty()) {
            return "";
        }
        
        return text.toLowerCase()
            .trim()
            .replaceAll("[/#&,+._-]+", " ")  // Replace special chars with space
            .replaceAll("[^a-z0-9\\s]", "")  // Remove any non-alphanumeric except space
            .replaceAll("\\s+", " ");        // Collapse multiple spaces to single
    }
    
    public boolean matchesNormalized(String dbValue, String searchValue) {
        if (dbValue == null || searchValue == null) return false;
        String normalizedDb = normalize(dbValue);
        String normalizedSearch = normalize(searchValue);
        return normalizedDb.equals(normalizedSearch) ||
               normalizedDb.contains(normalizedSearch) ||
               normalizedSearch.contains(normalizedDb);
    }
}