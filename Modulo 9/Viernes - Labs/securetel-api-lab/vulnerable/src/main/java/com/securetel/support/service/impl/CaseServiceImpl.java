package com.securetel.support.service.impl;

import com.securetel.support.dto.request.CreateCaseRequest;
import com.securetel.support.dto.response.CaseResponse;
import com.securetel.support.entity.CaseStatus;
import com.securetel.support.entity.Customer;
import com.securetel.support.entity.SupportCase;
import com.securetel.support.entity.User;
import com.securetel.support.exception.ResourceNotFoundException;
import com.securetel.support.mapper.SupportMapper;
import com.securetel.support.repository.CustomerRepository;
import com.securetel.support.repository.SupportCaseRepository;
import com.securetel.support.security.AuthenticatedUserProvider;
import com.securetel.support.service.interfaces.CaseService;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CaseServiceImpl implements CaseService {
    private final SupportCaseRepository caseRepository;
    private final CustomerRepository customerRepository;
    private final AuthenticatedUserProvider authenticatedUserProvider;
    private final SupportMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public CaseResponse findById(Long caseId) {
        User currentUser = authenticatedUserProvider.currentUser();
        // TODO-LAB-01-BOLA:
        // Vulnerabilidad intencional:
        // Estamos recuperando el recurso únicamente por ID.
        // Un agente autenticado puede consultar el caseId de otro agente.
        // Corregir validando ownership con el usuario autenticado.
        SupportCase supportCase = caseRepository.findById(caseId)
                .orElseThrow(() -> new ResourceNotFoundException("Case not found."));
        log.info("CASE_ACCESSED caseId={} user={}", caseId, currentUser.getUsername());
        return mapper.toResponse(supportCase);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CaseResponse> findMyCases() {
        User currentUser = authenticatedUserProvider.currentUser();
        return caseRepository.findByAssignedAgentId(currentUser.getId()).stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public CaseResponse create(CreateCaseRequest request) {
        User currentUser = authenticatedUserProvider.currentUser();
        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found."));
        long nextId = caseRepository.findAll().stream().mapToLong(SupportCase::getId).max().orElse(100L) + 1;
        SupportCase supportCase = SupportCase.builder()
                .id(nextId)
                .customer(customer)
                .assignedAgent(currentUser)
                .description(request.description())
                .status(CaseStatus.OPEN)
                .createdAt(Instant.now())
                .build();
        return mapper.toResponse(caseRepository.save(supportCase));
    }
}
