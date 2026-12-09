package com.fooddelivery.catalogue_service.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;

// Protects only the write (POST/PUT/DELETE) endpoints under /api/v1/catalogue/:
// requires a valid JWT with role=ADMIN. GET endpoints stay public, and
// everything outside /api/v1/catalogue/ (actuator, swagger-ui) is untouched.
@Component
public class AdminAuthFilter extends OncePerRequestFilter {

    private static final String PROTECTED_PREFIX = "/api/v1/catalogue/";

    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    public AdminAuthFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        boolean isWrite = request.getMethod().equals(HttpMethod.POST.name())
                || request.getMethod().equals(HttpMethod.PUT.name())
                || request.getMethod().equals(HttpMethod.DELETE.name());
        boolean isCataloguePath = request.getRequestURI().startsWith(PROTECTED_PREFIX);

        if (!isWrite || !isCataloguePath) {
            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            sendError(response, HttpServletResponse.SC_UNAUTHORIZED, "UNAUTHORIZED", "Missing or malformed Authorization header");
            return;
        }

        String token = authHeader.substring("Bearer ".length());
        try {
            Claims claims = jwtUtil.validateAndGetClaims(token);
            Object role = claims.get("role");
            if (!"ADMIN".equals(role)) {
                sendError(response, HttpServletResponse.SC_FORBIDDEN, "FORBIDDEN", "ADMIN role required");
                return;
            }
        } catch (JwtException e) {
            sendError(response, HttpServletResponse.SC_UNAUTHORIZED, "UNAUTHORIZED", "Invalid or expired token");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private void sendError(HttpServletResponse response, int status, String code, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        Map<String, String> body = Map.of(
                "error", code,
                "message", message,
                "code", code
        );
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}
