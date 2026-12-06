package com.fooddelivery.order_service.repository;

import com.fooddelivery.order_service.model.CustomerOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface OrderRepository extends JpaRepository<CustomerOrder, UUID> {
}