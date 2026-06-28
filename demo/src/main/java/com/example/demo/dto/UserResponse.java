package com.example.demo.dto;

import com.example.demo.entity.User;
import com.example.demo.entity.Role;

public class UserResponse {
    private Long id;
    private String email;
    private Role role;
    private String firstName;
    private String lastName;
    private String businessName;
    private String phone;
    private Object permissions;
    
    public UserResponse(User user) {
        this.id = user.getId();
        this.email = user.getEmail();
        this.role = user.getRole();
        this.firstName = user.getFirstName();
        this.lastName = user.getLastName();
        this.businessName = user.getBusinessName();
        this.phone = user.getPhone();
    }
    
    public UserResponse(User user, Object permissions) {
        this(user);
        this.permissions = permissions;
    }
    
    // Getters
    public Long getId() { return id; }
    public String getEmail() { return email; }
    public Role getRole() { return role; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getBusinessName() { return businessName; }
    public String getPhone() { return phone; }
    public Object getPermissions() { return permissions; }
}