package com.securebank.transfer.application;

import com.securebank.account.application.AccountService;
import com.securebank.account.domain.*;
import com.securebank.account.infrastructure.*;
import com.securebank.common.exception.domain.AccountNotFoundException;
import com.securebank.transfer.api.dto.*;
import com.securebank.transfer.domain.*;
import com.securebank.transfer.domain.IdempotencyRecord;
import com.securebank.transfer.infrastructure.TransferRepository;
import com.securebank.transfer.mapper.TransferMapper;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransferService {
    private final AccountService accountService; private final AccountRepository accounts; private final TransactionRepository transactions; private final TransferRepository transfers; private final TransferMapper mapper; private final IdempotencyService idempotencyService;
    public TransferService(AccountService accountService, AccountRepository accounts, TransactionRepository transactions, TransferRepository transfers, TransferMapper mapper, IdempotencyService idempotencyService) { this.accountService = accountService; this.accounts = accounts; this.transactions = transactions; this.transfers = transfers; this.mapper = mapper; this.idempotencyService = idempotencyService; }
    @Transactional
    public synchronized TransferResponse transfer(String idempotencyKey, TransferRequest request) {
        // FIX-WED-03: Idempotency-Key guarda fingerprint y resultado en H2 bajo transaccion.
        java.util.Optional<IdempotencyRecord> existing = idempotencyService.existing(idempotencyKey, request);
        if (existing.isPresent()) {
            Transfer previous = transfers.findByTransactionId(existing.get().getTransactionId()).orElseThrow(() -> new IllegalStateException("Idempotency result missing"));
            return mapper.toResponse(previous);
        }
        Account source = accountService.ownedAccount(request.sourceAccount());
        Account destination = accounts.findByAccountNumber(request.destinationAccount()).orElseThrow(() -> new AccountNotFoundException("Destination account not found"));
        if (source.getAccountNumber().equals(destination.getAccountNumber())) throw new IllegalArgumentException("Source and destination must differ");
        accountService.ensureSufficientFunds(source, request.amount());
        source.debit(request.amount()); destination.credit(request.amount());
        Transfer transfer = transfers.save(Transfer.builder().source(source).destination(destination).amount(request.amount()).createdAt(Instant.now()).build());
        idempotencyService.save(idempotencyKey, request, transfer.getTransactionId());
        transactions.save(new TransactionEntry(source.getAccountNumber(), "Transfer to " + destination.getAccountNumber(), request.amount().negate(), Instant.now()));
        transactions.save(new TransactionEntry(destination.getAccountNumber(), "Transfer from " + source.getAccountNumber(), request.amount(), Instant.now()));
        return mapper.toResponse(transfer);
    }
}
