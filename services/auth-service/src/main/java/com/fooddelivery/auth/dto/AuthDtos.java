package com.fooddelivery.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthDtos {
    private AuthDtos() {}

    public record RegisterRequest(
            @NotBlank @Email String email,
            @NotBlank @Size(min = 8, message = "must be at least 8 characters") String password,
            @NotBlank String fullName) {}

    public record RegisterResponse(String userId, String email, String role) {}

    public record LoginRequest(@NotBlank String email, @NotBlank String password) {}

    public record LoginResponse(String token, long expiresIn) {}

    public record MeResponse(String userId, String email, String role) {}

    /** The error shape agreed by the whole team. */
    public record ErrorResponse(String error, String message, String code) {}
}