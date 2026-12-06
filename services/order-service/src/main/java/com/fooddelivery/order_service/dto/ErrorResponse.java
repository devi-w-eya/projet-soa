package com.fooddelivery.order_service.dto;

public record ErrorResponse(String error, String message, String code) {
}