package com.example.secureorders.dto;

import com.example.secureorders.domain.OrderStatus;

public record CancelOrderResponse(Long id, OrderStatus status, String message) {
}
