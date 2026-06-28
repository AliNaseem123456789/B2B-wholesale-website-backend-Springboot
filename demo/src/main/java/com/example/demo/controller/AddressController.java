package com.example.demo.controller;

import com.example.demo.dto.AddressRequest;
import com.example.demo.dto.AddressResponse;
import com.example.demo.entity.Address;
import com.example.demo.service.AddressService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
@RestController
@RequestMapping("/api/address")
public class AddressController {
    
    @Autowired
    private AddressService addressService;
    
    private Long getUserIdFromRequest(HttpServletRequest request) {
        Object userId = request.getAttribute("userId");
        if (userId == null) {
            throw new RuntimeException("User not authenticated");
        }
        return (Long) userId;
    }
    
    // GET: /api/address - EXACT match with Node.js
    @GetMapping
    public ResponseEntity<?> fetchUserAddresses(HttpServletRequest req) {
        try {
            Long userId = getUserIdFromRequest(req);
            List<Address> addresses = addressService.fetchUserAddresses(userId);
            
            List<AddressResponse> formattedAddresses = addresses.stream()
                .map(AddressResponse::new)
                .collect(Collectors.toList());
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Addresses fetched ");
            response.put("data", formattedAddresses);
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Server error");
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
    
    // POST: /api/address - EXACT match with Node.js
    @PostMapping
    public ResponseEntity<?> addUserAddress(@RequestBody AddressRequest request, HttpServletRequest req) {
        try {
            Long userId = getUserIdFromRequest(req);
            Address savedAddress = addressService.addAddress(userId, request);
            AddressResponse addressResponse = new AddressResponse(savedAddress);
            
            // Convert id to string like Node.js
            Map<String, Object> dataMap = new HashMap<>();
            dataMap.put("id", addressResponse.getId().toString());
            dataMap.put("user_id", addressResponse.getUserId());
            dataMap.put("full_name", addressResponse.getFullName());
            dataMap.put("address_line1", addressResponse.getAddressLine1());
            dataMap.put("address_line2", addressResponse.getAddressLine2());
            dataMap.put("city", addressResponse.getCity());
            dataMap.put("state", addressResponse.getState());
            dataMap.put("postal_code", addressResponse.getPostalCode());
            dataMap.put("country", addressResponse.getCountry());
            dataMap.put("phone", addressResponse.getPhone());
            dataMap.put("address_type", addressResponse.getAddressType());
            dataMap.put("is_default", addressResponse.getIsDefault());
            dataMap.put("created_at", addressResponse.getCreatedAt());
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Address added successfully");
            response.put("data", dataMap);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Server error");
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
    
    // DELETE: /api/address/{id} - EXACT match with Node.js
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAddress(@PathVariable Long id, HttpServletRequest req) {
        try {
            Long userId = getUserIdFromRequest(req);
            addressService.deleteAddress(userId, id);
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "Address deleted successfully");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Server error");
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
    
    // PATCH: /api/address/{id}/default - EXACT match with Node.js
    @PatchMapping("/{id}/default")
    public ResponseEntity<?> setDefaultAddress(@PathVariable Long id, HttpServletRequest req) {
        try {
            Long userId = getUserIdFromRequest(req);
            Address updatedAddress = addressService.setDefaultAddress(userId, id);
            AddressResponse addressResponse = new AddressResponse(updatedAddress);
            
            // Convert id to string like Node.js
            Map<String, Object> dataMap = new HashMap<>();
            dataMap.put("id", addressResponse.getId().toString());
            dataMap.put("user_id", addressResponse.getUserId());
            dataMap.put("full_name", addressResponse.getFullName());
            dataMap.put("address_line1", addressResponse.getAddressLine1());
            dataMap.put("address_line2", addressResponse.getAddressLine2());
            dataMap.put("city", addressResponse.getCity());
            dataMap.put("state", addressResponse.getState());
            dataMap.put("postal_code", addressResponse.getPostalCode());
            dataMap.put("country", addressResponse.getCountry());
            dataMap.put("phone", addressResponse.getPhone());
            dataMap.put("address_type", addressResponse.getAddressType());
            dataMap.put("is_default", addressResponse.getIsDefault());
            dataMap.put("created_at", addressResponse.getCreatedAt());
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Default address updated");
            response.put("data", dataMap);
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Server error");
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}