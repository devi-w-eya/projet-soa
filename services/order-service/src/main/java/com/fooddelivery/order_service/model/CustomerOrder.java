package com.fooddelivery.order_service.model;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "orders")
public class CustomerOrder {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID customerId;

    @Column(nullable = false)
    private UUID restaurantId;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "order_items", joinColumns = @JoinColumn(name = "order_id"))
    private List<OrderItem> items = new ArrayList<>();

    private double deliveryLatitude;
    private double deliveryLongitude;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderStatus status;

    // identifiant renvoye par Matching (texte libre, ex. "driver-1") : ce n'est PAS un UUID
    @Column(length = 64)
    private String driverId;

    // estimation d'arrivee en MINUTES (unite du service Matching)
    private Integer etaMinutes;

    @Column(nullable = false)
    private Instant createdAt;

    private Instant updatedAt;

    protected CustomerOrder() {
    }

    public CustomerOrder(UUID customerId, UUID restaurantId, List<OrderItem> items,
                         double deliveryLatitude, double deliveryLongitude) {
        this.id = UUID.randomUUID(); // Order genere orderId (contrat partage)
        this.customerId = customerId;
        this.restaurantId = restaurantId;
        this.items = new ArrayList<>(items);
        this.deliveryLatitude = deliveryLatitude;
        this.deliveryLongitude = deliveryLongitude;
        this.status = OrderStatus.PENDING;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
        this.updatedAt = Instant.now();
    }

    public void assignDriver(String driverId, int etaMinutes) {
        this.driverId = driverId;
        this.etaMinutes = etaMinutes;
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getCustomerId() { return customerId; }
    public UUID getRestaurantId() { return restaurantId; }
    public List<OrderItem> getItems() { return items; }
    public double getDeliveryLatitude() { return deliveryLatitude; }
    public double getDeliveryLongitude() { return deliveryLongitude; }
    public OrderStatus getStatus() { return status; }
    public String getDriverId() { return driverId; }
    public Integer getEtaMinutes() { return etaMinutes; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}