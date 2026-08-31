package com.securedocs.exception;

import java.time.OffsetDateTime;

public record ApiError(OffsetDateTime timestamp, int status, String code, String message, String correlationId) {}
