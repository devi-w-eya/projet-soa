package com.fooddelivery.gateway.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.http.server.reactive.MockServerHttpResponse;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class JwtAuthenticationFilterTest {

    private static final String SECRET = "test-secret-test-secret-test-secret-123";

    private final JwtAuthenticationFilter filter = new JwtAuthenticationFilter(SECRET);
    private final AtomicReference<ServerWebExchange> forwarded = new AtomicReference<>();
    private final GatewayFilterChain chain = ex -> {
        forwarded.set(ex);
        return Mono.empty();
    };

    private String token(String secret, String userId, String role, long ttlMillis) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .subject(userId)
                .claim("role", role)
                .issuedAt(new Date(now - 60_000))
                .expiration(new Date(now + ttlMillis))
                .signWith(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)), Jwts.SIG.HS256)
                .compact();
    }

    private MockServerWebExchange exchange(HttpMethod method, String path, String bearer) {
        MockServerHttpRequest.BodyBuilder builder = MockServerHttpRequest.method(method, path);
        if (bearer != null) {
            builder.header("Authorization", "Bearer " + bearer);
        }
        // a client trying to fake its identity
        builder.header(JwtAuthenticationFilter.USER_ID_HEADER, "hacker");
        return MockServerWebExchange.from(builder.build());
    }

    @Test
    void protectedRoute_withoutToken_returns401_andDoesNotForward() {
        MockServerWebExchange ex = exchange(HttpMethod.GET, "/api/v1/orders/123", null);

        filter.filter(ex, chain).block();

        assertThat(ex.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(forwarded.get()).isNull();
        assertThat(((MockServerHttpResponse) ex.getResponse()).getBodyAsString().block())
                .contains("\"code\":\"UNAUTHORIZED\"");
    }

    @Test
    void protectedRoute_withValidToken_forwardsWithIdentityHeaders() {
        String jwt = token(SECRET, "user-42", "CUSTOMER", 60_000);
        MockServerWebExchange ex = exchange(HttpMethod.GET, "/api/v1/orders/123", jwt);

        filter.filter(ex, chain).block();

        assertThat(forwarded.get()).isNotNull();
        var headers = forwarded.get().getRequest().getHeaders();
        assertThat(headers.getFirst("X-User-Id")).isEqualTo("user-42");   // not "hacker"
        assertThat(headers.getFirst("X-User-Role")).isEqualTo("CUSTOMER");
    }

    @Test
    void expiredToken_returns401() {
        String jwt = token(SECRET, "user-42", "CUSTOMER", -30_000);
        MockServerWebExchange ex = exchange(HttpMethod.GET, "/api/v1/orders/123", jwt);

        filter.filter(ex, chain).block();

        assertThat(ex.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(forwarded.get()).isNull();
    }

    @Test
    void tokenSignedWithAnotherSecret_returns401() {
        String jwt = token("another-secret-another-secret-12345", "user-42", "ADMIN", 60_000);
        MockServerWebExchange ex = exchange(HttpMethod.GET, "/api/v1/payments/1", jwt);

        filter.filter(ex, chain).block();

        assertThat(ex.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void login_isPublic_andSpoofedHeaderIsRemoved() {
        MockServerWebExchange ex = exchange(HttpMethod.POST, "/api/v1/auth/login", null);

        filter.filter(ex, chain).block();

        assertThat(forwarded.get()).isNotNull();
        assertThat(forwarded.get().getRequest().getHeaders().getFirst("X-User-Id")).isNull();
    }

    @Test
    void catalogueRead_isPublic_butCatalogueWrite_needsToken() {
        MockServerWebExchange read = exchange(HttpMethod.GET, "/api/v1/catalogue/restaurants", null);
        filter.filter(read, chain).block();
        assertThat(forwarded.get()).isNotNull();

        forwarded.set(null);
        MockServerWebExchange write = exchange(HttpMethod.POST, "/api/v1/catalogue/restaurants", null);
        filter.filter(write, chain).block();
        assertThat(write.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(forwarded.get()).isNull();
    }

    @Test
    void secretShorterThan32Chars_isRejected() {
        org.junit.jupiter.api.Assertions.assertThrows(IllegalStateException.class,
                () -> new JwtAuthenticationFilter("short"));
    }
}
