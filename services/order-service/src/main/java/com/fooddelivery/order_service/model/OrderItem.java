package com.fooddelivery.order_service.model;

import jakarta.persistence.Embeddable;

import java.util.UUID;

@Embeddable
public class OrderItem {

    private UUID itemId;
    private int quantity;

    protected OrderItem() {
    }

    public OrderItem(UUID itemId, int quantity) {
        this.itemId = itemId;
        this.quantity = quantity;
    }

    public UUID getItemId() { return itemId; }
    public int getQuantity() { return quantity; }
}