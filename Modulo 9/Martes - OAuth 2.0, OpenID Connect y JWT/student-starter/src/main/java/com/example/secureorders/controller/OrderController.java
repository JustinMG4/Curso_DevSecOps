package com.example.secureorders.controller;

import com.example.secureorders.dto.CancelOrderResponse;
import com.example.secureorders.dto.CreateOrderRequest;
import com.example.secureorders.dto.OrderResponse;
import com.example.secureorders.service.OrderService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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

    public OrderController(OrderService orderService) { this.orderService = orderService; }

    @GetMapping
    // TODO-TUE-02:
    // Agrega justo debajo la autorización necesaria. Solo un Access Token con orders.read debe poder consultar pedidos.
    public List<OrderResponse> findAll() { return orderService.findAll(); }

    @PostMapping
    // TODO-TUE-04:
    // Agrega justo debajo la autorización necesaria. Crear pedidos requiere orders.write.
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest request) {
        OrderResponse response = orderService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{id}/cancel")
    // TODO-APPLIED-05:
    // Agrega justo debajo la autorización necesaria. Cancelar pedidos requiere orders.cancel.
    public CancelOrderResponse cancel(@PathVariable Long id) {
        // TODO-APPLIED-01:
        // El Controller no debe implementar lógica de negocio. Delega la cancelación al OrderService.
        return null;
    }
}
