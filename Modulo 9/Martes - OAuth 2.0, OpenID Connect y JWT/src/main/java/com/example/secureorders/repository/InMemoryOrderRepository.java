package com.example.secureorders.repository;

import com.example.secureorders.domain.Order;
import com.example.secureorders.domain.OrderStatus;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryOrderRepository implements OrderRepository {
    private final Map<Long, Order> orders = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(2);

    public InMemoryOrderRepository() {
        orders.put(1L, new Order(1L, "Laptop", 2, OrderStatus.PENDING));
        orders.put(2L, new Order(2L, "Teclado", 1, OrderStatus.PENDING));
    }

    @Override
    public List<Order> findAll() {
        return new ArrayList<>(orders.values()).stream()
                .sorted(Comparator.comparing(Order::getId))
                .toList();
    }

    @Override
    public Optional<Order> findById(Long id) {
        return Optional.ofNullable(orders.get(id));
    }

    @Override
    public Order save(Order order) {
        Long id = order.getId() == null ? sequence.incrementAndGet() : order.getId();
        Order saved = new Order(id, order.getProduct(), order.getQuantity(), order.getStatus());
        orders.put(id, saved);
        return saved;
    }
}
