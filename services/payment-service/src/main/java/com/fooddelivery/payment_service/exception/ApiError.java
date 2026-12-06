package com.fooddelivery.payment_service.exception;

public record ApiError(String error, String message, String code) {
}
