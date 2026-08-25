package com.example.secureorders.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record CreateOrderRequest(
        @NotBlank(message = "El producto es obligatorio")
        String product,

        @Positive(message = "La cantidad debe ser mayor que 0")
        Integer quantity
) {
}
