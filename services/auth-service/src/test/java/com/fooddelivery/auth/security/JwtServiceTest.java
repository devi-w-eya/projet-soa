package com.fooddelivery.auth.security;

import com.fooddelivery.auth.model.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String SECRET = "test-secret-test-secret-test-secret-123";

    @Test
    void generatedToken_containsSubRoleAndExpiry() {
        JwtService service = new JwtService(SECRET, 86400);
        UUID userId = UUID.randomUUID();

        Claims claims = service.parse(service.generate(userId, Role.CUSTOMER));

        assertEquals(userId.toString(), claims.getSubject());
        assertEquals("CUSTOMER", claims.get("role", String.class));
        assertEquals(86400, (claims.getExpiration().getTime() - claims.getIssuedAt().getTime()) / 1000);
    }

    @Test
    void secretShorterThan32Chars_isRejected() {
        assertThrows(IllegalStateException.class, () -> new JwtService("short", 86400));
    }

    @Test
    void tamperedToken_isRejected() {
        JwtService service = new JwtService(SECRET, 86400);
        String token = service.generate(UUID.randomUUID(), Role.ADMIN);
        assertThrows(JwtException.class, () -> service.parse(token + "x"));
    }

    @Test
    void tokenSignedWithAnotherSecret_isRejected() {
        String token = new JwtService("another-secret-another-secret-12345", 86400)
                .generate(UUID.randomUUID(), Role.CUSTOMER);
        assertThrows(JwtException.class, () -> new JwtService(SECRET, 86400).parse(token));
    }
}