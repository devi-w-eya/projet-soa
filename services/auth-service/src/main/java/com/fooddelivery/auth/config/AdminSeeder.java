package com.fooddelivery.auth.config;

import com.fooddelivery.auth.model.Role;
import com.fooddelivery.auth.model.User;
import com.fooddelivery.auth.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Creates one ADMIN user at startup if ADMIN_EMAIL and ADMIN_PASSWORD are set. */
@Component
public class AdminSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminSeeder.class);

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final String email;
    private final String password;

    public AdminSeeder(UserRepository users, PasswordEncoder encoder,
                       @Value("${admin.email:}") String email,
                       @Value("${admin.password:}") String password) {
        this.users = users;
        this.encoder = encoder;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(String... args) {
        if (email.isBlank() || password.isBlank()) {
            return;
        }
        String normalized = email.trim().toLowerCase();
        if (!users.existsByEmail(normalized)) {
            users.save(new User(normalized, encoder.encode(password), "Platform Admin", Role.ADMIN));
            log.info("Seeded ADMIN user {}", normalized);
        }
    }
}