package com.example.secureorders.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class OrderControllerSecurityTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void getOrdersWithoutTokenReturns401() throws Exception {
        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getOrdersWithReadScopeReturns200() throws Exception {
        mockMvc.perform(get("/api/orders").with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_orders.read"))))
                .andExpect(status().isOk());
    }

    @Test
    void getOrdersWithoutReadScopeReturns403() throws Exception {
        mockMvc.perform(get("/api/orders").with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_orders.write"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void postOrdersWithWriteScopeReturns201() throws Exception {
        mockMvc.perform(post("/api/orders")
                        .with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_orders.write")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"product\":\"Monitor\",\"quantity\":2}"))
                .andExpect(status().isCreated());
    }

    @Test
    void postOrdersWithoutWriteScopeReturns403() throws Exception {
        mockMvc.perform(post("/api/orders")
                        .with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_orders.read")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"product\":\"Monitor\",\"quantity\":2}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void postOrdersWithInvalidQuantityReturns400() throws Exception {
        mockMvc.perform(post("/api/orders")
                        .with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_orders.write")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"product\":\"Monitor\",\"quantity\":-1}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void cancelOrderWithCancelScopeReturns200() throws Exception {
        mockMvc.perform(post("/api/orders/1/cancel")
                        .with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_orders.cancel"))))
                .andExpect(status().isOk());
    }

    @Test
    void cancelOrderWithoutCancelScopeReturns403() throws Exception {
        mockMvc.perform(post("/api/orders/1/cancel")
                        .with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_orders.read"))))
                .andExpect(status().isForbidden());
    }
}
