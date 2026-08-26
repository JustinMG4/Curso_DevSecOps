package com.securebank.config;

import com.securebank.account.domain.*;
import com.securebank.account.infrastructure.*;
import com.securebank.user.infrastructure.*;
import java.math.BigDecimal;
import java.time.Instant;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner seed(AppUserRepository users, AccountRepository accounts, TransactionRepository transactions, PasswordEncoder encoder) {
        return args -> {
            if (users.count() > 0) return;
            String scopes = "accounts.read reports.generate transfers.create password.reset beneficiaries.create";
            users.save(new AppUser("alice", encoder.encode("Alice123!"), scopes));
            users.save(new AppUser("bob", encoder.encode("Bob123!"), scopes));
            accounts.save(Account.builder().accountNumber("ACC-100").ownerUsername("alice").balance(new BigDecimal("1000.00")).build());
            accounts.save(Account.builder().accountNumber("ACC-200").ownerUsername("bob").balance(new BigDecimal("500.00")).build());
            transactions.save(new TransactionEntry("ACC-100", "Opening balance", new BigDecimal("1000.00"), Instant.now().minusSeconds(3600)));
            transactions.save(new TransactionEntry("ACC-200", "Opening balance", new BigDecimal("500.00"), Instant.now().minusSeconds(3600)));
        };
    }
}
