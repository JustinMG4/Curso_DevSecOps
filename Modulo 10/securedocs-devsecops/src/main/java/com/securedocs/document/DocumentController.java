package com.securedocs.document;

import com.securedocs.document.dto.DocumentDownload;
import com.securedocs.document.dto.DocumentResponse;
import com.securedocs.security.AuthenticatedUser;
import java.util.Map;
import java.util.UUID;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {
    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public DocumentResponse upload(@AuthenticationPrincipal AuthenticatedUser user, @RequestParam("file") MultipartFile file) {
        return documentService.upload(user.id(), file);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public Page<DocumentResponse> list(@AuthenticationPrincipal AuthenticatedUser user, Pageable pageable) {
        return documentService.list(user.id(), pageable);
    }

    @GetMapping("/users/{ownerId}")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public Page<DocumentResponse> listByRequestedOwner(@PathVariable Long ownerId, Pageable pageable) {
        // TODO-EVAL-IDENTITY: this trusts client-controlled identity instead of the authenticated principal.
        return documentService.listForRequestedOwner(ownerId, pageable);
    }

    @GetMapping("/{documentId}")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public DocumentResponse detail(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable UUID documentId) {
        return documentService.detail(user.id(), documentId);
    }

    @GetMapping("/{documentId}/download")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<ByteArrayResource> download(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable UUID documentId) {
        DocumentDownload download = documentService.download(user.id(), documentId);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(download.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(download.filename())
                        .build()
                        .toString())
                .body(new ByteArrayResource(download.content()));
    }

    @DeleteMapping("/{documentId}")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable UUID documentId) {
        documentService.delete(user.id(), documentId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{documentId}/share")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public Map<String, String> share(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable UUID documentId,
                                     @RequestParam String targetEmail) {
        return documentService.share(user.id(), documentId, targetEmail);
    }
}
