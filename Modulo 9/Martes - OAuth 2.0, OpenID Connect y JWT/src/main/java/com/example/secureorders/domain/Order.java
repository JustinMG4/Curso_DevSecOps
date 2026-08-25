package com.example.secureorders.domain;

public class Order {
    private final Long id;
    private final String product;
    private final Integer quantity;
    private OrderStatus status;

    public Order(Long id, String product, Integer quantity, OrderStatus status) {
        this.id = id;
        this.product = product;
        this.quantity = quantity;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public String getProduct() {
        return product;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void cancel() {
        this.status = OrderStatus.CANCELLED;
    }
}
