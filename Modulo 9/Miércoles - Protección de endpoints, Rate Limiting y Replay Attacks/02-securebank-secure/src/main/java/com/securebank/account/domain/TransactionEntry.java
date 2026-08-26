package com.securebank.account.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
public class TransactionEntry {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String accountNumber;
    @Column(nullable = false)
    private String description;
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;
    @Column(nullable = false)
    private Instant createdAt;
    protected TransactionEntry() {}
    public TransactionEntry(String accountNumber, String description, BigDecimal amount, Instant createdAt) { this.accountNumber = accountNumber; this.description = description; this.amount = amount; this.createdAt = createdAt; }
    public String getAccountNumber() { return accountNumber; }
    public String getDescription() { return description; }
    public BigDecimal getAmount() { return amount; }
    public Instant getCreatedAt() { return createdAt; }
}
