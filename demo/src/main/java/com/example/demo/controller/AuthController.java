package com.example.demo.controller;

import com.example.demo.dto.*;
import com.example.demo.entity.User;
import com.example.demo.service.AuthService;
import com.example.demo.security.JwtUtil;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    @Autowired
    private JwtUtil jwtUtil; 

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request, 
                                   HttpServletRequest httpRequest,
                                   HttpServletResponse response) {
        try {
            Map<String, Object> loginResult = authService.login(request, httpRequest);
            String accessToken = (String) loginResult.get("accessToken");
            String refreshToken = (String) loginResult.get("refreshToken");
            UserResponse userResponse = (UserResponse) loginResult.get("user");
            
            setAccessTokenCookie(response, accessToken);
            setRefreshTokenCookie(response, refreshToken);
            
            Map<String, Object> userMap = new HashMap<>();
            userMap.put("id", userResponse.getId().toString());
            userMap.put("email", userResponse.getEmail());
            userMap.put("role", userResponse.getRole());
            userMap.put("permissions", null);
            
            Map<String, Object> responseBody = new HashMap<>();
            responseBody.put("message", "Login successful");
            responseBody.put("user", userMap);
            
            return ResponseEntity.ok(responseBody);
            
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", e.getMessage()));
        }
    }
    
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request,
                                      HttpServletRequest httpRequest,
                                      HttpServletResponse response) {
        try {
            Map<String, Object> registerResult = authService.register(request, httpRequest);
            String accessToken = (String) registerResult.get("accessToken");
            String refreshToken = (String) registerResult.get("refreshToken");
            UserResponse userResponse = (UserResponse) registerResult.get("user");
            
            setAccessTokenCookie(response, accessToken);
            setRefreshTokenCookie(response, refreshToken);
            
            Map<String, Object> responseBody = new HashMap<>();
            responseBody.put("message", "User registered successfully");
            responseBody.put("user", Map.of(
                "id", userResponse.getId().toString(),
                "email", userResponse.getEmail(),
                "role", userResponse.getRole()
            ));
            
            return ResponseEntity.status(HttpStatus.CREATED).body(responseBody);
            
        } catch (RuntimeException e) {
            int status = e.getMessage().contains("already exists") ? 409 : 400;
            return ResponseEntity.status(status)
                .body(Map.of("message", e.getMessage()));
        }
    }
    
    @GetMapping("/me")
    public ResponseEntity<?> getMe(@CookieValue(name = "accessToken", required = false) String token) {
        if (token == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Not authenticated"));
        }
        
        try {
            Map<String, Object> userData = authService.getMe(token);
            return ResponseEntity.ok(Map.of("user", userData));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", e.getMessage()));
        }
    }
    @PostMapping("/logout")
    public ResponseEntity<?> logout(@CookieValue(name = "refreshToken", required = false) String refreshToken,
                                    HttpServletResponse response) {
        authService.logout(refreshToken);
        
        clearAccessTokenCookie(response);
        clearRefreshTokenCookie(response);
        
        return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
    }
    
    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@CookieValue(name = "refreshToken", required = false) String refreshToken,
                                     HttpServletResponse response) {
        if (refreshToken == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "No refresh token provided"));
        }
        
        try {
            Map<String, Object> result = authService.refreshAccessToken(refreshToken);
            setAccessTokenCookie(response, (String) result.get("accessToken"));
            
            return ResponseEntity.ok(Map.of("message", "Token refreshed successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping("/logout-all")
    public ResponseEntity<?> logoutAllDevices(@CookieValue(name = "accessToken", required = false) String token,
                                              HttpServletResponse response) {
        if (token == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Not authenticated"));
        }
        
        try {
            Long userId = jwtUtil.extractUserId(token);
            Map<String, Object> result = authService.logoutAllDevices(userId);
            
            clearAccessTokenCookie(response);
            clearRefreshTokenCookie(response);
            
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/sessions")
    public ResponseEntity<?> getActiveSessions(@CookieValue(name = "accessToken", required = false) String token) {
        if (token == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Not authenticated"));
        }
        
        try {
            Long userId = jwtUtil.extractUserId(token);
            List<Map<String, Object>> sessions = authService.getActiveSessions(userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("sessions", sessions);
            response.put("total", sessions.size());
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", e.getMessage()));
        }
    }
    private void setAccessTokenCookie(HttpServletResponse response, String token) {
        Cookie cookie = new Cookie("accessToken", token);
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/");
        cookie.setMaxAge(15 * 60);
        cookie.setAttribute("SameSite", "None");
        response.addCookie(cookie);
    }
    
    private void setRefreshTokenCookie(HttpServletResponse response, String token) {
        Cookie cookie = new Cookie("refreshToken", token);
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/api/auth/refresh");
        cookie.setMaxAge(7 * 24 * 60 * 60);
        cookie.setAttribute("SameSite", "None");
        response.addCookie(cookie);
    }
    
    private void clearAccessTokenCookie(HttpServletResponse response) {
        Cookie cookie = new Cookie("accessToken", "");
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
    }
    
    private void clearRefreshTokenCookie(HttpServletResponse response) {
        Cookie cookie = new Cookie("refreshToken", "");
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/api/auth/refresh");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
    }
}