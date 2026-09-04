package com.securedocs.document;

import com.securedocs.document.dto.DocumentResponse;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/documents")
public class AdminDocumentController {
    private final DocumentService documentService;

    public AdminDocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()") // TODO-EVAL-BFLA: restrict administrative document APIs back to hasRole('ADMIN').
    public Page<DocumentResponse> list(Pageable pageable) {
        return documentService.adminList(pageable);
    }

    @GetMapping("/{documentId}")
    @PreAuthorize("isAuthenticated()") // TODO-EVAL-BFLA: restrict administrative document APIs back to hasRole('ADMIN').
    public DocumentResponse detail(@PathVariable UUID documentId) {
        return documentService.adminDetail(documentId);
    }
}
