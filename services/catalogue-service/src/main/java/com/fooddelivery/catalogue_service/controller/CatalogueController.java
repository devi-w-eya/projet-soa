package com.fooddelivery.catalogue_service.controller;

import com.fooddelivery.catalogue_service.model.MenuItem;
import com.fooddelivery.catalogue_service.model.Restaurant;
import com.fooddelivery.catalogue_service.service.CatalogueService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/catalogue")
public class CatalogueController {

    private final CatalogueService catalogueService;

    @Autowired
    public CatalogueController(CatalogueService catalogueService) {
        this.catalogueService = catalogueService;
    }

    // ---- Public endpoints (no auth) ----

    @GetMapping("/restaurants")
    public List<Restaurant> getAllRestaurants(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String location) {
        return catalogueService.getAllRestaurants(name, location);
    }

    @GetMapping("/restaurants/{id}/menu")
    public ResponseEntity<List<MenuItem>> getMenu(@PathVariable("id") Long restaurantId) {
        if (catalogueService.getRestaurant(restaurantId).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(catalogueService.getMenuForRestaurant(restaurantId));
    }

    // ---- Admin-only endpoints (enforced by AdminAuthFilter: JWT + role=ADMIN) ----

    @PostMapping("/restaurants")
    public ResponseEntity<Restaurant> createRestaurant(@RequestBody Restaurant restaurant) {
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogueService.createRestaurant(restaurant));
    }

    @PutMapping("/restaurants/{id}")
    public ResponseEntity<Restaurant> updateRestaurant(@PathVariable("id") Long restaurantId,
                                                        @RequestBody Restaurant restaurant) {
        return catalogueService.updateRestaurant(restaurantId, restaurant)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/restaurants/{id}")
    public ResponseEntity<Void> deleteRestaurant(@PathVariable("id") Long restaurantId) {
        if (!catalogueService.deleteRestaurant(restaurantId)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/menu-items")
    public ResponseEntity<MenuItem> createMenuItem(@RequestBody MenuItem item) {
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogueService.createMenuItem(item));
    }

    @PutMapping("/menu-items/{id}")
    public ResponseEntity<MenuItem> updateMenuItem(@PathVariable("id") Long itemId,
                                                    @RequestBody MenuItem item) {
        return catalogueService.updateMenuItem(itemId, item)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/menu-items/{id}")
    public ResponseEntity<Void> deleteMenuItem(@PathVariable("id") Long itemId) {
        if (!catalogueService.deleteMenuItem(itemId)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }
}
