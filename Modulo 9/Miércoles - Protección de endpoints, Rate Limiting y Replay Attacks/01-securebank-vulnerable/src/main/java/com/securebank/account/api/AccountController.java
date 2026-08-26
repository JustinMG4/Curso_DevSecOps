package com.securebank.account.api;

import com.securebank.account.api.dto.TransactionResponse;
import com.securebank.account.application.AccountService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {
    private final AccountService accountService;
    public AccountController(AccountService accountService) { this.accountService = accountService; }
    @PreAuthorize("hasAuthority('SCOPE_accounts.read')")
    @GetMapping("/{accountId}/transactions")
    public ResponseEntity<List<TransactionResponse>> transactions(@PathVariable String accountId) {
        return ResponseEntity.ok(accountService.transactions(accountId));
    }
}
