package com.fooddelivery.payment_service.dto;

import com.fooddelivery.payment_service.model.PaymentStatus;

import java.util.UUID;

public record RefundResponse(UUID paymentId, PaymentStatus status) {}