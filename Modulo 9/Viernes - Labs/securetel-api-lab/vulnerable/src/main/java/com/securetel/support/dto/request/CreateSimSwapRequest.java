package com.securetel.support.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateSimSwapRequest(
        @NotNull @Positive Long customerId,
        @NotNull @Positive Long caseId
) {
}
