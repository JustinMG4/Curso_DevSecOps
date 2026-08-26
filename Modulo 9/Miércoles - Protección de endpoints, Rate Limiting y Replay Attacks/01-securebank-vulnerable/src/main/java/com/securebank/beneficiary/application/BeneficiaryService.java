package com.securebank.beneficiary.application;

import com.securebank.beneficiary.api.dto.*;
import com.securebank.beneficiary.domain.Beneficiary;
import com.securebank.beneficiary.infrastructure.BeneficiaryRepository;
import com.securebank.user.application.CurrentUserService;
import java.time.Instant;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BeneficiaryService {
    private static final Logger log = LoggerFactory.getLogger(BeneficiaryService.class);
    private final BeneficiaryRepository beneficiaries; private final CurrentUserService currentUser;
    public BeneficiaryService(BeneficiaryRepository beneficiaries, CurrentUserService currentUser) { this.beneficiaries = beneficiaries; this.currentUser = currentUser; }
    @Transactional
    public BeneficiaryResponse create(String nonce, String timestamp, BeneficiaryRequest request) {
        // TODO-WED-05: Esta operacion no valida frescura ni unicidad.
        log.info("REPLAY_NONCE nonce={} status=IGNORED_VULNERABLE action=CREATE_BENEFICIARY", nonce);
        Beneficiary beneficiary = beneficiaries.save(new Beneficiary(UUID.randomUUID().toString(), currentUser.username(), request.accountNumber(), request.alias(), Instant.now()));
        return new BeneficiaryResponse(beneficiary.getConfirmationId(), beneficiary.getAccountNumber(), beneficiary.getAlias(), beneficiary.getCreatedAt());
    }
}
