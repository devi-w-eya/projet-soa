package com.fooddelivery.order_service.client;

import com.fooddelivery.order_service.model.CustomerOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.UUID;

@Component
public class NotificationClient {

    private static final Logger log = LoggerFactory.getLogger(NotificationClient.class);

    record NotificationRequest(UUID customerId, UUID orderId, String status, String message) {
    }

    private final RestClient client;

    public NotificationClient(@Value("${order.notification.url}") String baseUrl,
                              @Value("${order.notification.timeout-ms}") long timeoutMs) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofMillis(timeoutMs));
        factory.setReadTimeout(Duration.ofMillis(timeoutMs));
        this.client = RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
    }

    public void notifyStatus(CustomerOrder order, String message) {
        try {
            client.post().uri("/api/v1/notifications")
                    .body(new NotificationRequest(order.getCustomerId(), order.getId(), order.getStatus().name(), message))
                    .retrieve().toBodilessEntity();
        } catch (Exception e) {
            log.warn("Notification failed for order {} ({}): {}", order.getId(), order.getStatus(), e.toString());
        }
    }
}