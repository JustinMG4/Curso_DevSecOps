package com.securebank.account.application;

import com.securebank.account.api.dto.TransactionResponse;
import com.securebank.account.domain.Account;
import com.securebank.account.infrastructure.*;
import com.securebank.common.exception.domain.*;
import com.securebank.user.application.CurrentUserService;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {
    private final AccountRepository accounts;
    private final TransactionRepository transactions;
    private final CurrentUserService currentUser;
    public AccountService(AccountRepository accounts, TransactionRepository transactions, CurrentUserService currentUser) { this.accounts = accounts; this.transactions = transactions; this.currentUser = currentUser; }
    @Transactional(readOnly = true)
    public List<TransactionResponse> transactions(String accountNumber) {
        Account account = accounts.findByAccountNumber(accountNumber).orElseThrow(() -> new AccountNotFoundException("Account not found"));
        ensureOwner(account);
        return transactions.findByAccountNumberOrderByCreatedAtDesc(accountNumber).stream().map(t -> new TransactionResponse(t.getAccountNumber(), t.getDescription(), t.getAmount(), t.getCreatedAt())).toList();
    }
    public Account ownedAccount(String accountNumber) {
        Account account = accounts.findByAccountNumber(accountNumber).orElseThrow(() -> new AccountNotFoundException("Account not found"));
        ensureOwner(account);
        return account;
    }
    public void ensureSufficientFunds(Account account, BigDecimal amount) {
        if (account.getBalance().compareTo(amount) < 0) throw new InsufficientBalanceException("Insufficient balance");
    }
    private void ensureOwner(Account account) {
        if (!account.getOwnerUsername().equals(currentUser.username())) throw new ForbiddenAccountAccessException("Account does not belong to current user");
    }
}
