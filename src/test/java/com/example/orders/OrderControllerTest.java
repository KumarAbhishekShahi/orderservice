package com.example.orders;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService service;

    private static Order orderWithId(long id) {
        Order order = new Order("asha@example.com", new BigDecimal("250.00"));
        ReflectionTestUtils.setField(order, "id", id);
        return order;
    }

    @Test
    void create_validRequest_returns201WithLocation() throws Exception {
        when(service.create(anyString(), any(BigDecimal.class))).thenReturn(orderWithId(1L));

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerEmail\":\"asha@example.com\",\"total\":250.00}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/orders/1"))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void create_invalidEmail_returns400() throws Exception {
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerEmail\":\"not-an-email\",\"total\":250.00}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void get_existingOrder_returns200() throws Exception {
        when(service.get(1L)).thenReturn(orderWithId(1L));

        mockMvc.perform(get("/api/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.customerEmail").value("asha@example.com"));
    }

    @Test
    void get_missingOrder_returns404() throws Exception {
        when(service.get(42L)).thenThrow(new NoSuchElementException("Order 42 not found"));

        mockMvc.perform(get("/api/orders/42"))
                .andExpect(status().isNotFound());
    }

    @Test
    void list_byCustomer_returnsOrders() throws Exception {
        when(service.listForCustomer("asha@example.com")).thenReturn(List.of(orderWithId(1L)));

        mockMvc.perform(get("/api/orders").param("customerEmail", "asha@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void cancel_pendingOrder_returns200() throws Exception {
        when(service.cancel(1L)).thenReturn(orderWithId(1L));

        mockMvc.perform(post("/api/orders/1/cancel"))
                .andExpect(status().isOk());
    }

    @Test
    void cancel_paidOrder_returns409() throws Exception {
        when(service.cancel(1L)).thenThrow(new IllegalStateException("Only PENDING orders can be cancelled"));

        mockMvc.perform(post("/api/orders/1/cancel"))
                .andExpect(status().isConflict());
    }
}
