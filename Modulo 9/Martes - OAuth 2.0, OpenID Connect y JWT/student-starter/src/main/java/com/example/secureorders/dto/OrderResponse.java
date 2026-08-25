package com.example.secureorders.dto;

import com.example.secureorders.domain.OrderStatus;

public record OrderResponse(Long id, String product, Integer quantity, OrderStatus status) { }
