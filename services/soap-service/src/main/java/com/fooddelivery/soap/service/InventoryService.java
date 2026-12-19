package com.fooddelivery.soap.service;

import com.fooddelivery.soap.exception.RestaurantNotFoundException;
import com.fooddelivery.soap.exception.StockUnavailableException;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class InventoryService {

    // Fixed UUIDs so the whole team can reuse them in demos (Catalogue can seed the same ones)
    public static final String PIZZA_PLACE  = "11111111-1111-1111-1111-111111111111";
    public static final String BURGER_HOUSE = "22222222-2222-2222-2222-222222222222";
    public static final String MARGHERITA   = "aaaaaaaa-0000-0000-0000-000000000001";
    public static final String PEPPERONI    = "aaaaaaaa-0000-0000-0000-000000000002";
    public static final String TIRAMISU     = "aaaaaaaa-0000-0000-0000-000000000003"; // stock = 0 on purpose
    public static final String BURGER       = "bbbbbbbb-0000-0000-0000-000000000001";
    public static final String FRIES        = "bbbbbbbb-0000-0000-0000-000000000002";

    public record OrderLine(String itemId, int quantity) {}
    public record StockItem(String itemId, String name, long priceCents, int stock) {}
    public record RestaurantData(String restaurantId, String name, Map<String, StockItem> menu) {}

    private final Map<String, RestaurantData> restaurants = new LinkedHashMap<>();

    public InventoryService() {
        add(PIZZA_PLACE, "Pizza Monastir", List.of(
                new StockItem(MARGHERITA, "Margherita", 1200, 50),
                new StockItem(PEPPERONI, "Pepperoni", 1500, 40),
                new StockItem(TIRAMISU, "Tiramisu", 600, 0)));
        add(BURGER_HOUSE, "Burger House", List.of(
                new StockItem(BURGER, "Classic Burger", 1000, 30),
                new StockItem(FRIES, "Fries", 400, 100)));
        add("33333333-3333-3333-3333-333333333333", "Sushi Spot", List.of(
                new StockItem("cccccccc-0000-0000-0000-000000000001", "California Roll", 1800, 30),
                new StockItem("cccccccc-0000-0000-0000-000000000002", "Salmon Maki", 1600, 30)));
        add("44444444-4444-4444-4444-444444444444", "Dar Tounsi", List.of(
                new StockItem("dddddddd-0000-0000-0000-000000000001", "Couscous", 1400, 30),
                new StockItem("dddddddd-0000-0000-0000-000000000002", "Brik", 500, 60)));
        add("55555555-5555-5555-5555-555555555555", "Green Bowl", List.of(
                new StockItem("eeeeeeee-0000-0000-0000-000000000001", "Caesar Salad", 1100, 30),
                new StockItem("eeeeeeee-0000-0000-0000-000000000002", "Quinoa Bowl", 1300, 30)));
        add("66666666-6666-6666-6666-666666666666", "Sweet Corner", List.of(
                new StockItem("ffffffff-0000-0000-0000-000000000001", "Chocolate Crepe", 700, 40),
                new StockItem("ffffffff-0000-0000-0000-000000000002", "Orange Juice", 450, 80)));
    }

    private void add(String id, String name, List<StockItem> items) {
        Map<String, StockItem> menu = new LinkedHashMap<>();
        items.forEach(i -> menu.put(i.itemId(), i));
        restaurants.put(id, new RestaurantData(id, name, menu));
    }

    public RestaurantData getRestaurant(String restaurantId) {
        RestaurantData data = restaurants.get(restaurantId);
        if (data == null) {
            throw new RestaurantNotFoundException(restaurantId);
        }
        return data;
    }

    /** Returns normally if everything is available; throws StockUnavailableException otherwise. */
    public void checkStock(String restaurantId, List<OrderLine> lines) {
        RestaurantData restaurant = getRestaurant(restaurantId);
        for (OrderLine line : lines) {
            StockItem item = restaurant.menu().get(line.itemId());
            if (item == null) {
                throw new StockUnavailableException(
                        "Item " + line.itemId() + " is not on the menu of restaurant " + restaurantId);
            }
            if (item.stock() < line.quantity()) {
                throw new StockUnavailableException("Not enough stock for " + item.name()
                        + " (requested " + line.quantity() + ", available " + item.stock() + ")");
            }
        }
    }

    /** Mock kitchen: always accepts a known restaurant; prep time grows with quantity. */
    public int pushOrderToKitchen(String restaurantId, List<OrderLine> lines) {
        getRestaurant(restaurantId);
        int totalQuantity = lines.stream().mapToInt(OrderLine::quantity).sum();
        return 10 + 2 * totalQuantity;
    }
}