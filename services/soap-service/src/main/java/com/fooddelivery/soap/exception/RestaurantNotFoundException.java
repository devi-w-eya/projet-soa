package com.fooddelivery.soap.exception;

import org.springframework.ws.soap.server.endpoint.annotation.FaultCode;
import org.springframework.ws.soap.server.endpoint.annotation.SoapFault;

@SoapFault(faultCode = FaultCode.CUSTOM,
           customFaultCode = "{http://fooddelivery.com/pos}RESTAURANT_NOT_FOUND")
public class RestaurantNotFoundException extends RuntimeException {
    public RestaurantNotFoundException(String restaurantId) {
        super("Unknown restaurant: " + restaurantId);
    }
}