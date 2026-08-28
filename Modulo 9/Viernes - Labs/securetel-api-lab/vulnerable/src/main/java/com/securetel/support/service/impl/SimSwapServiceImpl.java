package com.securetel.support.service.impl;

import com.securetel.support.dto.request.CreateSimSwapRequest;
import com.securetel.support.dto.response.SimSwapResponse;
import com.securetel.support.entity.Customer;
import com.securetel.support.entity.SimSwapRequest;
import com.securetel.support.entity.SimSwapStatus;
import com.securetel.support.entity.SupportCase;
import com.securetel.support.entity.User;
import com.securetel.support.exception.ResourceNotFoundException;
import com.securetel.support.mapper.SupportMapper;
import com.securetel.support.repository.CustomerRepository;
import com.securetel.support.repository.SimSwapRequestRepository;
import com.securetel.support.repository.SupportCaseRepository;
import com.securetel.support.security.AuthenticatedUserProvider;
import com.securetel.support.service.interfaces.SimSwapService;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class SimSwapServiceImpl implements SimSwapService {
    private final SimSwapRequestRepository simSwapRepository;
    private final CustomerRepository customerRepository;
    private final SupportCaseRepository caseRepository;
    private final AuthenticatedUserProvider authenticatedUserProvider;
    private final SupportMapper mapper;

    @Override
    @Transactional
    public SimSwapResponse create(CreateSimSwapRequest request) {
        User currentUser = authenticatedUserProvider.currentUser();
        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found."));
        SupportCase supportCase = caseRepository.findById(request.caseId())
                .orElseThrow(() -> new ResourceNotFoundException("Case not found."));
        long nextId = simSwapRepository.findAll().stream().mapToLong(SimSwapRequest::getId).max().orElse(500L) + 1;
        SimSwapRequest simSwap = SimSwapRequest.builder()
                .id(nextId)
                .customer(customer)
                .supportCase(supportCase)
                .createdBy(currentUser)
                .status(SimSwapStatus.PENDING)
                .createdAt(Instant.now())
                .build();
        return mapper.toResponse(simSwapRepository.save(simSwap));
    }

    @Override
    @Transactional(readOnly = true)
    public SimSwapResponse findById(Long id) {
        return simSwapRepository.findById(id)
                .map(mapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("SIM swap request not found."));
    }

    @Override
    @Transactional
    public SimSwapResponse approve(Long id, String idempotencyKey) {
        User currentUser = authenticatedUserProvider.currentUser();
        log.info("SIM_SWAP_APPROVAL_REQUEST id={} user={}", id, currentUser.getUsername());
        // TODO-LAB-03-REPLAY:
        // Vulnerabilidad intencional:
        // La API permite procesar repetidamente la misma operación crítica.
        // Implementar protección mediante Idempotency-Key.
        SimSwapRequest simSwap = simSwapRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SIM swap request not found."));
        simSwap.approve(currentUser);
        return mapper.toResponse(simSwapRepository.save(simSwap));
    }
}
