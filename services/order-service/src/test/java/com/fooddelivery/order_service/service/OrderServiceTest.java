package com.fooddelivery.order_service.service;

import com.fooddelivery.order_service.client.CatalogueClient;
import com.fooddelivery.order_service.client.MatchingClient;
import com.fooddelivery.order_service.client.NotificationClient;
import com.fooddelivery.order_service.client.PosSoapClient;
import com.fooddelivery.order_service.dto.CreateOrderRequest;
import com.fooddelivery.order_service.dto.LocationDto;
import com.fooddelivery.order_service.dto.OrderItemDto;
import com.fooddelivery.order_service.exception.ApiException;
import com.fooddelivery.order_service.model.CustomerOrder;
import com.fooddelivery.order_service.model.OrderStatus;
import com.fooddelivery.order_service.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock OrderRepository repository;
    @Mock PosSoapClient pos;
    @Mock MatchingClient matching;
    @Mock NotificationClient notifications;
    @Mock CatalogueClient catalogue;

    OrderService service;
    CreateOrderRequest request;

    @BeforeEach
    void setUp() {
        service = new OrderService(repository, pos, matching, notifications, catalogue);
        request = new CreateOrderRequest(UUID.randomUUID(), UUID.randomUUID(),
                List.of(new OrderItemDto(UUID.randomUUID(), 2)), new LocationDto(35.78, 10.83));
        lenient().when(repository.save(any(CustomerOrder.class))).thenAnswer(i -> i.getArgument(0));
        lenient().when(catalogue.restaurantLocation(any())).thenReturn(new LocationDto(35.7, 10.8));
    }

    @Test
    void happyPathEndsMatchedWithDriverAndEta() {
        UUID driver = UUID.randomUUID();
        when(matching.matchDriver(any(), any(), any())).thenReturn(new MatchingClient.MatchResult(driver, 600));

        CustomerOrder order = service.create(request);

        assertEquals(OrderStatus.MATCHED, order.getStatus());
        assertEquals(driver, order.getDriverId());
        assertEquals(600, order.getEtaSeconds());
        verify(pos).checkStock(any(), any());
        verify(pos).pushOrderToKitchen(any(), any(), any());
        verify(notifications, times(3)).notifyStatus(any(), anyString()); // PENDING, CONFIRMED, MATCHED
    }

    @Test
    void stockFaultCancelsOrderAndSkipsMatching() {
        doThrow(new ApiException(HttpStatus.CONFLICT, "STOCK_UNAVAILABLE", "out of stock"))
                .when(pos).checkStock(any(), any());

        ApiException ex = assertThrows(ApiException.class, () -> service.create(request));

        assertEquals("STOCK_UNAVAILABLE", ex.getCode());
        verifyNoInteractions(matching);
        ArgumentCaptor<CustomerOrder> saved = ArgumentCaptor.forClass(CustomerOrder.class);
        verify(repository, atLeastOnce()).save(saved.capture());
        assertEquals(OrderStatus.CANCELLED, saved.getValue().getStatus());
    }

    @Test
    void noDriverCancelsConfirmedOrder() {
        when(matching.matchDriver(any(), any(), any()))
                .thenThrow(new ApiException(HttpStatus.CONFLICT, "NO_DRIVER_AVAILABLE", "none"));

        ApiException ex = assertThrows(ApiException.class, () -> service.create(request));

        assertEquals("NO_DRIVER_AVAILABLE", ex.getCode());
        ArgumentCaptor<CustomerOrder> saved = ArgumentCaptor.forClass(CustomerOrder.class);
        verify(repository, atLeastOnce()).save(saved.capture());
        assertEquals(OrderStatus.CANCELLED, saved.getValue().getStatus());
    }

    @Test
    void validManualTransitionsFollowTheStateMachine() {
        CustomerOrder order = orderIn(OrderStatus.MATCHED);
        when(repository.findById(order.getId())).thenReturn(Optional.of(order));

        assertEquals(OrderStatus.PICKED_UP, service.updateStatus(order.getId(), OrderStatus.PICKED_UP).getStatus());
        assertEquals(OrderStatus.DELIVERED, service.updateStatus(order.getId(), OrderStatus.DELIVERED).getStatus());
    }

    @Test
    void invalidTransitionIsConflict() {
        CustomerOrder order = orderIn(OrderStatus.MATCHED);
        when(repository.findById(order.getId())).thenReturn(Optional.of(order));

        ApiException ex = assertThrows(ApiException.class, () -> service.updateStatus(order.getId(), OrderStatus.DELIVERED));
        assertEquals("INVALID_STATUS_TRANSITION", ex.getCode());
    }

    @Test
    void cannotCancelADeliveredOrder() {
        CustomerOrder order = orderIn(OrderStatus.DELIVERED);
        when(repository.findById(order.getId())).thenReturn(Optional.of(order));

        assertThrows(ApiException.class, () -> service.updateStatus(order.getId(), OrderStatus.CANCELLED));
    }

    @Test
    void unknownOrderIs404() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        ApiException ex = assertThrows(ApiException.class, () -> service.get(id));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }

    private CustomerOrder orderIn(OrderStatus status) {
        CustomerOrder o = new CustomerOrder(UUID.randomUUID(), UUID.randomUUID(), List.of(), 0, 0);
        o.setStatus(status);
        return o;
    }
}