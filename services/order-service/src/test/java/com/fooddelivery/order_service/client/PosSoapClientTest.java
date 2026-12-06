package com.fooddelivery.order_service.client;

import com.fooddelivery.order_service.exception.ApiException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;
class PosSoapClientTest {

    @Test
    void stockUnavailableFaultIs409() {
        ApiException e = PosSoapClient.mapFault("STOCK_UNAVAILABLE", "Item out of stock");
        assertEquals(HttpStatus.CONFLICT, e.getStatus());
        assertEquals("STOCK_UNAVAILABLE", e.getCode());
    }

    @Test
    void unknownRestaurantFaultIs404() {
        ApiException e = PosSoapClient.mapFault("RESTAURANT_NOT_FOUND", "No such restaurant");
        assertEquals(HttpStatus.NOT_FOUND, e.getStatus());
        assertEquals("RESTAURANT_NOT_FOUND", e.getCode());
    }

    @Test
    void faultIsRecognisedFromFaultStringWhenCodeIsGeneric() {
        ApiException e = PosSoapClient.mapFault("Server", "STOCK_UNAVAILABLE: item x");
        assertEquals("STOCK_UNAVAILABLE", e.getCode());
    }

    @Test
    void otherFaultIsBadGateway() {
        assertEquals(HttpStatus.BAD_GATEWAY, PosSoapClient.mapFault("Server", "boom").getStatus());
    }
}