package com.securetel.support.repository;

import com.securetel.support.entity.ProcessedRequest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessedRequestRepository extends JpaRepository<ProcessedRequest, Long> {
    boolean existsByIdempotencyKey(String idempotencyKey);
}
