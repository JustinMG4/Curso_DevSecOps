package com.securetel.support.dto.request;

// TODO-LAB-05-VALIDATION:
// Vulnerabilidad intencional:
// El request acepta datos sintácticamente inválidos.
// Agregar Bean Validation y @Valid.
public record CreateCaseRequest(
        Long customerId,
        String description
) {
}
