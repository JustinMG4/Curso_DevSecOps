package com.securetel.support.repository;

import com.securetel.support.entity.SupportCase;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupportCaseRepository extends JpaRepository<SupportCase, Long> {
    List<SupportCase> findByAssignedAgentId(Long agentId);
    Optional<SupportCase> findByIdAndAssignedAgentId(Long id, Long agentId);
}
