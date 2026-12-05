package com.fooddelivery.soap.service;

import com.fooddelivery.soap.exception.RestaurantNotFoundException;
import com.fooddelivery.soap.exception.StockUnavailableException;
import com.fooddelivery.soap.service.InventoryService.OrderLine;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.fooddelivery.soap.service.InventoryService.*;
import static org.junit.jupiter.api.Assertions.*;

class InventoryServiceTest {

    private final InventoryService service = new InventoryService();

    @Test
    void unknownRestaurant_throwsRestaurantNotFound() {
        assertThrows(RestaurantNotFoundException.class, () -> service.getRestaurant("nope"));
    }

    @Test
    void outOfStockItem_throwsStockUnavailable() {
        assertThrows(StockUnavailableException.class,
                () -> service.checkStock(PIZZA_PLACE, List.of(new OrderLine(TIRAMISU, 1))));
    }

    @Test
    void quantityAboveStock_throwsStockUnavailable() {
        assertThrows(StockUnavailableException.class,
                () -> service.checkStock(PIZZA_PLACE, List.of(new OrderLine(MARGHERITA, 999))));
    }

    @Test
    void availableItems_passAndPrepTimeGrowsWithQuantity() {
        List<OrderLine> lines = List.of(new OrderLine(MARGHERITA, 2));
        assertDoesNotThrow(() -> service.checkStock(PIZZA_PLACE, lines));
        assertEquals(14, service.pushOrderToKitchen(PIZZA_PLACE, lines));
    }
}