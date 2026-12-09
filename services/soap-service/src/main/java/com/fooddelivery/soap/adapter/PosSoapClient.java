package com.fooddelivery.soap.adapter;

import com.fooddelivery.soap.adapter.PosDtos.ItemLine;
import com.fooddelivery.soap.generated.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import org.springframework.stereotype.Component;
import org.springframework.ws.client.core.support.WebServiceGatewaySupport;

import java.util.List;

/** Real SOAP client: sends XML over HTTP to the POS endpoint. */
@Component
public class PosSoapClient extends WebServiceGatewaySupport {

    public PosSoapClient(@Value("${pos.soap.url}") String url) {
        Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
        marshaller.setContextPath("com.fooddelivery.soap.generated");
        try {
            marshaller.afterPropertiesSet();
        } catch (Exception e) {
            throw new IllegalStateException("Cannot initialise JAXB marshaller", e);
        }
        setMarshaller(marshaller);
        setUnmarshaller(marshaller);
        setDefaultUri(url);
    }

    public GetMenuResponse getMenu(String restaurantId) {
        GetMenuRequest request = new GetMenuRequest();
        request.setRestaurantId(restaurantId);
        return (GetMenuResponse) getWebServiceTemplate().marshalSendAndReceive(request);
    }

    public CheckStockResponse checkStock(String restaurantId, List<ItemLine> lines) {
        CheckStockRequest request = new CheckStockRequest();
        request.setRestaurantId(restaurantId);
        lines.forEach(l -> request.getItem().add(toItem(l)));
        return (CheckStockResponse) getWebServiceTemplate().marshalSendAndReceive(request);
    }

    public PushOrderToKitchenResponse pushOrder(String orderId, String restaurantId, List<ItemLine> lines) {
        PushOrderToKitchenRequest request = new PushOrderToKitchenRequest();
        request.setOrderId(orderId);
        request.setRestaurantId(restaurantId);
        lines.forEach(l -> request.getItem().add(toItem(l)));
        return (PushOrderToKitchenResponse) getWebServiceTemplate().marshalSendAndReceive(request);
    }

    private OrderItem toItem(ItemLine line) {
        OrderItem item = new OrderItem();
        item.setItemId(line.itemId());
        item.setQuantity(line.quantity());
        return item;
    }
}