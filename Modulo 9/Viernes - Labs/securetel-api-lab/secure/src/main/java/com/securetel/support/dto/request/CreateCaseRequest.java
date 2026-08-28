package com.securetel.support.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateCaseRequest(
        @NotNull @Positive Long customerId,
        @NotBlank @Size(min = 10, max = 500) String description
) {
}
