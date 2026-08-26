package com.securebank.beneficiary.application;

import com.securebank.beneficiary.api.dto.*;
import com.securebank.beneficiary.domain.Beneficiary;
import com.securebank.beneficiary.infrastructure.BeneficiaryRepository;
import com.securebank.security.replay.ReplayProtectionService;
import com.securebank.user.application.CurrentUserService;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BeneficiaryService {
    private final BeneficiaryRepository beneficiaries; private final CurrentUserService currentUser; private final ReplayProtectionService replayProtectionService;
    public BeneficiaryService(BeneficiaryRepository beneficiaries, CurrentUserService currentUser, ReplayProtectionService replayProtectionService) { this.beneficiaries = beneficiaries; this.currentUser = currentUser; this.replayProtectionService = replayProtectionService; }
    @Transactional
    public BeneficiaryResponse create(String nonce, String timestamp, BeneficiaryRequest request) {
        replayProtectionService.verifyNonce(nonce, timestamp);
        Beneficiary beneficiary = beneficiaries.save(new Beneficiary(UUID.randomUUID().toString(), currentUser.username(), request.accountNumber(), request.alias(), Instant.now()));
        return new BeneficiaryResponse(beneficiary.getConfirmationId(), beneficiary.getAccountNumber(), beneficiary.getAlias(), beneficiary.getCreatedAt());
    }
}
