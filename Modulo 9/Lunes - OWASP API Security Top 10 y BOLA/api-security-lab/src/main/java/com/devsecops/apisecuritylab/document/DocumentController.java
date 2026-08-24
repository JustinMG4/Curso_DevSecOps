package com.devsecops.apisecuritylab.document;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {
    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @GetMapping("/{documentId}")
    public Document getDocumentVulnerable(@PathVariable Long documentId) {
        return documentService.getDocumentVulnerable(documentId);
    }

    @GetMapping("/secure/{documentId}")
    public Document getDocumentSecure(@PathVariable Long documentId, Authentication authentication) {
        return documentService.getDocumentSecure(documentId, authentication);
    }
}
