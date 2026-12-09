package com.fooddelivery.order_service.dto;

import com.fooddelivery.order_service.model.CustomerOrder;
import com.fooddelivery.order_service.model.OrderStatus;

import java.time.Instant;
import java.util.UUID;

public record OrderResponse(
        UUID orderId,
        OrderStatus status,
        UUID restaurantId,
        String driverId,
        Integer eta,   // en minutes
        Instant createdAt) {

    public static OrderResponse from(CustomerOrder o) {
        return new OrderResponse(o.getId(), o.getStatus(), o.getRestaurantId(),
                o.getDriverId(), o.getEtaMinutes(), o.getCreatedAt());
    }
}