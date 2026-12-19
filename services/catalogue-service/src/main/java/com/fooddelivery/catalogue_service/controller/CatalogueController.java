package com.fooddelivery.catalogue_service.controller;

import com.fooddelivery.catalogue_service.model.MenuItem;
import com.fooddelivery.catalogue_service.model.Restaurant;
import com.fooddelivery.catalogue_service.security.OwnershipGuard;
import com.fooddelivery.catalogue_service.service.CatalogueService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/catalogue")
public class CatalogueController {
    private final CatalogueService service;
    @Autowired private OwnershipGuard guard;

    public CatalogueController(CatalogueService service) { this.service = service; }

    @GetMapping("/restaurants")
    public List<Restaurant> all(@RequestParam(name = "name", required = false) String name,
                                @RequestParam(name = "location", required = false) String location) {
        return service.getAllRestaurants(name, location);
    }

    @GetMapping("/restaurants/{id}/menu")
    public ResponseEntity<List<MenuItem>> menu(@PathVariable("id") UUID id) {
        if (service.getRestaurant(id).isEmpty()) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(service.getMenuForRestaurant(id));
    }

    @PostMapping("/restaurants")
    public ResponseEntity<Restaurant> create(@RequestBody Restaurant restaurant) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createRestaurant(restaurant));
    }

    @PutMapping("/restaurants/{id}")
    public ResponseEntity<Restaurant> update(@PathVariable("id") UUID id, @RequestBody Restaurant restaurant) {
        return ResponseEntity.of(service.updateRestaurant(id, restaurant));
    }

    @DeleteMapping("/restaurants/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") UUID id) {
        return service.deleteRestaurant(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @PostMapping("/restaurants/{id}/claim")
    public Restaurant claim(@PathVariable("id") UUID id, HttpServletRequest req) {
        return guard.claim(req, id);
    }

    @PostMapping("/menu-items")
    public ResponseEntity<MenuItem> createItem(@RequestBody MenuItem item, HttpServletRequest req) {
        guard.check(req, item.getRestaurantId());
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createMenuItem(item));
    }

    @PutMapping("/menu-items/{id}")
    public ResponseEntity<MenuItem> updateItem(@PathVariable("id") UUID id, @RequestBody MenuItem item,
                                               HttpServletRequest req) {
        guard.checkItem(req, id);
        guard.check(req, item.getRestaurantId());
        return ResponseEntity.of(service.updateMenuItem(id, item));
    }

    @DeleteMapping("/menu-items/{id}")
    public ResponseEntity<Void> deleteItem(@PathVariable("id") UUID id, HttpServletRequest req) {
        guard.checkItem(req, id);
        return service.deleteMenuItem(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}