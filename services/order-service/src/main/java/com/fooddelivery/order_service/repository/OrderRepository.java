package com.fooddelivery.order_service.repository;

import com.fooddelivery.order_service.model.CustomerOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<CustomerOrder, UUID> {
    List<CustomerOrder> findByCustomerIdOrderByCreatedAtDesc(UUID customerId);
    List<CustomerOrder> findByRestaurantIdOrderByCreatedAtDesc(UUID restaurantId);
}