package com.fooddelivery.soap.endpoint;

import com.fooddelivery.soap.generated.*;
import com.fooddelivery.soap.service.InventoryService;
import com.fooddelivery.soap.service.InventoryService.OrderLine;
import com.fooddelivery.soap.service.InventoryService.RestaurantData;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

import java.util.List;

import static com.fooddelivery.soap.config.WebServiceConfig.NAMESPACE;

@Endpoint
public class PosEndpoint {

    private final InventoryService inventory;

    public PosEndpoint(InventoryService inventory) {
        this.inventory = inventory;
    }

    @PayloadRoot(namespace = NAMESPACE, localPart = "getMenuRequest")
    @ResponsePayload
    public GetMenuResponse getMenu(@RequestPayload GetMenuRequest request) {
        RestaurantData data = inventory.getRestaurant(request.getRestaurantId());

        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantId(data.restaurantId());
        restaurant.setName(data.name());

        GetMenuResponse response = new GetMenuResponse();
        response.setRestaurant(restaurant);
        data.menu().values().forEach(si -> {
            MenuItem item = new MenuItem();
            item.setItemId(si.itemId());
            item.setName(si.name());
            item.setPriceCents(si.priceCents());
            response.getItem().add(item);
        });
        return response;
    }

    @PayloadRoot(namespace = NAMESPACE, localPart = "checkStockRequest")
    @ResponsePayload
    public CheckStockResponse checkStock(@RequestPayload CheckStockRequest request) {
        // Throws StockUnavailableException -> SOAP Fault. If we get past this line, stock is OK.
        inventory.checkStock(request.getRestaurantId(), toLines(request.getItem()));
        CheckStockResponse response = new CheckStockResponse();
        response.setAvailable(true);
        return response;
    }

    @PayloadRoot(namespace = NAMESPACE, localPart = "pushOrderToKitchenRequest")
    @ResponsePayload
    public PushOrderToKitchenResponse pushOrderToKitchen(@RequestPayload PushOrderToKitchenRequest request) {
        int prep = inventory.pushOrderToKitchen(request.getRestaurantId(), toLines(request.getItem()));
        PushOrderToKitchenResponse response = new PushOrderToKitchenResponse();
        response.setAccepted(true);
        response.setEstimatedPrepMinutes(prep);
        return response;
    }

    private List<OrderLine> toLines(List<OrderItem> items) {
        return items.stream().map(i -> new OrderLine(i.getItemId(), i.getQuantity())).toList();
    }
}