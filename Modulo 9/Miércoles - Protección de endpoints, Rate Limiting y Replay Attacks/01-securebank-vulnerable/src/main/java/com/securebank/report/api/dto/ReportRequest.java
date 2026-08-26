package com.securebank.report.api.dto;
import jakarta.validation.constraints.NotBlank;
public record ReportRequest(@NotBlank String accountNumber) {}
