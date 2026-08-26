package com.securebank.beneficiary.api;

import com.securebank.beneficiary.api.dto.*;
import com.securebank.beneficiary.application.BeneficiaryService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/beneficiaries")
public class BeneficiaryController {
    private final BeneficiaryService beneficiaryService;
    public BeneficiaryController(BeneficiaryService beneficiaryService) { this.beneficiaryService = beneficiaryService; }
    @PreAuthorize("hasAuthority('SCOPE_beneficiaries.create')")
    @PostMapping
    public ResponseEntity<BeneficiaryResponse> create(@RequestHeader(name = "X-Nonce", required = false) String nonce, @RequestHeader(name = "X-Timestamp", required = false) String timestamp, @Valid @RequestBody BeneficiaryRequest request) {
        return ResponseEntity.ok(beneficiaryService.create(nonce, timestamp, request));
    }
}
