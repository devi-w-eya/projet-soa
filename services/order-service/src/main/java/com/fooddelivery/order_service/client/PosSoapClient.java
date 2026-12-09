package com.fooddelivery.order_service.client;

import com.fooddelivery.order_service.exception.ApiException;
import com.fooddelivery.order_service.exception.UpstreamUnavailableException;
import com.fooddelivery.order_service.model.OrderItem;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.ws.client.WebServiceClientException;
import org.springframework.ws.client.core.WebServiceTemplate;
import org.springframework.ws.soap.client.SoapFaultClientException;
import org.springframework.xml.transform.StringResult;
import org.springframework.xml.transform.StringSource;

import java.util.List;
import java.util.UUID;

@Component
public class PosSoapClient {

    private static final Logger log = LoggerFactory.getLogger(PosSoapClient.class);

    private final WebServiceTemplate template;
    private final String ns;

    public PosSoapClient(WebServiceTemplate posWebServiceTemplate,
                         @Value("${order.soap.namespace}") String namespace) {
        this.template = posWebServiceTemplate;
        this.ns = namespace;
    }

    @Retry(name = "soapAdapter", fallbackMethod = "checkStockFallback")
    @CircuitBreaker(name = "soapAdapter")
    public void checkStock(UUID restaurantId, List<OrderItem> items) {
        send("<ns:checkStockRequest xmlns:ns=\"" + ns + "\"><ns:restaurantId>" + restaurantId + "</ns:restaurantId>"
                + itemsXml(items) + "</ns:checkStockRequest>");
    }

    @Retry(name = "soapAdapter", fallbackMethod = "pushFallback")
    @CircuitBreaker(name = "soapAdapter")
    public void pushOrderToKitchen(UUID orderId, UUID restaurantId, List<OrderItem> items) {
        send("<ns:pushOrderToKitchenRequest xmlns:ns=\"" + ns + "\"><ns:orderId>" + orderId + "</ns:orderId>"
                + "<ns:restaurantId>" + restaurantId + "</ns:restaurantId>" + itemsXml(items)
                + "</ns:pushOrderToKitchenRequest>");
    }

    public void checkStockFallback(UUID restaurantId, List<OrderItem> items, Throwable t) {
        throw toApiException("checkStock", t);
    }

    public void pushFallback(UUID orderId, UUID restaurantId, List<OrderItem> items, Throwable t) {
        throw toApiException("pushOrderToKitchen", t);
    }

    private ApiException toApiException(String op, Throwable t) {
        if (t instanceof ApiException api) {
            return api;
        }
        log.warn("SOAP {} unavailable after retries / open circuit: {}", op, t.toString());
        return new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "POS_SERVICE_UNAVAILABLE",
                "Restaurant POS service is temporarily unavailable");
    }

    // ---- appel bas niveau ----

    private void send(String xml) {
        try {
            template.sendSourceAndReceiveToResult(new StringSource(xml), new StringResult());
        } catch (SoapFaultClientException fault) {
            String code = fault.getFaultCode() == null ? "" : fault.getFaultCode().getLocalPart();
            throw mapFault(code, fault.getFaultStringOrReason());
        } catch (WebServiceClientException e) { // timeout, connexion refusee, HTTP 5xx...
            throw new UpstreamUnavailableException("SOAP call failed", e);
        }
    }

    /** Distingue "stock indisponible" de "restaurant inconnu" via faultcode (ou, a defaut, faultstring). */
    static ApiException mapFault(String faultCode, String faultString) {
        String haystack = (faultCode + " " + (faultString == null ? "" : faultString)).toUpperCase();
        if (haystack.contains("STOCK_UNAVAILABLE")) {
            return new ApiException(HttpStatus.CONFLICT, "STOCK_UNAVAILABLE", "One or more items are out of stock");
        }
        if (haystack.contains("RESTAURANT_NOT_FOUND")) {
            return new ApiException(HttpStatus.NOT_FOUND, "RESTAURANT_NOT_FOUND", "Restaurant not found");
        }
        return new ApiException(HttpStatus.BAD_GATEWAY, "POS_FAULT", "Unexpected SOAP fault from POS service");
    }

    private String itemsXml(List<OrderItem> items) {
        // pos.xsd : des <item> repetes directement sous la requete (pas d'element <items> englobant).
        StringBuilder sb = new StringBuilder();
        for (OrderItem i : items) {
            sb.append("<ns:item><ns:itemId>").append(i.getItemId()).append("</ns:itemId><ns:quantity>")
                    .append(i.getQuantity()).append("</ns:quantity></ns:item>");
        }
        return sb.toString();
    }
}