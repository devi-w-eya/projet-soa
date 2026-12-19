package com.fooddelivery.catalogue_service.model;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "restaurants")
public class Restaurant {
    @Id private UUID restaurantId = UUID.randomUUID();
    @Column(nullable = false) private String name;
    @Column(nullable = false) private String location;
    private Double latitude;
    private Double longitude;
    private UUID ownerId;

    public Restaurant() {}
    public Restaurant(String name, String location) { this.name = name; this.location = location; }
    public Restaurant(UUID restaurantId, String name, String location, Double latitude, Double longitude) {
        this(name, location);
        this.restaurantId = restaurantId;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public UUID getRestaurantId() { return restaurantId; }
    public void setRestaurantId(UUID v) { restaurantId = v; }
    public String getName() { return name; }
    public void setName(String v) { name = v; }
    public String getLocation() { return location; }
    public void setLocation(String v) { location = v; }
    public Double getLatitude() { return latitude; }
    public void setLatitude(Double v) { latitude = v; }
    public Double getLongitude() { return longitude; }
    public void setLongitude(Double v) { longitude = v; }
    public UUID getOwnerId() { return ownerId; }
    public void setOwnerId(UUID v) { ownerId = v; }
}