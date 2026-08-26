package com.securebank.account.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.Objects;

@Entity
public class Account {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String accountNumber;
    @Column(nullable = false)
    private String ownerUsername;
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;

    protected Account() {}
    private Account(Builder builder) { this.accountNumber = builder.accountNumber; this.ownerUsername = builder.ownerUsername; this.balance = builder.balance; }
    public static Builder builder() { return new Builder(); }
    public Long getId() { return id; }
    public String getAccountNumber() { return accountNumber; }
    public String getOwnerUsername() { return ownerUsername; }
    public BigDecimal getBalance() { return balance; }
    public void debit(BigDecimal amount) { balance = balance.subtract(amount); }
    public void credit(BigDecimal amount) { balance = balance.add(amount); }
    public static class Builder {
        private String accountNumber; private String ownerUsername; private BigDecimal balance;
        public Builder accountNumber(String accountNumber) { this.accountNumber = accountNumber; return this; }
        public Builder ownerUsername(String ownerUsername) { this.ownerUsername = ownerUsername; return this; }
        public Builder balance(BigDecimal balance) { this.balance = balance; return this; }
        public Account build() { Objects.requireNonNull(accountNumber); Objects.requireNonNull(ownerUsername); Objects.requireNonNull(balance); return new Account(this); }
    }
}
