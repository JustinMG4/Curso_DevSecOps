package com.securebank.beneficiary.api.dto;
import jakarta.validation.constraints.NotBlank;
public record BeneficiaryRequest(@NotBlank String accountNumber, @NotBlank String alias) {}
