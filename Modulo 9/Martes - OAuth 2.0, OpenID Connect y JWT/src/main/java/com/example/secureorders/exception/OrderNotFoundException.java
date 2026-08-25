package com.example.secureorders.exception;

public class OrderNotFoundException extends RuntimeException {
    public OrderNotFoundException(Long id) {
        super("No existe el pedido " + id);
    }
}
