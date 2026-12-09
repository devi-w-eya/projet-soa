package com.fooddelivery.auth.service;

import com.fooddelivery.auth.dto.AuthDtos.*;
import com.fooddelivery.auth.exception.ApiException;
import com.fooddelivery.auth.model.Role;
import com.fooddelivery.auth.model.User;
import com.fooddelivery.auth.repository.UserRepository;
import com.fooddelivery.auth.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwt) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    public RegisterResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (users.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "EMAIL_ALREADY_EXISTS", "This email is already registered");
        }
        // Self-registration always gives CUSTOMER. ADMIN is seeded, never self-service.
        User saved = users.save(new User(email, encoder.encode(request.password()),
                request.fullName().trim(), Role.CUSTOMER));
        return new RegisterResponse(saved.getId().toString(), saved.getEmail(), saved.getRole().name());
    }

    public LoginResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();
        // Same error for unknown email and wrong password: do not reveal which emails exist
        User user = users.findByEmail(email)
                .filter(u -> encoder.matches(request.password(), u.getPasswordHash()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED,
                        "INVALID_CREDENTIALS", "Invalid email or password"));
        return new LoginResponse(jwt.generate(user.getId(), user.getRole()), jwt.getExpirationSeconds());
    }

    public MeResponse me(String userId) {
        User user = users.findById(UUID.fromString(userId))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "User no longer exists"));
        return new MeResponse(user.getId().toString(), user.getEmail(), user.getRole().name());
    }
}