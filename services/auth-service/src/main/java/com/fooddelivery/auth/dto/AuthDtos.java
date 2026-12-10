package com.fooddelivery.auth.dto;

import jakarta.validation.constraints.*;

public final class AuthDtos {
    private AuthDtos() {}
    public record RegisterRequest(
            @NotBlank @Email String email,
            @NotBlank @Size(min = 8, message = "must be at least 8 characters") String password,
            @NotBlank String fullName,
            String role) {}
    public record RegisterResponse(String userId, String email, String role) {}
    public record LoginRequest(@NotBlank String email, @NotBlank String password) {}
    public record LoginResponse(String token, long expiresIn) {}
    public record MeResponse(String userId, String email, String role) {}
    public record ErrorResponse(String error, String message, String code) {}
}