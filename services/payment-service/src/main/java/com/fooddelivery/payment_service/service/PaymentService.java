package com.fooddelivery.payment_service.service;

import com.fooddelivery.payment_service.dto.PaymentRequest;
import com.fooddelivery.payment_service.dto.PaymentResponse;
import com.fooddelivery.payment_service.dto.RefundResponse;
import com.fooddelivery.payment_service.exception.ApiException;
import com.fooddelivery.payment_service.model.Payment;
import com.fooddelivery.payment_service.model.PaymentStatus;
import com.fooddelivery.payment_service.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentRepository repository;
    @Transactional
    public PaymentResponse charge(PaymentRequest request) {
        if (repository.existsByOrderId(request.orderId())) {
            throw alreadyExists(request.orderId());
        }

        Payment payment = new Payment();
        payment.setOrderId(request.orderId());
        payment.setAmountCents(request.amount());
        payment.setMethod(request.method());
        payment.setStatus(PaymentStatus.SUCCEEDED);

        try {
            payment = repository.saveAndFlush(payment);
        } catch (DataIntegrityViolationException e) {
            throw alreadyExists(request.orderId());
        }

        log.info("Payment {} succeeded for order {} ({} cents)",
                payment.getId(), payment.getOrderId(), payment.getAmountCents());
        return toResponse(payment);
    }

    @Transactional(readOnly = true)
    public PaymentResponse getByOrderId(UUID orderId) {
        return toResponse(findOrThrow(orderId));
    }

    @Transactional
    public RefundResponse refund(UUID orderId) {
        Payment payment = findOrThrow(orderId);

        if (payment.getStatus() == PaymentStatus.REFUNDED) {
            throw new ApiException(HttpStatus.CONFLICT, "PAYMENT_ALREADY_REFUNDED",
                    "Payment for order " + orderId + " is already refunded");
        }

        payment.setStatus(PaymentStatus.REFUNDED);
        repository.save(payment);

        log.info("Payment {} refunded for order {}", payment.getId(), orderId);
        return new RefundResponse(payment.getId(), payment.getStatus());
    }

    private Payment findOrThrow(UUID orderId) {
        return repository.findByOrderId(orderId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PAYMENT_NOT_FOUND",
                        "No payment found for order " + orderId));
    }

    private ApiException alreadyExists(UUID orderId) {
        return new ApiException(HttpStatus.CONFLICT, "PAYMENT_ALREADY_EXISTS",
                "A payment already exists for order " + orderId);
    }

    private PaymentResponse toResponse(Payment p) {
        return new PaymentResponse(p.getId(), p.getOrderId(), p.getStatus());
    }
}