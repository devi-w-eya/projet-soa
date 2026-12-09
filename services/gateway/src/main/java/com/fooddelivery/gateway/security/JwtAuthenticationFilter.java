package com.fooddelivery.gateway.security;

import java.nio.charset.StandardCharsets;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import reactor.core.publisher.Mono;

/**
 * Runs on every request that matches a route. Public routes pass; all others need a valid JWT.
 * On success it forwards the identity to the downstream service as X-User-Id / X-User-Role.
 */
@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    public static final String USER_ID_HEADER = "X-User-Id";
    public static final String USER_ROLE_HEADER = "X-User-Role";

    private final SecretKey key;

    public JwtAuthenticationFilter(@Value("${jwt.secret}") String secret) {
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException("JWT_SECRET must be at least 32 characters");
        }
        this.key = Keys.hmacShaKeyFor(bytes);
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();

        // Security: never trust identity headers sent by the client
        ServerHttpRequest.Builder builder = request.mutate().headers(h -> {
            h.remove(USER_ID_HEADER);
            h.remove(USER_ROLE_HEADER);
        });

        if (isPublic(request)) {
            return chain.filter(exchange.mutate().request(builder.build()).build());
        }

        String header = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith("Bearer ")) {
            return unauthorized(exchange, "Missing bearer token");
        }

        try {
            Claims claims = Jwts.parser().verifyWith(key).build()
                    .parseSignedClaims(header.substring(7)).getPayload();
            String userId = claims.getSubject();
            String role = claims.get("role", String.class);
            if (userId == null || role == null) {
                return unauthorized(exchange, "Invalid token claims");
            }
            ServerHttpRequest authenticated = builder.headers(h -> {
                h.add(USER_ID_HEADER, userId);
                h.add(USER_ROLE_HEADER, role);
            }).build();
            return chain.filter(exchange.mutate().request(authenticated).build());
        } catch (JwtException | IllegalArgumentException e) {
            return unauthorized(exchange, "Invalid or expired token");
        }
    }

    private boolean isPublic(ServerHttpRequest request) {
        String path = request.getURI().getPath();
        HttpMethod method = request.getMethod();

        if (HttpMethod.OPTIONS.equals(method)) {                 // CORS preflight
            return true;
        }
        if (path.startsWith("/actuator/health")) {
            return true;
        }
        if (HttpMethod.POST.equals(method)
                && (path.equals("/api/v1/auth/register") || path.equals("/api/v1/auth/login"))) {
            return true;
        }
        // Browsing restaurants and menus is public; create/update/delete (admin) needs a token
        return HttpMethod.GET.equals(method) && path.startsWith("/api/v1/catalogue/");
    }

    /** 401 with the error shape agreed by the team. */
    private Mono<Void> unauthorized(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        String json = "{\"error\":\"Unauthorized\",\"message\":\"" + message + "\",\"code\":\"UNAUTHORIZED\"}";
        byte[] body = json.getBytes(StandardCharsets.UTF_8);
        return response.writeWith(Mono.just(response.bufferFactory().wrap(body)));
    }

    @Override
    public int getOrder() {
        return -1; // before the routing filter that forwards the request
    }
}
