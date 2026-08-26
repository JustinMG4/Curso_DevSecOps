package com.securebank.transfer.domain;

import com.securebank.account.domain.Account;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

@Entity
public class Transfer {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String transactionId;
    @ManyToOne(optional = false) private Account source;
    @ManyToOne(optional = false) private Account destination;
    @Column(nullable = false, precision = 19, scale = 2) private BigDecimal amount;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private TransferStatus status;
    @Column(nullable = false) private Instant createdAt;
    protected Transfer() {}
    private Transfer(Builder builder) { transactionId = builder.transactionId; source = builder.source; destination = builder.destination; amount = builder.amount; status = builder.status; createdAt = builder.createdAt; }
    public static Builder builder() { return new Builder(); }
    public String getTransactionId() { return transactionId; }
    public Account getSource() { return source; }
    public Account getDestination() { return destination; }
    public BigDecimal getAmount() { return amount; }
    public TransferStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public static class Builder {
        private String transactionId; private Account source; private Account destination; private BigDecimal amount; private TransferStatus status; private Instant createdAt;
        public Builder transactionId(String transactionId) { this.transactionId = transactionId; return this; }
        public Builder source(Account source) { this.source = source; return this; }
        public Builder destination(Account destination) { this.destination = destination; return this; }
        public Builder amount(BigDecimal amount) { this.amount = amount; return this; }
        public Builder status(TransferStatus status) { this.status = status; return this; }
        public Builder createdAt(Instant createdAt) { this.createdAt = createdAt; return this; }
        public Transfer build() { Objects.requireNonNull(source); Objects.requireNonNull(destination); Objects.requireNonNull(amount); if (amount.signum() <= 0) throw new IllegalArgumentException("Amount must be positive"); if (createdAt == null) createdAt = Instant.now(); if (status == null) status = TransferStatus.COMPLETED; if (transactionId == null) transactionId = java.util.UUID.randomUUID().toString(); return new Transfer(this); }
    }
}
