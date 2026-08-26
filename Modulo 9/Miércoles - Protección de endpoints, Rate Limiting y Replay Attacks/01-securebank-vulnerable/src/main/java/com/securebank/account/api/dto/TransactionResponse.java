package com.securebank.account.api.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record TransactionResponse(String accountNumber, String description, BigDecimal amount, Instant createdAt) {}
