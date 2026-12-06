package com.fooddelivery.order_service;

import com.fooddelivery.order_service.client.CatalogueClient;
import com.fooddelivery.order_service.client.MatchingClient;
import com.fooddelivery.order_service.client.NotificationClient;
import com.fooddelivery.order_service.client.PosSoapClient;
import com.fooddelivery.order_service.dto.LocationDto;
import com.fooddelivery.order_service.exception.ApiException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:orderdb;MODE=PostgreSQL",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class OrderApiIntegrationTest {

    @Autowired MockMvc mvc;
    @MockBean PosSoapClient pos;
    @MockBean MatchingClient matching;
    @MockBean NotificationClient notifications;
    @MockBean CatalogueClient catalogue;

    private String body() {
        return """
                {"customerId":"%s","restaurantId":"%s",
                 "items":[{"itemId":"%s","quantity":2}],
                 "deliveryLocation":{"latitude":35.78,"longitude":10.83}}
                """.formatted(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());
    }

    @Test
    void createOrderThenFollowItsLifecycle() throws Exception {
        UUID driver = UUID.randomUUID();
        when(catalogue.restaurantLocation(any())).thenReturn(new LocationDto(35.7, 10.8));
        when(matching.matchDriver(any(), any(), any())).thenReturn(new MatchingClient.MatchResult(driver, 540));

        MvcResult created = mvc.perform(post("/api/v1/orders").contentType(MediaType.APPLICATION_JSON).content(body()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("MATCHED"))
                .andExpect(jsonPath("$.driverId").value(driver.toString()))
                .andExpect(jsonPath("$.eta").value(540))
                .andReturn();

        Matcher m = Pattern.compile("\"orderId\":\"([^\"]+)\"").matcher(created.getResponse().getContentAsString());
        m.find();
        String id = m.group(1);

        mvc.perform(get("/api/v1/orders/" + id)).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("MATCHED"));

        mvc.perform(patch("/api/v1/orders/" + id + "/status").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"PICKED_UP\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("PICKED_UP"));

        mvc.perform(patch("/api/v1/orders/" + id + "/status").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"PENDING\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INVALID_STATUS_TRANSITION"));
    }

    @Test
    void soapFaultBecomes409WithMappedCode() throws Exception {
        doThrow(new ApiException(HttpStatus.CONFLICT, "STOCK_UNAVAILABLE", "out of stock"))
                .when(pos).checkStock(any(), any());

        mvc.perform(post("/api/v1/orders").contentType(MediaType.APPLICATION_JSON).content(body()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("STOCK_UNAVAILABLE"))
                .andExpect(jsonPath("$.error").exists())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void matchingDownBecomes503() throws Exception {
        when(catalogue.restaurantLocation(any())).thenReturn(new LocationDto(35.7, 10.8));
        when(matching.matchDriver(any(), any(), any())).thenThrow(
                new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "MATCHING_SERVICE_UNAVAILABLE", "down"));

        mvc.perform(post("/api/v1/orders").contentType(MediaType.APPLICATION_JSON).content(body()))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.code").value("MATCHING_SERVICE_UNAVAILABLE"));
    }

    @Test
    void invalidBodyIs400() throws Exception {
        mvc.perform(post("/api/v1/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":null,\"items\":[]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void unknownOrderIs404() throws Exception {
        mvc.perform(get("/api/v1/orders/" + UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("ORDER_NOT_FOUND"));
    }
}