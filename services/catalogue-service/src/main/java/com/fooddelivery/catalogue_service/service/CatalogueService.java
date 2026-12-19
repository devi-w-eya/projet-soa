package com.fooddelivery.catalogue_service.service;

import com.fooddelivery.catalogue_service.model.MenuItem;
import com.fooddelivery.catalogue_service.model.Restaurant;
import com.fooddelivery.catalogue_service.repository.MenuItemRepository;
import com.fooddelivery.catalogue_service.repository.RestaurantRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class CatalogueService {

    private final RestaurantRepository restaurantRepository;
    private final MenuItemRepository menuItemRepository;

    @Autowired
    public CatalogueService(RestaurantRepository restaurantRepository, MenuItemRepository menuItemRepository) {
        this.restaurantRepository = restaurantRepository;
        this.menuItemRepository = menuItemRepository;
    }

    // Memes UUID que le POS (InventoryService)
    @PostConstruct
    public void seedIfEmpty() {
        if (restaurantRepository.count() > 0) {
            return;
        }
        UUID r1 = restaurant('1', "Pizza Monastir", "Monastir", 35.7643, 10.8113);
        item("aaaaaaaa", 1, "Margherita", 1200, r1);
        item("aaaaaaaa", 2, "Pepperoni", 1500, r1);
        item("aaaaaaaa", 3, "Tiramisu", 600, r1);
        UUID r2 = restaurant('2', "Burger House", "Sousse", 35.8256, 10.6084);
        item("bbbbbbbb", 1, "Classic Burger", 1000, r2);
        item("bbbbbbbb", 2, "Fries", 400, r2);
        UUID r3 = restaurant('3', "Sushi Spot", "Sousse", 35.8300, 10.6380);
        item("cccccccc", 1, "California Roll", 1800, r3);
        item("cccccccc", 2, "Salmon Maki", 1600, r3);
        UUID r4 = restaurant('4', "Dar Tounsi", "Monastir", 35.7770, 10.8260);
        item("dddddddd", 1, "Couscous", 1400, r4);
        item("dddddddd", 2, "Brik", 500, r4);
        UUID r5 = restaurant('5', "Green Bowl", "Monastir", 35.7600, 10.8000);
        item("eeeeeeee", 1, "Caesar Salad", 1100, r5);
        item("eeeeeeee", 2, "Quinoa Bowl", 1300, r5);
        UUID r6 = restaurant('6', "Sweet Corner", "Mahdia", 35.5047, 11.0622);
        item("ffffffff", 1, "Chocolate Crepe", 700, r6);
        item("ffffffff", 2, "Orange Juice", 450, r6);
    }

    private UUID restaurant(char n, String name, String city, double lat, double lng) {
        String d = String.valueOf(n);
        UUID id = UUID.fromString(d.repeat(8) + "-" + d.repeat(4) + "-" + d.repeat(4)
                + "-" + d.repeat(4) + "-" + d.repeat(12));
        restaurantRepository.save(new Restaurant(id, name, city, lat, lng));
        return id;
    }

    private void item(String prefix, int n, String name, long priceCents, UUID restaurantId) {
        UUID id = UUID.fromString(prefix + "-0000-0000-0000-00000000000" + n);
        menuItemRepository.save(new MenuItem(id, name, priceCents, restaurantId));
    }

    public List<Restaurant> getAllRestaurants(String name, String location) {
        if (name != null && !name.isBlank()) {
            return restaurantRepository.findByNameContainingIgnoreCase(name);
        }
        if (location != null && !location.isBlank()) {
            return restaurantRepository.findByLocationContainingIgnoreCase(location);
        }
        return restaurantRepository.findAll();
    }

    public Optional<Restaurant> getRestaurant(UUID restaurantId) {
        return restaurantRepository.findById(restaurantId);
    }

    public List<MenuItem> getMenuForRestaurant(UUID restaurantId) {
        return menuItemRepository.findByRestaurantId(restaurantId);
    }

    public Restaurant createRestaurant(Restaurant restaurant) {
        restaurant.setRestaurantId(UUID.randomUUID());
        return restaurantRepository.save(restaurant);
    }

    public Optional<Restaurant> updateRestaurant(UUID restaurantId, Restaurant update) {
        return restaurantRepository.findById(restaurantId).map(existing -> {
            existing.setName(update.getName());
            existing.setLocation(update.getLocation());
            if (update.getLatitude() != null) existing.setLatitude(update.getLatitude());
            if (update.getLongitude() != null) existing.setLongitude(update.getLongitude());
            return restaurantRepository.save(existing);
        });
    }

    public boolean deleteRestaurant(UUID restaurantId) {
        if (!restaurantRepository.existsById(restaurantId)) {
            return false;
        }
        restaurantRepository.deleteById(restaurantId);
        return true;
    }

    public MenuItem createMenuItem(MenuItem item) {
        item.setItemId(UUID.randomUUID());
        return menuItemRepository.save(item);
    }

    public Optional<MenuItem> updateMenuItem(UUID itemId, MenuItem update) {
        return menuItemRepository.findById(itemId).map(existing -> {
            existing.setName(update.getName());
            existing.setPriceCents(update.getPriceCents());
            existing.setRestaurantId(update.getRestaurantId());
            return menuItemRepository.save(existing);
        });
    }

    public boolean deleteMenuItem(UUID itemId) {
        if (!menuItemRepository.existsById(itemId)) {
            return false;
        }
        menuItemRepository.deleteById(itemId);
        return true;
    }
}