package com.fooddelivery.order_service.model;

public enum OrderStatus {
    PENDING,
    CONFIRMED,
    MATCHED,
    PICKED_UP,
    DELIVERED,
    CANCELLED;
    public boolean canBeSetManuallyFrom(OrderStatus current) {
        return switch (this) {
            case PICKED_UP -> current == MATCHED;
            case DELIVERED -> current == PICKED_UP;
            case CANCELLED -> current != DELIVERED && current != CANCELLED;
            default -> false;
        };
    }
}