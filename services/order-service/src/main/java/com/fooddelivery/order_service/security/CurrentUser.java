package com.fooddelivery.order_service.security;

import com.fooddelivery.order_service.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.UUID;

/** Identite de l'appelant, lue dans le JWT (sub = userId, role = CUSTOMER | ADMIN). */
public record CurrentUser(UUID id, String role) {

    public static CurrentUser from(Jwt jwt) {
        try {
            return new CurrentUser(UUID.fromString(jwt.getSubject()), jwt.getClaimAsString("role"));
        } catch (RuntimeException e) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "Invalid token subject");
        }
    }

    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }

    /** Un client ne peut agir que sur ses propres commandes ; un ADMIN sur toutes. */
    public void requireSelfOrAdmin(UUID customerId) {
        if (!isAdmin() && !id.equals(customerId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "You can only access your own orders");
        }
    }
}