package com.fooddelivery.order_service.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record OrderItemDto(@NotNull UUID itemId, @Min(1) int quantity) {
}
