package com.fooddelivery.order_service.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fooddelivery.order_service.dto.LocationDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import java.time.Duration;
import java.util.List;
import java.util.UUID;

@Component
public class CatalogueClient {
    private static final Logger log = LoggerFactory.getLogger(CatalogueClient.class);

    @JsonIgnoreProperties(ignoreUnknown = true)
    record RestaurantView(UUID restaurantId, Double latitude, Double longitude, UUID ownerId) {}

    private final RestClient client;
    private final LocationDto fallback;

    public CatalogueClient(@Value("${order.catalogue.url}") String baseUrl,
                           @Value("${order.catalogue.timeout-ms}") long timeoutMs,
                           @Value("${order.catalogue.default-latitude}") double defaultLat,
                           @Value("${order.catalogue.default-longitude}") double defaultLon) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofMillis(timeoutMs));
        factory.setReadTimeout(Duration.ofMillis(timeoutMs));
        this.client = RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
        this.fallback = new LocationDto(defaultLat, defaultLon);
    }

    private List<RestaurantView> restaurants() {
        return client.get().uri("/api/v1/catalogue/restaurants").retrieve()
                .body(new ParameterizedTypeReference<List<RestaurantView>>() {});
    }

    public LocationDto restaurantLocation(UUID restaurantId) {
        try {
            return restaurants().stream()
                    .filter(r -> restaurantId.equals(r.restaurantId())
                            && r.latitude() != null && r.longitude() != null)
                    .map(r -> new LocationDto(r.latitude(), r.longitude()))
                    .findFirst().orElse(fallback);
        } catch (Exception e) {
            log.warn("Catalogue lookup failed, using default restaurant location: {}", e.toString());
            return fallback;
        }
    }

    public boolean isOwner(UUID restaurantId, UUID userId) {
        List<RestaurantView> all = restaurants();
        return all != null && all.stream()
                .anyMatch(r -> restaurantId.equals(r.restaurantId()) && userId.equals(r.ownerId()));
    }
}