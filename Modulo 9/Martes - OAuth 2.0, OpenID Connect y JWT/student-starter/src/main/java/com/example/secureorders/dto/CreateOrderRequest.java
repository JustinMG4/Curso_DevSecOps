package com.example.secureorders.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateOrderRequest(
        @NotBlank(message = "El producto es obligatorio")
        String product,

        // TODO-TUE-03:
        // Agrega la validación necesaria para impedir cantidades iguales o menores a cero.
        Integer quantity
) {
}
