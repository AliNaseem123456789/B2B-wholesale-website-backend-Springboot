package com.example.demo.service;

import com.example.demo.dto.*;
import com.example.demo.entity.*;
import com.example.demo.repository.*;
import tools.jackson.databind.json.JsonMapper;  
import tools.jackson.core.type.TypeReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AccountService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private SubAccountRepository subAccountRepository;
    
    @Autowired
    private CreditHistoryRepository creditHistoryRepository;
    
    @Autowired
    private JsonMapper jsonMapper;
    
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    // Helper method to safely parse JSON
    private Map<String, Boolean> parsePermissions(String permissionsJson) {
        if (permissionsJson == null || permissionsJson.isEmpty() || permissionsJson.equals("null")) {
            Map<String, Boolean> defaultPermissions = new HashMap<>();
            defaultPermissions.put("can_place_order", true);
            return defaultPermissions;
        }
        
        try {
            return jsonMapper.readValue(permissionsJson, new TypeReference<Map<String, Boolean>>() {});
        } catch (Exception e) {
            Map<String, Boolean> defaultPermissions = new HashMap<>();
            defaultPermissions.put("can_place_order", true);
            return defaultPermissions;
        }
    }
    
    // Update Profile
    @Transactional
    public User updateProfile(Long userId, UpdateProfileRequest request) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (request.getFirstName() != null) user.setFirstName(request.getFirstName());
        if (request.getLastName() != null) user.setLastName(request.getLastName());
        if (request.getBusinessName() != null) user.setBusinessName(request.getBusinessName());
        if (request.getPhone() != null) user.setPhone(request.getPhone());
        
        return userRepository.save(user);
    }
    
    // Add SubAccount
    @Transactional
    public Map<String, Object> addSubAccount(Long ownerId, AddSubAccountRequest request) {
        User owner = userRepository.findById(ownerId)
            .orElseThrow(() -> new RuntimeException("Owner not found"));
        
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        
        User subUser = new User();
        subUser.setEmail(request.getEmail());
        subUser.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        subUser.setFirstName(request.getFirstName());
        subUser.setLastName(request.getLastName());
        subUser.setRole(Role.SUBACCOUNT);
        
        User savedSubUser = userRepository.save(subUser);
        
        SubAccount subAccount = new SubAccount();
        subAccount.setUser(savedSubUser);
        subAccount.setParent(owner);
        
        Map<String, Boolean> permissions = new HashMap<>();
        permissions.put("can_place_order", request.getCanPlaceOrder() != null ? request.getCanPlaceOrder() : true);
        
        try {
            String permissionsJson = jsonMapper.writeValueAsString(permissions);
            subAccount.setPermissions(permissionsJson);
        } catch (Exception e) {
            subAccount.setPermissions("{\"can_place_order\":true}");
        }
        
        subAccountRepository.save(subAccount);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Subaccount created successfully");
        return response;
    }
    
    // Get My SubAccounts
    public Map<String, Object> getMySubAccounts(Long ownerId) {
        List<SubAccount> subAccounts = subAccountRepository.findByParentIdWithUser(ownerId);
        
        List<Map<String, Object>> subAccountList = subAccounts.stream()
            .map(sa -> {
                Map<String, Object> subAccountData = new HashMap<>();
                subAccountData.put("id", sa.getId());
                
                Map<String, Boolean> permissions = parsePermissions(sa.getPermissions());
                boolean canPlaceOrder = permissions.getOrDefault("can_place_order", true);
                subAccountData.put("permissions", Map.of("can_place_order", canPlaceOrder));
                
                User user = sa.getUser();
                Map<String, Object> userData = new HashMap<>();
                userData.put("id", user.getId().toString());
                userData.put("email", user.getEmail());
                userData.put("first_name", user.getFirstName());
                userData.put("last_name", user.getLastName());
                userData.put("created_at", user.getCreatedAt());
                subAccountData.put("users", userData);
                
                return subAccountData;
            })
            .collect(Collectors.toList());
        
        Map<String, Object> response = new HashMap<>();
        response.put("data", subAccountList);
        return response;
    }
    
    // Update SubAccount Permission
    @Transactional
    public Map<String, Object> updateSubAccountPermission(Long ownerId, UpdateSubAccountPermissionRequest request) {
        SubAccount subAccount = subAccountRepository.findById(request.getSubAccountId())
            .orElseThrow(() -> new RuntimeException("SubAccount not found"));
        
        if (!subAccount.getParent().getId().equals(ownerId)) {
            throw new RuntimeException("Unauthorized: You don't own this sub-account");
        }
        
        Map<String, Boolean> permissions = new HashMap<>();
        permissions.put("can_place_order", request.getCanPlaceOrder());
        
        try {
            String permissionsJson = jsonMapper.writeValueAsString(permissions);
            subAccount.setPermissions(permissionsJson);
        } catch (Exception e) {
            throw new RuntimeException("Failed to update permissions");
        }
        
        subAccountRepository.save(subAccount);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Permissions updated");
        response.put("data", Map.of(
            "id", subAccount.getId(),
            "permissions", permissions
        ));
        return response;
    }
    
    // Get My Credit History
    public List<CreditHistory> getMyCreditHistory(Long userId) {
        return creditHistoryRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
}