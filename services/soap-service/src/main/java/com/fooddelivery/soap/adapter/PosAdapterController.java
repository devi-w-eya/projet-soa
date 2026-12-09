package com.fooddelivery.soap.adapter;

import com.fooddelivery.soap.adapter.PosDtos.*;
import com.fooddelivery.soap.generated.CheckStockResponse;
import com.fooddelivery.soap.generated.GetMenuResponse;
import com.fooddelivery.soap.generated.PushOrderToKitchenResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/pos")
public class PosAdapterController {

    private final PosSoapClient soap;

    public PosAdapterController(PosSoapClient soap) {
        this.soap = soap;
    }

    @GetMapping("/restaurants/{restaurantId}/menu")
    public MenuDto menu(@PathVariable String restaurantId) {
        GetMenuResponse r = soap.getMenu(restaurantId);
        return new MenuDto(
                r.getRestaurant().getRestaurantId(),
                r.getRestaurant().getName(),
                r.getItem().stream()
                        .map(i -> new MenuItemDto(i.getItemId(), i.getName(), i.getPriceCents()))
                        .toList());
    }

    @PostMapping("/stock-checks")
    public StockCheckResponse checkStock(@RequestBody StockCheckRequest body) {
        CheckStockResponse r = soap.checkStock(body.restaurantId(), body.items());
        return new StockCheckResponse(r.isAvailable());
    }

    @PostMapping("/kitchen-orders")
    @ResponseStatus(HttpStatus.CREATED)
    public KitchenOrderResponse pushOrder(@RequestBody KitchenOrderRequest body) {
        PushOrderToKitchenResponse r = soap.pushOrder(body.orderId(), body.restaurantId(), body.items());
        return new KitchenOrderResponse(r.isAccepted(), r.getEstimatedPrepMinutes());
    }
}