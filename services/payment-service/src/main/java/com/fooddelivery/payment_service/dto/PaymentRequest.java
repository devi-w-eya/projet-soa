package com.fooddelivery.payment_service.dto;

import com.fooddelivery.payment_service.model.PaymentMethod;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

public record PaymentRequest(
        @NotNull UUID orderId,
        @Positive long amount,
        @NotNull PaymentMethod method
) {}