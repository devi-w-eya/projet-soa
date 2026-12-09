package com.fooddelivery.order_service.dto;

import com.fooddelivery.order_service.model.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record StatusUpdateRequest(@NotNull OrderStatus status) {
}