package com.fooddelivery.payment_service;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test d'integration REST : controleur + validation + securite JWT + JPA (H2 en memoire,
 * configure dans src/test/resources/application.properties).
 */
@SpringBootTest
@AutoConfigureMockMvc
class PaymentApiIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Value("${app.jwt.secret}")
    String secret;

    @Test
    void fullPaymentLifecycle() throws Exception {
        UUID orderId = UUID.randomUUID();
        String body = "{\"orderId\":\"" + orderId + "\",\"amount\":2500,\"method\":\"CARD\"}";

        mvc.perform(post("/api/v1/payments").with(jwt())
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/payments/" + orderId))
                .andExpect(jsonPath("$.status").value("SUCCEEDED"))
                .andExpect(jsonPath("$.orderId").value(orderId.toString()));

        mvc.perform(post("/api/v1/payments").with(jwt())
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("PAYMENT_ALREADY_EXISTS"));

        mvc.perform(get("/api/v1/payments/" + orderId).with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCEEDED"));

        mvc.perform(post("/api/v1/payments/" + orderId + "/refund").with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REFUNDED"));

        mvc.perform(post("/api/v1/payments/" + orderId + "/refund").with(jwt()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("PAYMENT_ALREADY_REFUNDED"));
    }

    @Test
    void negativeAmountIsRejectedWithErrorShape() throws Exception {
        String body = "{\"orderId\":\"" + UUID.randomUUID() + "\",\"amount\":-5,\"method\":\"CARD\"}";

        mvc.perform(post("/api/v1/payments").with(jwt())
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.error").exists())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void unknownPaymentMethodIsRejected() throws Exception {
        String body = "{\"orderId\":\"" + UUID.randomUUID() + "\",\"amount\":100,\"method\":\"PAYPAL\"}";

        mvc.perform(post("/api/v1/payments").with(jwt())
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @Test
    void unknownPaymentIs404() throws Exception {
        mvc.perform(get("/api/v1/payments/" + UUID.randomUUID()).with(jwt()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("PAYMENT_NOT_FOUND"));
    }

    // ---- securite ----

    @Test
    void requestWithoutTokenIs401() throws Exception {
        mvc.perform(get("/api/v1/payments/" + UUID.randomUUID()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    void realHs256TokenSignedWithTheSharedSecretIsAccepted() throws Exception {
        // 404 (et non 401) prouve que le jeton a ete accepte et que la requete est arrivee au controleur
        mvc.perform(get("/api/v1/payments/" + UUID.randomUUID())
                        .header("Authorization", "Bearer " + token(secret)))
                .andExpect(status().isNotFound());
    }

    @Test
    void tokenSignedWithAnotherSecretIsRejected() throws Exception {
        mvc.perform(get("/api/v1/payments/" + UUID.randomUUID())
                        .header("Authorization", "Bearer " + token("another-secret-another-secret-0123456789")))
                .andExpect(status().isUnauthorized());
    }

    private static String token(String signingSecret) throws Exception {
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .subject(UUID.randomUUID().toString())
                .claim("role", "CUSTOMER")
                .issueTime(new Date())
                .expirationTime(new Date(System.currentTimeMillis() + 3_600_000))
                .build();
        SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
        jwt.sign(new MACSigner(signingSecret.getBytes(StandardCharsets.UTF_8)));
        return jwt.serialize();
    }
}