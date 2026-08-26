package com.securebank.beneficiary.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
public class Beneficiary {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false) private String confirmationId;
    @Column(nullable = false) private String ownerUsername;
    @Column(nullable = false) private String accountNumber;
    @Column(nullable = false) private String alias;
    @Column(nullable = false) private Instant createdAt;
    protected Beneficiary() {}
    public Beneficiary(String confirmationId, String ownerUsername, String accountNumber, String alias, Instant createdAt) { this.confirmationId = confirmationId; this.ownerUsername = ownerUsername; this.accountNumber = accountNumber; this.alias = alias; this.createdAt = createdAt; }
    public String getConfirmationId() { return confirmationId; }
    public String getAccountNumber() { return accountNumber; }
    public String getAlias() { return alias; }
    public Instant getCreatedAt() { return createdAt; }
}
