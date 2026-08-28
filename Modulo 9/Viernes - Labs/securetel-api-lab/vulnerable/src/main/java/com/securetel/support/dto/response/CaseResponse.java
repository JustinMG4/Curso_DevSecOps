package com.securetel.support.dto.response;

import java.time.Instant;

public record CaseResponse(
        Long id,
        Long customerId,
        String customerName,
        Long assignedAgentId,
        String assignedAgentUsername,
        String description,
        String status,
        Instant createdAt
) {
}
