package com.securebank.transfer.infrastructure;

import com.securebank.transfer.domain.Transfer;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransferRepository extends JpaRepository<Transfer, Long> {
    Optional<Transfer> findByTransactionId(String transactionId);
}
