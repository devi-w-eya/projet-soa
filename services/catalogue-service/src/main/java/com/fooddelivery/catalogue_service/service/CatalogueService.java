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

@Service
public class CatalogueService {

    private final RestaurantRepository restaurantRepository;
    private final MenuItemRepository menuItemRepository;

    @Autowired
    public CatalogueService(RestaurantRepository restaurantRepository, MenuItemRepository menuItemRepository) {
        this.restaurantRepository = restaurantRepository;
        this.menuItemRepository = menuItemRepository;
    }

    // Seeds a couple of restaurants/menu items on first boot so there's
    // something to query right away, the same way MatchingService seeds
    // fake drivers. Guarded so it never duplicates data on a restart.
    @PostConstruct
    public void seedIfEmpty() {
        if (restaurantRepository.count() > 0) {
            return;
        }
        Restaurant pizzaPlace = restaurantRepository.save(new Restaurant("Pizza Place", "Monastir"));
        Restaurant sushiSpot = restaurantRepository.save(new Restaurant("Sushi Spot", "Sousse"));

        menuItemRepository.save(new MenuItem("Margherita", 1200, pizzaPlace.getRestaurantId()));
        menuItemRepository.save(new MenuItem("Pepperoni", 1500, pizzaPlace.getRestaurantId()));
        menuItemRepository.save(new MenuItem("California Roll", 1800, sushiSpot.getRestaurantId()));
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

    public Optional<Restaurant> getRestaurant(Long restaurantId) {
        return restaurantRepository.findById(restaurantId);
    }

    public List<MenuItem> getMenuForRestaurant(Long restaurantId) {
        return menuItemRepository.findByRestaurantId(restaurantId);
    }

    public Restaurant createRestaurant(Restaurant restaurant) {
        return restaurantRepository.save(restaurant);
    }

    public Optional<Restaurant> updateRestaurant(Long restaurantId, Restaurant update) {
        return restaurantRepository.findById(restaurantId).map(existing -> {
            existing.setName(update.getName());
            existing.setLocation(update.getLocation());
            return restaurantRepository.save(existing);
        });
    }

    public boolean deleteRestaurant(Long restaurantId) {
        if (!restaurantRepository.existsById(restaurantId)) {
            return false;
        }
        restaurantRepository.deleteById(restaurantId);
        return true;
    }

    public MenuItem createMenuItem(MenuItem item) {
        return menuItemRepository.save(item);
    }

    public Optional<MenuItem> updateMenuItem(Long itemId, MenuItem update) {
        return menuItemRepository.findById(itemId).map(existing -> {
            existing.setName(update.getName());
            existing.setPriceCents(update.getPriceCents());
            existing.setRestaurantId(update.getRestaurantId());
            return menuItemRepository.save(existing);
        });
    }

    public boolean deleteMenuItem(Long itemId) {
        if (!menuItemRepository.existsById(itemId)) {
            return false;
        }
        menuItemRepository.deleteById(itemId);
        return true;
    }
}
