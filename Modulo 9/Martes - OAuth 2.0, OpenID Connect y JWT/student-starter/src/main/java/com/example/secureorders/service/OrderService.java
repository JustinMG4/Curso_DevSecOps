package com.example.secureorders.service;

import com.example.secureorders.domain.Order;
import com.example.secureorders.domain.OrderStatus;
import com.example.secureorders.dto.CancelOrderResponse;
import com.example.secureorders.dto.CreateOrderRequest;
import com.example.secureorders.dto.OrderResponse;
import com.example.secureorders.repository.OrderRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class OrderService {
    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) { this.orderRepository = orderRepository; }

    public List<OrderResponse> findAll() { return orderRepository.findAll().stream().map(this::toResponse).toList(); }

    public OrderResponse create(CreateOrderRequest request) {
        return toResponse(orderRepository.save(new Order(null, request.product(), request.quantity(), OrderStatus.PENDING)));
    }

    public CancelOrderResponse cancel(Long id) {
        // TODO-APPLIED-02:
        // Busca el pedido mediante OrderRepository.

        // TODO-APPLIED-03:
        // Si no existe, lanza OrderNotFoundException.

        // TODO-APPLIED-04:
        // Cambia el estado a CANCELLED, guarda y devuelve DTO.
        return null;
    }

    private OrderResponse toResponse(Order order) { return new OrderResponse(order.getId(), order.getProduct(), order.getQuantity(), order.getStatus()); }
}
