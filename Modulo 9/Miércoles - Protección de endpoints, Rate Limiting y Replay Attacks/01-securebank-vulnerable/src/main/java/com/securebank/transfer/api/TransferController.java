package com.securebank.transfer.api;

import com.securebank.transfer.api.dto.*;
import com.securebank.transfer.application.TransferService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transfers")
public class TransferController {
    private final TransferService transferService;
    public TransferController(TransferService transferService) { this.transferService = transferService; }
    @PreAuthorize("hasAuthority('SCOPE_transfers.create')")
    @PostMapping
    public ResponseEntity<TransferResponse> transfer(@RequestHeader(name = "Idempotency-Key", required = false) String idempotencyKey, @Valid @RequestBody TransferRequest request) {
        return ResponseEntity.ok(transferService.transfer(idempotencyKey, request));
    }
}
