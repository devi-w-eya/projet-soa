package com.fooddelivery.soap.adapter;

import java.util.List;

public final class PosDtos {
    private PosDtos() {}

    public record ItemLine(String itemId, int quantity) {}
    public record MenuItemDto(String itemId, String name, long priceCents) {}
    public record MenuDto(String restaurantId, String restaurantName, List<MenuItemDto> items) {}
    public record StockCheckRequest(String restaurantId, List<ItemLine> items) {}
    public record StockCheckResponse(boolean available) {}
    public record KitchenOrderRequest(String orderId, String restaurantId, List<ItemLine> items) {}
    public record KitchenOrderResponse(boolean accepted, int estimatedPrepMinutes) {}
    /** Same shape as every REST error in the project. */
    public record ApiError(String error, String message, String code) {}
}