package com.securebank.transfer.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "idempotency_record", uniqueConstraints = @UniqueConstraint(name = "uk_idempotency_key", columnNames = "idempotencyKey"))
public class IdempotencyRecord {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false) private String idempotencyKey;
    @Column(nullable = false, length = 128) private String fingerprint;
    @Column(nullable = false) private String transactionId;
    @Column(nullable = false) private Instant createdAt;
    protected IdempotencyRecord() {}
    public IdempotencyRecord(String idempotencyKey, String fingerprint, String transactionId, Instant createdAt) { this.idempotencyKey = idempotencyKey; this.fingerprint = fingerprint; this.transactionId = transactionId; this.createdAt = createdAt; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public String getFingerprint() { return fingerprint; }
    public String getTransactionId() { return transactionId; }
}
