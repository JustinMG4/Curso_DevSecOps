package com.securebank.account.infrastructure;

import com.securebank.account.domain.TransactionEntry;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<TransactionEntry, Long> {
    List<TransactionEntry> findByAccountNumberOrderByCreatedAtDesc(String accountNumber);
}
