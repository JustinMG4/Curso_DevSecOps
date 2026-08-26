package com.securebank.transfer.api.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record TransferRequest(@NotBlank String sourceAccount, @NotBlank String destinationAccount, @NotNull @DecimalMin("0.01") BigDecimal amount) {}
