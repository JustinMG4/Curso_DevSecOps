package com.securedocs.document.dto;

import com.securedocs.document.model.DocumentStatus;
import java.time.OffsetDateTime;
import java.util.UUID;

public record DocumentResponse(
        UUID id,
        String originalName,
        String contentType,
        long sizeBytes,
        String checksumSha256,
        String encryptionAlgorithm,
        String bucketName,
        String objectKey,
        DocumentStatus status,
        OffsetDateTime createdAt) {}
