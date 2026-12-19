package com.fooddelivery.order_service.controller;

import com.fooddelivery.order_service.client.CatalogueClient;
import com.fooddelivery.order_service.dto.OrderResponse;
import com.fooddelivery.order_service.exception.ApiException;
import com.fooddelivery.order_service.model.OrderStatus;
import com.fooddelivery.order_service.repository.OrderRepository;
import com.fooddelivery.order_service.security.CurrentUser;
import com.fooddelivery.order_service.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
public class RestaurantOrderController {
    private final OrderRepository repository;
    private final OrderService orders;
    private final CatalogueClient catalogue;

    public RestaurantOrderController(OrderRepository repository, OrderService orders, CatalogueClient catalogue) {
        this.repository = repository;
        this.orders = orders;
        this.catalogue = catalogue;
    }

    private void requireOwner(CurrentUser user, UUID restaurantId) {
        if (!user.isAdmin() && !catalogue.isOwner(restaurantId, user.id()))
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "Not your restaurant");
    }

    @GetMapping
    public List<OrderResponse> list(@RequestParam(name = "restaurantId", required = false) UUID restaurantId,
                                    @AuthenticationPrincipal Jwt jwt) {
        CurrentUser user = CurrentUser.from(jwt);
        if (restaurantId != null) requireOwner(user, restaurantId);
        var found = restaurantId == null
                ? repository.findByCustomerIdOrderByCreatedAtDesc(user.id())
                : repository.findByRestaurantIdOrderByCreatedAtDesc(restaurantId);
        return found.stream().map(OrderResponse::from).toList();
    }

    @PostMapping("/{id}/handover")
    public OrderResponse handover(@PathVariable("id") UUID id, @AuthenticationPrincipal Jwt jwt) {
        requireOwner(CurrentUser.from(jwt), orders.get(id).getRestaurantId());
        return OrderResponse.from(orders.updateStatus(id, OrderStatus.PICKED_UP));
    }
}