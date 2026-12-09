package com.fooddelivery.payment_service.dto;

import com.fooddelivery.payment_service.model.PaymentStatus;

import java.util.UUID;

public record PaymentResponse(UUID paymentId, UUID orderId, PaymentStatus status) {}