package com.example.demo.controller;

import com.example.demo.dto.*;
import com.example.demo.entity.CreditHistory;
import com.example.demo.entity.User;
import com.example.demo.service.AccountService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
@RestController
@RequestMapping("/api/account")
public class AccountController {
    
    @Autowired
    private AccountService accountService;
    
    private Long getUserIdFromRequest(HttpServletRequest request) {
        Object userId = request.getAttribute("userId");
        if (userId == null) {
            throw new RuntimeException("User not authenticated");
        }
        return (Long) userId;  
    }
    
    @PatchMapping("/update-profile")
    public ResponseEntity<?> updateProfile(@RequestBody UpdateProfileRequest request, HttpServletRequest req) {
        try {
            Long userId = getUserIdFromRequest(req);
            User updatedUser = accountService.updateProfile(userId, request);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Profile updated successfully");
            response.put("user", Map.of(
                "id", updatedUser.getId().toString(),
                "email", updatedUser.getEmail(),
                "firstName", updatedUser.getFirstName(),
                "lastName", updatedUser.getLastName(),
                "businessName", updatedUser.getBusinessName(),
                "phone", updatedUser.getPhone(),
                "role", updatedUser.getRole().name()
            ));
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }
    @PostMapping("/add-subaccount")
    public ResponseEntity<?> addSubAccount(@RequestBody AddSubAccountRequest request, HttpServletRequest req) {
        try {
            Long ownerId = getUserIdFromRequest(req);
            Map<String, Object> result = accountService.addSubAccount(ownerId, request);  
            
            return ResponseEntity.status(HttpStatus.CREATED).body(result);
        } catch (RuntimeException e) {
            // Check for duplicate email
            int status = e.getMessage().contains("already exists") ? 409 : 400;
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.status(status).body(error);
        }
    }    
    @GetMapping("/my-sub-accounts")
    public ResponseEntity<?> getMySubAccounts(HttpServletRequest req) {
        try {
            Long ownerId = getUserIdFromRequest(req);
            Map<String, Object> response = accountService.getMySubAccounts(ownerId);  
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }    
    @PatchMapping("/update-subaccount-permission")
    public ResponseEntity<?> updateSubAccountPermission(@RequestBody UpdateSubAccountPermissionRequest request, HttpServletRequest req) {
        try {
            Long ownerId = getUserIdFromRequest(req);
            Map<String, Object> response = accountService.updateSubAccountPermission(ownerId, request);  
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }    
    @GetMapping("/my-history")
    public ResponseEntity<?> getMyCreditHistory(HttpServletRequest req) {
        try {
            Long userId = getUserIdFromRequest(req);
            List<CreditHistory> history = accountService.getMyCreditHistory(userId);            
            return ResponseEntity.ok(history);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}