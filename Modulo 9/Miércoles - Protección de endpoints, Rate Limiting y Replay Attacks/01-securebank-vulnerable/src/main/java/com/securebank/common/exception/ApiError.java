package com.securebank.common.exception;

import java.time.Instant;
import java.util.Objects;

public record ApiError(String code, String message, Instant timestamp, String path) {
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String code;
        private String message;
        private Instant timestamp;
        private String path;

        public Builder code(String code) { this.code = code; return this; }
        public Builder message(String message) { this.message = message; return this; }
        public Builder timestamp(Instant timestamp) { this.timestamp = timestamp; return this; }
        public Builder path(String path) { this.path = path; return this; }

        public ApiError build() {
            return new ApiError(Objects.requireNonNull(code), Objects.requireNonNull(message), timestamp == null ? Instant.now() : timestamp, path);
        }
    }
}
