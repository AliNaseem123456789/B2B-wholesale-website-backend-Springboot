package com.example.demo.service;

import com.example.demo.dto.*;
import com.example.demo.entity.RefreshToken;
import com.example.demo.entity.User;
import com.example.demo.repository.RefreshTokenRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AuthService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private RefreshTokenRepository refreshTokenRepository;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    @Transactional
    public Map<String, Object> login(LoginRequest request, HttpServletRequest httpRequest) {
        User user = userRepository.findByEmail(request.getEmail())
            .orElseThrow(() -> new RuntimeException("Invalid credentials"));
        
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new RuntimeException("Invalid credentials");
        }
        
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);
        
        String ipAddress = getClientIp(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");
        String deviceInfo = getDeviceInfo(userAgent);
        
        String accessToken = jwtUtil.generateAccessTokenWithBinding(
            user.getId(), 
            user.getEmail(), 
            user.getRole().name(),
            ipAddress,
            userAgent
        );
        
        String refreshToken = jwtUtil.generateRefreshToken(user.getId(), user.getEmail());
        
        saveRefreshToken(refreshToken, user, deviceInfo, ipAddress, userAgent);
        
        UserResponse userResponse = new UserResponse(user);
        
        Map<String, Object> result = new HashMap<>();
        result.put("token", accessToken);
        result.put("accessToken", accessToken);
        result.put("refreshToken", refreshToken);
        result.put("user", userResponse);
        
        return result;
    }

    @Transactional
    public Map<String, Object> register(RegisterRequest request, HttpServletRequest httpRequest) {
        if (request.getPassword().length() < 8) {
            throw new RuntimeException("Password must be at least 8 characters");
        }
        
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("User already exists");
        }
        
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(com.example.demo.entity.Role.USER);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        
        User savedUser = userRepository.save(user);
        
        String ipAddress = getClientIp(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");
        String deviceInfo = getDeviceInfo(userAgent);
        
        String accessToken = jwtUtil.generateAccessTokenWithBinding(
            savedUser.getId(), 
            savedUser.getEmail(), 
            savedUser.getRole().name(),
            ipAddress,
            userAgent
        );
        
        String refreshToken = jwtUtil.generateRefreshToken(savedUser.getId(), savedUser.getEmail());
        
        saveRefreshToken(refreshToken, savedUser, deviceInfo, ipAddress, userAgent);
        
        UserResponse userResponse = new UserResponse(savedUser);
        
        Map<String, Object> result = new HashMap<>();
        result.put("token", accessToken);
        result.put("accessToken", accessToken);
        result.put("refreshToken", refreshToken);
        result.put("user", userResponse);
        
        return result;
    }
    

    @Transactional
    public Map<String, Object> refreshAccessToken(String refreshToken) {
        if (!jwtUtil.isRefreshToken(refreshToken)) {
            throw new RuntimeException("Invalid refresh token");
        }
        
        Claims claims = jwtUtil.validateToken(refreshToken);
        Long userId = Long.parseLong(claims.getSubject());
        
        RefreshToken storedToken = refreshTokenRepository.findByToken(refreshToken)
            .orElseThrow(() -> new RuntimeException("Refresh token not found"));
        
        if (storedToken.isRevoked()) {
            throw new RuntimeException("Refresh token has been revoked");
        }
        
        if (storedToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Refresh token has expired");
        }
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        String newAccessToken = jwtUtil.generateAccessToken(
            user.getId(), 
            user.getEmail(), 
            user.getRole().name()
        );
        
        Map<String, Object> result = new HashMap<>();
        result.put("accessToken", newAccessToken);
        result.put("refreshToken", refreshToken);
        
        return result;
    }
    

    @Transactional
    public Map<String, Object> logoutAllDevices(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        long activeTokens = refreshTokenRepository.countActiveTokensByUser(userId, LocalDateTime.now());
        int revokedCount = refreshTokenRepository.revokeAllUserTokens(userId, LocalDateTime.now());
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Logged out from all devices successfully");
        response.put("devicesLoggedOut", revokedCount);
        response.put("devicesActive", activeTokens);
        response.put("timestamp", LocalDateTime.now());
        
        return response;
    }
    
=
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getActiveSessions(Long userId) {
        List<RefreshToken> activeTokens = refreshTokenRepository.findAllActiveTokensByUser(userId, LocalDateTime.now());
        
        return activeTokens.stream().map(token -> {
            Map<String, Object> session = new HashMap<>();
            session.put("deviceInfo", token.getDeviceInfo());
            session.put("ipAddress", token.getIpAddress());
            session.put("createdAt", token.getCreatedAt());
            session.put("expiresAt", token.getExpiresAt());
            session.put("id", token.getId());
            return session;
        }).collect(Collectors.toList());
    }
    @Transactional
    public void logout(String refreshToken) {
        if (refreshToken != null) {
            RefreshToken token = refreshTokenRepository.findByToken(refreshToken)
                .orElse(null);
            if (token != null) {
                token.revoke();
                refreshTokenRepository.save(token);
            }
        }
    }
    
    public Map<String, Object> getMe(String token) {
        Long userId = jwtUtil.extractUserId(token);
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        Map<String, Object> permissions = null;
        if (user.getRole() == com.example.demo.entity.Role.SUBACCOUNT) {
            // Fetch permissions if needed
        }
        
        Map<String, Object> userData = new HashMap<>();
        userData.put("id", user.getId().toString());
        userData.put("email", user.getEmail());
        userData.put("role", user.getRole().name());
        userData.put("firstName", user.getFirstName());
        userData.put("lastName", user.getLastName());
        userData.put("businessName", user.getBusinessName());
        userData.put("phone", user.getPhone());
        userData.put("permissions", permissions);
        
        return userData;
    }

    
    private void saveRefreshToken(String token, User user, String deviceInfo, String ipAddress, String userAgent) {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken(token);
        refreshToken.setUser(user);
        refreshToken.setExpiresAt(LocalDateTime.now().plusDays(7));
        refreshToken.setRevoked(false);
        refreshToken.setDeviceInfo(deviceInfo);
        refreshToken.setIpAddress(ipAddress);
        refreshToken.setUserAgent(userAgent);
        refreshTokenRepository.save(refreshToken);
    }
    
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
    
    private String getDeviceInfo(String userAgent) {
        if (userAgent == null) return "Unknown Device";
        if (userAgent.toLowerCase().contains("mobile")) return "Mobile";
        if (userAgent.toLowerCase().contains("tablet")) return "Tablet";
        if (userAgent.toLowerCase().contains("android")) return "Android";
        if (userAgent.toLowerCase().contains("iphone") || userAgent.toLowerCase().contains("ios")) return "iOS";
        return "Desktop";
    }
}