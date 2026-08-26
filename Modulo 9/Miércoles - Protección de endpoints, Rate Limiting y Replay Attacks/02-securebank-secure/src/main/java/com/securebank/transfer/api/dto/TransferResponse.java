package com.securebank.transfer.api.dto;

import com.securebank.transfer.domain.TransferStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

public record TransferResponse(String transactionId, String sourceAccount, String destinationAccount, BigDecimal amount, TransferStatus status, Instant createdAt) {
    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private String transactionId; private String sourceAccount; private String destinationAccount; private BigDecimal amount; private TransferStatus status; private Instant createdAt;
        public Builder transactionId(String transactionId) { this.transactionId = transactionId; return this; }
        public Builder sourceAccount(String sourceAccount) { this.sourceAccount = sourceAccount; return this; }
        public Builder destinationAccount(String destinationAccount) { this.destinationAccount = destinationAccount; return this; }
        public Builder amount(BigDecimal amount) { this.amount = amount; return this; }
        public Builder status(TransferStatus status) { this.status = status; return this; }
        public Builder createdAt(Instant createdAt) { this.createdAt = createdAt; return this; }
        public TransferResponse build() { return new TransferResponse(Objects.requireNonNull(transactionId), Objects.requireNonNull(sourceAccount), Objects.requireNonNull(destinationAccount), Objects.requireNonNull(amount), Objects.requireNonNull(status), Objects.requireNonNull(createdAt)); }
    }
}
