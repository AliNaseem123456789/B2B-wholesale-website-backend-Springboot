package com.example.demo.dto;

import com.example.demo.entity.SubAccount;
import com.example.demo.entity.User;
import java.time.LocalDateTime;

public class SubAccountResponse {
    private Long id;
    private UserInfo user;
    private String permissions;
    
    public SubAccountResponse(SubAccount subAccount) {
        this.id = subAccount.getId();
        this.permissions = subAccount.getPermissions();
        
        User u = subAccount.getUser();
        if (u != null) {
            this.user = new UserInfo(u.getId(), u.getEmail(), u.getFirstName(), 
                                      u.getLastName(), u.getCreatedAt());
        }
    }
    
    public static class UserInfo {
        private Long id;
        private String email;
        private String firstName;
        private String lastName;
        private LocalDateTime createdAt;
        
        public UserInfo(Long id, String email, String firstName, String lastName, LocalDateTime createdAt) {
            this.id = id;
            this.email = email;
            this.firstName = firstName;
            this.lastName = lastName;
            this.createdAt = createdAt;
        }
        
        // Getters
        public Long getId() { return id; }
        public String getEmail() { return email; }
        public String getFirstName() { return firstName; }
        public String getLastName() { return lastName; }
        public LocalDateTime getCreatedAt() { return createdAt; }
    }
    
    public Long getId() { return id; }
    public UserInfo getUser() { return user; }
    public String getPermissions() { return permissions; }
}