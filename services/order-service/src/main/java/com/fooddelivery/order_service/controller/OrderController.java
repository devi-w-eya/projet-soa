package com.fooddelivery.order_service.controller;

import com.fooddelivery.order_service.dto.CreateOrderRequest;
import com.fooddelivery.order_service.dto.OrderResponse;
import com.fooddelivery.order_service.dto.StatusUpdateRequest;
import com.fooddelivery.order_service.exception.ApiException;
import com.fooddelivery.order_service.model.CustomerOrder;
import com.fooddelivery.order_service.model.OrderStatus;
import com.fooddelivery.order_service.security.CurrentUser;
import com.fooddelivery.order_service.service.OrderService;
import com.fooddelivery.order_service.service.TrackingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
@Tag(name = "Orders", description = "Order orchestration (SOAP POS + gRPC matching)")
public class OrderController {

    private final OrderService orders;
    private final TrackingService tracking;

    public OrderController(OrderService orders, TrackingService tracking) {
        this.orders = orders;
        this.tracking = tracking;
    }

    @PostMapping
    @Operation(summary = "Create an order: PENDING -> CONFIRMED (SOAP) -> MATCHED (gRPC), or CANCELLED with a mapped error")
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest request,
                                                @AuthenticationPrincipal Jwt jwt) {
        CurrentUser.from(jwt).requireSelfOrAdmin(request.customerId());
        OrderResponse body = OrderResponse.from(orders.create(request));
        return ResponseEntity.created(URI.create("/api/v1/orders/" + body.orderId())).body(body);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get order status (owner or ADMIN)")
    public OrderResponse get(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        CustomerOrder order = orders.get(id);
        CurrentUser.from(jwt).requireSelfOrAdmin(order.getCustomerId());
        return OrderResponse.from(order);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update status. ADMIN (stand-in for the driver app): PICKED_UP, DELIVERED, CANCELLED. Owner: CANCELLED only")
    public OrderResponse updateStatus(@PathVariable UUID id, @Valid @RequestBody StatusUpdateRequest request,
                                      @AuthenticationPrincipal Jwt jwt) {
        CurrentUser user = CurrentUser.from(jwt);
        user.requireSelfOrAdmin(orders.get(id).getCustomerId());
        if (!user.isAdmin() && request.status() != OrderStatus.CANCELLED) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN",
                    "Only an admin can set the status " + request.status());
        }
        return OrderResponse.from(orders.updateStatus(id, request.status()));
    }

    @GetMapping(value = "/{id}/tracking", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "Live driver location as Server-Sent Events (relays the internal gRPC stream)")
    public SseEmitter track(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        CurrentUser.from(jwt).requireSelfOrAdmin(orders.get(id).getCustomerId());
        return tracking.track(id);
    }
}