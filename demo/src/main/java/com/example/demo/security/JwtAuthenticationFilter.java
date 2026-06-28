package com.example.demo.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.Arrays;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                    HttpServletResponse response, 
                                    FilterChain filterChain) throws ServletException, IOException {
        
        String path = request.getRequestURI();
        
        // Skip auth for login/register/refresh
        if (path.contains("/api/auth/login") || 
            path.contains("/api/auth/register") ||
            path.contains("/api/auth/refresh") ||
            path.contains("/api/auth/logout")) {
            filterChain.doFilter(request, response);
            return;
        }
        
        // Get token from cookie
        String token = null;
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            token = Arrays.stream(cookies)
                    .filter(cookie -> "accessToken".equals(cookie.getName()))
                    .map(Cookie::getValue)
                    .findFirst()
                    .orElse(null);
        }
        
        if (token == null) {
            filterChain.doFilter(request, response);
            return;
        }
        
        try {
            // Validate token
            Claims claims = jwtUtil.validateToken(token);
            
            // Check if it's an access token (not refresh)
            if (!"access".equals(claims.get("type", String.class))) {
                filterChain.doFilter(request, response);
                return;
            }
            
            // NEW: Validate device binding
            String currentIp = getClientIp(request);
            String currentUserAgent = request.getHeader("User-Agent");
            
            if (!jwtUtil.validateDeviceBinding(token, currentIp, currentUserAgent)) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("{\"error\":\"Device mismatch - please login again\"}");
                return;
            }
            
            // Set user on request
            request.setAttribute("userId", Long.parseLong(claims.getSubject()));
            request.setAttribute("userEmail", claims.get("email", String.class));
            request.setAttribute("userRole", claims.get("role", String.class));
            
            filterChain.doFilter(request, response);
            
        } catch (Exception e) {
            // Invalid token - let controller handle
            filterChain.doFilter(request, response);
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // For multiple IPs (X-Forwarded-For), take the first
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}