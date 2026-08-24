package com.devsecops.apisecuritylab.document;

import com.devsecops.apisecuritylab.exception.ResourceNotFoundException;
import com.devsecops.apisecuritylab.security.UserPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class DocumentService {
    private final DocumentRepository documentRepository;

    public DocumentService(DocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    /* INTENTIONALLY VULNERABLE: finds only by documentId and ignores object ownership. */
    public Document getDocumentVulnerable(Long documentId) {
        return documentRepository.findById(documentId).orElseThrow(() -> new ResourceNotFoundException("Resource not found"));
    }

    public Document getDocumentSecure(Long documentId, Authentication authentication) {
        Long authenticatedUserId = ((UserPrincipal) authentication.getPrincipal()).userId();
        return documentRepository.findByIdAndOwnerId(documentId, authenticatedUserId)
            .orElseThrow(() -> new ResourceNotFoundException("Resource not found"));
    }
}
