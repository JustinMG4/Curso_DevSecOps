package com.securedocs.document.repository;

import com.securedocs.document.model.Document;
import com.securedocs.document.model.DocumentStatus;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentRepository extends JpaRepository<Document, UUID> {
    Optional<Document> findByIdAndOwnerIdAndStatus(UUID id, Long ownerId, DocumentStatus status);
    Page<Document> findAllByOwnerIdAndStatus(Long ownerId, DocumentStatus status, Pageable pageable);
    Page<Document> findAllByStatus(DocumentStatus status, Pageable pageable);
}
