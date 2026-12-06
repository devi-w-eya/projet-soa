package com.fooddelivery.order_service.service;

import com.fooddelivery.order_service.client.CatalogueClient;
import com.fooddelivery.order_service.client.MatchingClient;
import com.fooddelivery.order_service.client.NotificationClient;
import com.fooddelivery.order_service.client.PosSoapClient;
import com.fooddelivery.order_service.dto.CreateOrderRequest;
import com.fooddelivery.order_service.dto.LocationDto;
import com.fooddelivery.order_service.exception.ApiException;
import com.fooddelivery.order_service.model.CustomerOrder;
import com.fooddelivery.order_service.model.OrderItem;
import com.fooddelivery.order_service.model.OrderStatus;
import com.fooddelivery.order_service.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository repository;
    private final PosSoapClient pos;
    private final MatchingClient matching;
    private final NotificationClient notifications;
    private final CatalogueClient catalogue;

    public OrderService(OrderRepository repository, PosSoapClient pos, MatchingClient matching,
                        NotificationClient notifications, CatalogueClient catalogue) {
        this.repository = repository;
        this.pos = pos;
        this.matching = matching;
        this.notifications = notifications;
        this.catalogue = catalogue;
    }

    public CustomerOrder create(CreateOrderRequest req) {
        List<OrderItem> items = req.items().stream().map(i -> new OrderItem(i.itemId(), i.quantity())).toList();
        CustomerOrder order = repository.save(new CustomerOrder(req.customerId(), req.restaurantId(), items,
                req.deliveryLocation().latitude(), req.deliveryLocation().longitude()));
        notifications.notifyStatus(order, "Your order has been received.");

        try {
            pos.checkStock(order.getRestaurantId(), items);
            pos.pushOrderToKitchen(order.getId(), order.getRestaurantId(), items);
        } catch (RuntimeException e) {
            cancel(order, "Your order was cancelled: the restaurant could not accept it.");
            throw e;
        }
        transition(order, OrderStatus.CONFIRMED, "Your order has been confirmed by the restaurant.");

        try {
            LocationDto restaurantLocation = catalogue.restaurantLocation(order.getRestaurantId());
            MatchingClient.MatchResult match = matching.matchDriver(order.getId(), restaurantLocation, req.deliveryLocation());
            order.assignDriver(match.driverId(), match.etaSeconds());
        } catch (RuntimeException e) {
            cancel(order, "Your order was cancelled: no driver could be assigned.");
            throw e;
        }
        transition(order, OrderStatus.MATCHED, "A driver has been assigned to your order.");
        return order;
    }

    public CustomerOrder get(UUID id) {
        return repository.findById(id).orElseThrow(() ->
                new ApiException(HttpStatus.NOT_FOUND, "ORDER_NOT_FOUND", "Order " + id + " not found"));
    }

    public CustomerOrder updateStatus(UUID id, OrderStatus target) {
        CustomerOrder order = get(id);
        if (!target.canBeSetManuallyFrom(order.getStatus())) {
            throw new ApiException(HttpStatus.CONFLICT, "INVALID_STATUS_TRANSITION",
                    "Cannot move order from " + order.getStatus() + " to " + target);
        }
        transition(order, target, "Your order is now " + target + ".");
        return order;
    }

    private void transition(CustomerOrder order, OrderStatus target, String message) {
        order.setStatus(target);
        repository.save(order);
        log.info("Order {} -> {}", order.getId(), target);
        notifications.notifyStatus(order, message);
    }

    private void cancel(CustomerOrder order, String message) {
        try {
            transition(order, OrderStatus.CANCELLED, message);
        } catch (RuntimeException e) {
            log.error("Could not persist CANCELLED for order {}", order.getId(), e);
        }
    }
}