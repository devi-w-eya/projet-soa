package com.fooddelivery.order_service.dto;

public record LocationEvent(String driverId, double latitude, double longitude, String timestamp) {
}