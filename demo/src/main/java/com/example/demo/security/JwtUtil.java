package com.example.demo.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Date;

@Component
public class JwtUtil {
    
    @Value("${jwt.secret}")
    private String secret;
    
    @Value("${jwt.expiration}")
    private long expiration;
    
    @Value("${jwt.refresh-expiration}")
    private long refreshExpiration;
    
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }
    
    public String generateToken(Long userId, String email, String role) {
        return generateAccessToken(userId, email, role);
    }
    public String generateAccessToken(Long userId, String email, String role) {
        return generateAccessTokenWithBinding(userId, email, role, null, null);
    }
    
    public String generateAccessTokenWithBinding(Long userId, String email, String role, 
                                                  String ipAddress, String userAgent) {
        String deviceFingerprint = generateDeviceFingerprint(ipAddress, userAgent);
        
        return Jwts.builder()
            .subject(userId.toString())
            .claim("email", email)
            .claim("role", role)
            .claim("type", "access")
            .claim("deviceFingerprint", deviceFingerprint)
            .claim("ipAddress", ipAddress)
            .claim("userAgent", userAgent)
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + expiration))
            .signWith(getSigningKey())
            .compact();
    }
    
    public String generateRefreshToken(Long userId, String email) {
        return Jwts.builder()
            .subject(userId.toString())
            .claim("email", email)
            .claim("type", "refresh")
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + refreshExpiration))
            .signWith(getSigningKey())
            .compact();
    }
    
    private String generateDeviceFingerprint(String ipAddress, String userAgent) {
        if (ipAddress == null && userAgent == null) {
            return "default";
        }
        String raw = (ipAddress != null ? ipAddress : "") + "|" + (userAgent != null ? userAgent : "");
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(raw.getBytes());
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            return raw;
        }
    }
    
    public boolean validateDeviceBinding(String token, String currentIp, String currentUserAgent) {
        try {
            Claims claims = validateToken(token);
            
            if (!claims.containsKey("deviceFingerprint")) {
                return true;
            }
            
            String tokenIp = claims.get("ipAddress", String.class);
            String tokenUserAgent = claims.get("userAgent", String.class);
            String tokenFingerprint = claims.get("deviceFingerprint", String.class);
            
            // Skip for localhost
            if ("127.0.0.1".equals(currentIp) || "0:0:0:0:0:0:0:1".equals(currentIp)) {
                return true;
            }
            
            // Check fingerprint
            String currentFingerprint = generateDeviceFingerprint(currentIp, currentUserAgent);
            
            // Allow if fingerprints match
            if (tokenFingerprint != null && tokenFingerprint.equals(currentFingerprint)) {
                return true;
            }
            
            // Fallback: check IP + User-Agent separately
            if (tokenIp != null && !tokenIp.equals(currentIp)) {
                return false;
            }
            
            if (tokenUserAgent != null && !tokenUserAgent.equals(currentUserAgent)) {
                return false;
            }
            
            return true;
            
        } catch (Exception e) {
            return false;
        }
    }
    
    public Claims validateToken(String token) {
        return Jwts.parser()
            .verifyWith(getSigningKey())
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }
    
    public boolean isRefreshToken(String token) {
        try {
            Claims claims = validateToken(token);
            return "refresh".equals(claims.get("type", String.class));
        } catch (Exception e) {
            return false;
        }
    }
    
    public boolean isAccessToken(String token) {
        try {
            Claims claims = validateToken(token);
            return "access".equals(claims.get("type", String.class));
        } catch (Exception e) {
            return false;
        }
    }
    
    // ============================================
    // EXTRACT USER INFO
    // ============================================
    public Long extractUserId(String token) {
        Claims claims = validateToken(token);
        return Long.parseLong(claims.getSubject());
    }
    
    public String extractEmail(String token) {
        Claims claims = validateToken(token);
        return claims.get("email", String.class);
    }
    
    public String extractRole(String token) {
        Claims claims = validateToken(token);
        return claims.get("role", String.class);
    }
}