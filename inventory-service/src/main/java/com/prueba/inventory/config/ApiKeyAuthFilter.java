package com.prueba.inventory.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@Slf4j
public class ApiKeyAuthFilter extends OncePerRequestFilter {
    
    @Value("${app.api-key}")
    private String validApiKey;
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                  HttpServletResponse response, 
                                  FilterChain filterChain) throws ServletException, IOException {
        
        String requestURI = request.getRequestURI();
        
        // Skip API key validation for permitted paths
        if (requestURI.startsWith("/swagger-ui") || 
            requestURI.startsWith("/api-docs") || 
            requestURI.equals("/swagger-ui.html") ||
            requestURI.startsWith("/actuator/health")) {
            filterChain.doFilter(request, response);
            return;
        }
        
        String apiKey = request.getHeader("X-API-Key");
        
        if (apiKey == null || apiKey.isEmpty()) {
            log.warn("Missing API key in request to: {}", requestURI);
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setContentType("application/json");
            response.getWriter().write("{\"error\": \"Missing API key\"}");
            return;
        }
        
        if (!validApiKey.equals(apiKey)) {
            log.warn("Invalid API key in request to: {}", requestURI);
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setContentType("application/json");
            response.getWriter().write("{\"error\": \"Invalid API key\"}");
            return;
        }
        
        log.debug("Valid API key provided for request to: {}", requestURI);
        filterChain.doFilter(request, response);
    }
}
