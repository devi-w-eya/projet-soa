package com.fooddelivery.order_service.dto;

import java.util.UUID;
public record LocationEvent(UUID driverId, double latitude, double longitude, String timestamp) {
}