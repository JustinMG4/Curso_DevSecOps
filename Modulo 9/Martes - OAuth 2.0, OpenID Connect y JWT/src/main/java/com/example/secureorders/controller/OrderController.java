package com.example.secureorders.controller;

import com.example.secureorders.dto.CancelOrderResponse;
import com.example.secureorders.dto.CreateOrderRequest;
import com.example.secureorders.dto.OrderResponse;
import com.example.secureorders.service.OrderService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('SCOPE_orders.read')")
    public List<OrderResponse> findAll() {
        return orderService.findAll();
    }

    @PostMapping
    @PreAuthorize("hasAuthority('SCOPE_orders.write')")
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest request) {
        OrderResponse response = orderService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAuthority('SCOPE_orders.cancel')")
    public CancelOrderResponse cancel(@PathVariable Long id) {
        return orderService.cancel(id);
    }
}
