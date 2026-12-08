package com.fooddelivery.payment_service.service;

import com.fooddelivery.payment_service.dto.PaymentRequest;
import com.fooddelivery.payment_service.dto.PaymentResponse;
import com.fooddelivery.payment_service.dto.RefundResponse;
import com.fooddelivery.payment_service.exception.ApiException;
import com.fooddelivery.payment_service.model.Payment;
import com.fooddelivery.payment_service.model.PaymentMethod;
import com.fooddelivery.payment_service.model.PaymentStatus;
import com.fooddelivery.payment_service.repository.PaymentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Tests unitaires de la logique metier (le repository est simule). */
@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    PaymentRepository repository;

    @InjectMocks
    PaymentService service;

    @Test
    void chargeSucceedsForANewOrder() {
        UUID orderId = UUID.randomUUID();
        when(repository.existsByOrderId(orderId)).thenReturn(false);
        when(repository.saveAndFlush(any(Payment.class))).thenAnswer(inv -> {
            Payment p = inv.getArgument(0);
            p.setId(UUID.randomUUID()); // la base genere l'id
            return p;
        });

        PaymentResponse response = service.charge(new PaymentRequest(orderId, 2500, PaymentMethod.CARD));

        assertEquals(PaymentStatus.SUCCEEDED, response.status());
        assertEquals(orderId, response.orderId());
        assertNotNull(response.paymentId());

        ArgumentCaptor<Payment> saved = ArgumentCaptor.forClass(Payment.class);
        verify(repository).saveAndFlush(saved.capture());
        assertEquals(2500, saved.getValue().getAmountCents());
        assertEquals(PaymentMethod.CARD, saved.getValue().getMethod());
    }

    @Test
    void chargingTheSameOrderTwiceIsAConflict() {
        UUID orderId = UUID.randomUUID();
        when(repository.existsByOrderId(orderId)).thenReturn(true);

        ApiException ex = assertThrows(ApiException.class,
                () -> service.charge(new PaymentRequest(orderId, 1000, PaymentMethod.CARD)));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        assertEquals("PAYMENT_ALREADY_EXISTS", ex.getCode());
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void concurrentDuplicateIsAlsoAConflict() {
        UUID orderId = UUID.randomUUID();
        when(repository.existsByOrderId(orderId)).thenReturn(false);
        when(repository.saveAndFlush(any(Payment.class))).thenThrow(new DataIntegrityViolationException("unique order_id"));

        ApiException ex = assertThrows(ApiException.class,
                () -> service.charge(new PaymentRequest(orderId, 1000, PaymentMethod.CARD)));

        assertEquals("PAYMENT_ALREADY_EXISTS", ex.getCode());
    }

    @Test
    void refundMarksThePaymentAsRefunded() {
        UUID orderId = UUID.randomUUID();
        Payment existing = payment(orderId, PaymentStatus.SUCCEEDED);
        when(repository.findByOrderId(orderId)).thenReturn(Optional.of(existing));

        RefundResponse response = service.refund(orderId);

        assertEquals(PaymentStatus.REFUNDED, response.status());
        assertEquals(existing.getId(), response.paymentId());
        verify(repository).save(existing);
    }

    @Test
    void refundingTwiceIsAConflict() {
        UUID orderId = UUID.randomUUID();
        when(repository.findByOrderId(orderId)).thenReturn(Optional.of(payment(orderId, PaymentStatus.REFUNDED)));

        ApiException ex = assertThrows(ApiException.class, () -> service.refund(orderId));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        assertEquals("PAYMENT_ALREADY_REFUNDED", ex.getCode());
        verify(repository, never()).save(any());
    }

    @Test
    void unknownOrderIsNotFound() {
        UUID orderId = UUID.randomUUID();
        when(repository.findByOrderId(orderId)).thenReturn(Optional.empty());

        ApiException ex = assertThrows(ApiException.class, () -> service.getByOrderId(orderId));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
        assertEquals("PAYMENT_NOT_FOUND", ex.getCode());
    }

    private Payment payment(UUID orderId, PaymentStatus status) {
        Payment p = new Payment();
        p.setId(UUID.randomUUID());
        p.setOrderId(orderId);
        p.setAmountCents(1000);
        p.setMethod(PaymentMethod.CARD);
        p.setStatus(status);
        return p;
    }
}