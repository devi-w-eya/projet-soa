package com.fooddelivery.order_service.service;

import com.fooddelivery.order_service.client.MatchingClient;
import com.fooddelivery.order_service.dto.LocationEvent;
import com.fooddelivery.order_service.exception.ApiException;
import com.fooddelivery.order_service.model.CustomerOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class TrackingService {

    private static final Logger log = LoggerFactory.getLogger(TrackingService.class);

    private final OrderService orders;
    private final MatchingClient matching;

    public TrackingService(OrderService orders, MatchingClient matching) {
        this.orders = orders;
        this.matching = matching;
    }

    public SseEmitter track(UUID orderId) {
        CustomerOrder order = orders.get(orderId);
        if (order.getDriverId() == null) {
            throw new ApiException(HttpStatus.CONFLICT, "NO_DRIVER_ASSIGNED", "No driver is assigned to this order yet");
        }

        SseEmitter emitter = new SseEmitter(0L);
        AtomicReference<Runnable> cancel = new AtomicReference<>(() -> { });

        Runnable cancelStream = matching.streamDriverLocation(orderId, order.getDriverId(),
                loc -> {
                    try {
                        emitter.send(SseEmitter.event().name("location").data(new LocationEvent(
                                order.getDriverId(), loc.getLocation().getLatitude(),
                                loc.getLocation().getLongitude(), loc.getLocation().getTimestamp())));
                    } catch (IOException | IllegalStateException e) {
                        cancel.get().run();
                    }
                },
                emitter::complete,
                t -> {
                    log.warn("Tracking stream error for order {}: {}", orderId, t.toString());
                    emitter.completeWithError(t);
                });
        cancel.set(cancelStream);

        emitter.onCompletion(cancelStream);
        emitter.onTimeout(cancelStream);
        emitter.onError(t -> cancelStream.run());
        return emitter;
    }
}