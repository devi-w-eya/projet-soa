package com.fooddelivery.payment_service.controller;
import com.fooddelivery.payment_service.dto.PaymentRequest;
import com.fooddelivery.payment_service.dto.PaymentResponse;
import com.fooddelivery.payment_service.dto.RefundResponse;
import com.fooddelivery.payment_service.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Tag(name = "Payments", description = "Mock charge and refund tied to an order")
public class PaymentController {

    private final PaymentService service;

    @PostMapping
    @Operation(summary = "Charge an order (mock, always succeeds)")
    public ResponseEntity<PaymentResponse> charge(@Valid @RequestBody PaymentRequest request) {
        PaymentResponse response = service.charge(request);
        return ResponseEntity
                .created(URI.create("/api/v1/payments/" + response.orderId()))
                .body(response);
    }

    @GetMapping("/{orderId}")
    @Operation(summary = "Get the payment of an order")
    public PaymentResponse getByOrderId(@PathVariable UUID orderId) {
        return service.getByOrderId(orderId);
    }

    @PostMapping("/{orderId}/refund")
    @Operation(summary = "Refund the payment of an order")
    public RefundResponse refund(@PathVariable UUID orderId) {
        return service.refund(orderId);
    }
}