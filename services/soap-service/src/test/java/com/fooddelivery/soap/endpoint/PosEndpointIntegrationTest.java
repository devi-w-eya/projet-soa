package com.fooddelivery.soap.endpoint;

import com.fooddelivery.soap.adapter.PosDtos.ItemLine;
import com.fooddelivery.soap.adapter.PosSoapClient;
import com.fooddelivery.soap.generated.CheckStockResponse;
import com.fooddelivery.soap.generated.GetMenuResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.ws.soap.client.SoapFaultClientException;

import java.util.List;

import static com.fooddelivery.soap.service.InventoryService.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PosEndpointIntegrationTest {

    @LocalServerPort
    int port;

    PosSoapClient client;

    @BeforeEach
    void setUp() {
        client = new PosSoapClient("http://localhost:" + port + "/ws");
    }

    @Test
    void getMenu_returnsSeededItems() {
        GetMenuResponse response = client.getMenu(PIZZA_PLACE);
        assertThat(response.getRestaurant().getName()).isEqualTo("Pizza Monastir");
        assertThat(response.getItem()).hasSize(3);
    }

    @Test
    void checkStock_ok() {
        CheckStockResponse response = client.checkStock(PIZZA_PLACE, List.of(new ItemLine(MARGHERITA, 2)));
        assertThat(response.isAvailable()).isTrue();
    }

    @Test
    void checkStock_outOfStock_returnsSoapFaultStockUnavailable() {
        assertThatThrownBy(() -> client.checkStock(PIZZA_PLACE, List.of(new ItemLine(TIRAMISU, 1))))
                .isInstanceOfSatisfying(SoapFaultClientException.class,
                        ex -> assertThat(ex.getFaultCode().getLocalPart()).isEqualTo("STOCK_UNAVAILABLE"));
    }

    @Test
    void pushOrder_unknownRestaurant_returnsSoapFaultRestaurantNotFound() {
        assertThatThrownBy(() -> client.pushOrder("order-1", "nope", List.of(new ItemLine(MARGHERITA, 1))))
                .isInstanceOfSatisfying(SoapFaultClientException.class,
                        ex -> assertThat(ex.getFaultCode().getLocalPart()).isEqualTo("RESTAURANT_NOT_FOUND"));
    }
    @Test
    void getMenu_unknownRestaurant_returnsSoapFaultRestaurantNotFound() {
        assertThatThrownBy(() -> client.getMenu("nope"))
                .isInstanceOfSatisfying(SoapFaultClientException.class,
                        ex -> assertThat(ex.getFaultCode().getLocalPart()).isEqualTo("RESTAURANT_NOT_FOUND"));
    }

    @Test
    void checkStock_unknownRestaurant_returnsSoapFaultRestaurantNotFound() {
        assertThatThrownBy(() -> client.checkStock("nope", List.of(new ItemLine(MARGHERITA, 1))))
                .isInstanceOfSatisfying(SoapFaultClientException.class,
                        ex -> assertThat(ex.getFaultCode().getLocalPart()).isEqualTo("RESTAURANT_NOT_FOUND"));
    }
}