package com.fooddelivery.catalogue_service.security;

import com.fooddelivery.catalogue_service.model.Restaurant;
import com.fooddelivery.catalogue_service.repository.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import java.util.UUID;

@Component
public class OwnershipGuard {
    private final RestaurantRepository restaurants;
    private final MenuItemRepository items;

    public OwnershipGuard(RestaurantRepository restaurants, MenuItemRepository items) {
        this.restaurants = restaurants;
        this.items = items;
    }

    private UUID user(HttpServletRequest req) {
        return UUID.fromString((String) req.getAttribute("userId"));
    }

    public void check(HttpServletRequest req, UUID restaurantId) {
        if ("ADMIN".equals(req.getAttribute("role"))) return;
        UUID me = user(req);
        if (!restaurants.findById(restaurantId).map(r -> me.equals(r.getOwnerId())).orElse(false))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    public void checkItem(HttpServletRequest req, UUID itemId) {
        items.findById(itemId).ifPresent(i -> check(req, i.getRestaurantId()));
    }

    public Restaurant claim(HttpServletRequest req, UUID id) {
        UUID me = user(req);
        Restaurant r = restaurants.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!"RESTAURANT".equals(req.getAttribute("role")) || r.getOwnerId() != null
                || restaurants.findAll().stream().anyMatch(x -> me.equals(x.getOwnerId())))
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        r.setOwnerId(me);
        return restaurants.save(r);
    }
}