package com.securetel.support.dto.response;

import java.time.Instant;

public record SimSwapResponse(
        Long id,
        Long customerId,
        Long caseId,
        String createdBy,
        String approvedBy,
        String status,
        Instant createdAt,
        Instant approvedAt
) {
}
