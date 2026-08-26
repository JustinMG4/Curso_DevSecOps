package com.securebank.beneficiary.api.dto;
import java.time.Instant;
public record BeneficiaryResponse(String confirmationId, String accountNumber, String alias, Instant createdAt) {}
