package com.example.secureorders.service;

import com.example.secureorders.domain.Order;
import com.example.secureorders.domain.OrderStatus;
import com.example.secureorders.dto.CancelOrderResponse;
import com.example.secureorders.dto.CreateOrderRequest;
import com.example.secureorders.dto.OrderResponse;
import com.example.secureorders.exception.OrderNotFoundException;
import com.example.secureorders.repository.OrderRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class OrderService {
    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public List<OrderResponse> findAll() {
        return orderRepository.findAll().stream().map(this::toResponse).toList();
    }

    public OrderResponse create(CreateOrderRequest request) {
        Order order = new Order(null, request.product(), request.quantity(), OrderStatus.PENDING);
        return toResponse(orderRepository.save(order));
    }

    public CancelOrderResponse cancel(Long id) {
        Order order = orderRepository.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
        order.cancel();
        Order saved = orderRepository.save(order);
        return new CancelOrderResponse(saved.getId(), saved.getStatus(), "Pedido cancelado");
    }

    private OrderResponse toResponse(Order order) {
        return new OrderResponse(order.getId(), order.getProduct(), order.getQuantity(), order.getStatus());
    }
}
