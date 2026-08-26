package com.securebank.report.api.dto;
import java.time.Instant;
public record ReportResponse(String requestId, String accountNumber, String status, Instant generatedAt) {}
