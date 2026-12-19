package com.fooddelivery.catalogue_service.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.Map;

@Component
public class AdminAuthFilter extends OncePerRequestFilter {
    private static final String PREFIX = "/api/v1/catalogue/";
    private final JwtUtil jwtUtil;
    private final ObjectMapper mapper = new ObjectMapper();

    public AdminAuthFilter(JwtUtil jwtUtil) { this.jwtUtil = jwtUtil; }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String method = request.getMethod();
        String path = request.getRequestURI();
        boolean write = method.equals("POST") || method.equals("PUT") || method.equals("DELETE");
        if (!write || !path.startsWith(PREFIX)) {
            chain.doFilter(request, response);
            return;
        }
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            sendError(response, 401, "UNAUTHORIZED", "Missing or malformed Authorization header");
            return;
        }
        try {
            Claims claims = jwtUtil.validateAndGetClaims(header.substring(7));
            String role = String.valueOf(claims.get("role"));
            boolean owner = "RESTAURANT".equals(role)
                    && (path.endsWith("/claim") || path.startsWith(PREFIX + "menu-items"));
            if (!"ADMIN".equals(role) && !owner) {
                sendError(response, 403, "FORBIDDEN", "Access denied");
                return;
            }
            request.setAttribute("userId", claims.getSubject());
            request.setAttribute("role", role);
        } catch (JwtException e) {
            sendError(response, 401, "UNAUTHORIZED", "Invalid or expired token");
            return;
        }
        chain.doFilter(request, response);
    }

    private void sendError(HttpServletResponse response, int status, String code, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.getWriter().write(mapper.writeValueAsString(Map.of("error", code, "message", message, "code", code)));
    }
}