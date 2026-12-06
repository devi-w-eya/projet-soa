package com.fooddelivery.order_service.dto;

import com.fooddelivery.order_service.model.CustomerOrder;
import com.fooddelivery.order_service.model.OrderStatus;

import java.time.Instant;
import java.util.UUID;

public record OrderResponse(
        UUID orderId,
        OrderStatus status,
        UUID restaurantId,
        UUID driverId,
        Integer eta,
        Instant createdAt) {

    public static OrderResponse from(CustomerOrder o) {
        return new OrderResponse(o.getId(), o.getStatus(), o.getRestaurantId(),
                o.getDriverId(), o.getEtaSeconds(), o.getCreatedAt());
    }
}