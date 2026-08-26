package com.securebank.transfer.application;

import com.securebank.account.application.AccountService;
import com.securebank.account.domain.*;
import com.securebank.account.infrastructure.*;
import com.securebank.common.exception.domain.AccountNotFoundException;
import com.securebank.transfer.api.dto.*;
import com.securebank.transfer.domain.*;
import com.securebank.transfer.infrastructure.TransferRepository;
import com.securebank.transfer.mapper.TransferMapper;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransferService {
    private static final Logger log = LoggerFactory.getLogger(TransferService.class);
    private final AccountService accountService; private final AccountRepository accounts; private final TransactionRepository transactions; private final TransferRepository transfers; private final TransferMapper mapper;
    public TransferService(AccountService accountService, AccountRepository accounts, TransactionRepository transactions, TransferRepository transfers, TransferMapper mapper) { this.accountService = accountService; this.accounts = accounts; this.transactions = transactions; this.transfers = transfers; this.mapper = mapper; }
    @Transactional
    public TransferResponse transfer(String idempotencyKey, TransferRequest request) {
        // TODO-WED-03: Esta operacion no tiene proteccion de idempotencia. Una solicitud repetida produce nuevamente el efecto financiero.
        log.info("IDEMPOTENCY key={} status=IGNORED_VULNERABLE action=EXECUTE_TRANSFER", idempotencyKey);
        Account source = accountService.ownedAccount(request.sourceAccount());
        Account destination = accounts.findByAccountNumber(request.destinationAccount()).orElseThrow(() -> new AccountNotFoundException("Destination account not found"));
        if (source.getAccountNumber().equals(destination.getAccountNumber())) throw new IllegalArgumentException("Source and destination must differ");
        accountService.ensureSufficientFunds(source, request.amount());
        source.debit(request.amount()); destination.credit(request.amount());
        Transfer transfer = transfers.save(Transfer.builder().source(source).destination(destination).amount(request.amount()).createdAt(Instant.now()).build());
        log.info("TRANSFER_EXECUTED transactionId={} idempotencyKey={} effect=DEBIT_APPLIED", transfer.getTransactionId(), idempotencyKey);
        transactions.save(new TransactionEntry(source.getAccountNumber(), "Transfer to " + destination.getAccountNumber(), request.amount().negate(), Instant.now()));
        transactions.save(new TransactionEntry(destination.getAccountNumber(), "Transfer from " + source.getAccountNumber(), request.amount(), Instant.now()));
        return mapper.toResponse(transfer);
    }
}
