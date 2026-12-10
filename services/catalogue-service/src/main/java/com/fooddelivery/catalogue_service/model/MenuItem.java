package com.fooddelivery.catalogue_service.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "menu_items")
public class MenuItem {

    @Id
    private UUID itemId = UUID.randomUUID();

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private long priceCents;

    @Column(nullable = false)
    private UUID restaurantId;

    public MenuItem() {
    }

    public MenuItem(String name, long priceCents, UUID restaurantId) {
        this.name = name;
        this.priceCents = priceCents;
        this.restaurantId = restaurantId;
    }

    public MenuItem(UUID itemId, String name, long priceCents, UUID restaurantId) {
        this(name, priceCents, restaurantId);
        this.itemId = itemId;
    }

    public UUID getItemId() { return itemId; }
    public void setItemId(UUID itemId) { this.itemId = itemId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public long getPriceCents() { return priceCents; }
    public void setPriceCents(long priceCents) { this.priceCents = priceCents; }
    public UUID getRestaurantId() { return restaurantId; }
    public void setRestaurantId(UUID restaurantId) { this.restaurantId = restaurantId; }
}