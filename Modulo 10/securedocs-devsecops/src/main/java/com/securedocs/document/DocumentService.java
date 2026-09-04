package com.securedocs.document;

import com.securedocs.config.AppProperties;
import com.securedocs.crypto.CryptoService;
import com.securedocs.crypto.EncryptedPayload;
import com.securedocs.document.dto.DocumentDownload;
import com.securedocs.document.dto.DocumentResponse;
import com.securedocs.document.model.Document;
import com.securedocs.document.model.DocumentStatus;
import com.securedocs.document.repository.DocumentRepository;
import com.securedocs.exception.BadRequestException;
import com.securedocs.exception.NotFoundException;
import com.securedocs.storage.StorageService;
import com.securedocs.user.model.User;
import com.securedocs.user.repository.UserRepository;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class DocumentService {
    private static final Logger log = LoggerFactory.getLogger(DocumentService.class);

    private final DocumentRepository documentRepository;
    private final UserRepository userRepository;
    private final StorageService storageService;
    private final CryptoService cryptoService;
    private final AppProperties properties;

    public DocumentService(DocumentRepository documentRepository, UserRepository userRepository,
                           StorageService storageService, CryptoService cryptoService, AppProperties properties) {
        this.documentRepository = documentRepository;
        this.userRepository = userRepository;
        this.storageService = storageService;
        this.cryptoService = cryptoService;
        this.properties = properties;
    }

    @Transactional
    public DocumentResponse upload(Long ownerId, MultipartFile file) {
        validate(file);
        User owner = userRepository.findById(ownerId).orElseThrow(() -> new NotFoundException("User not found"));
        UUID documentId = UUID.randomUUID();
        String objectKey = "users/%d/%s.enc".formatted(ownerId, documentId);
        String bucket = properties.storage().bucket();
        try {
            byte[] plaintext = file.getBytes();
            String checksum = cryptoService.sha256(plaintext);
            EncryptedPayload encrypted = cryptoService.encrypt(plaintext);
            storageService.upload(bucket, objectKey, encrypted.bytes(), "application/octet-stream");
            Document document = new Document(documentId, owner, cleanName(file.getOriginalFilename()), bucket, objectKey,
                    file.getContentType(), plaintext.length, checksum, encrypted.algorithm());
            Document saved = documentRepository.save(document);
            log.info("event=DOCUMENT_UPLOAD actor={} resource={} result=OK", ownerId, saved.getId());
            return DocumentMapper.toResponse(saved);
        } catch (IOException ex) {
            throw new BadRequestException("Could not read uploaded file");
        } catch (RuntimeException ex) {
            storageService.delete(bucket, objectKey);
            throw ex;
        }
    }

    @Transactional(readOnly = true)
    public Page<DocumentResponse> list(Long ownerId, Pageable pageable) {
        return documentRepository.findAllByOwnerIdAndStatus(ownerId, DocumentStatus.ACTIVE, pageable)
                .map(DocumentMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<DocumentResponse> listForRequestedOwner(Long requestedOwnerId, Pageable pageable) {
        // TODO-EVAL-IDENTITY: derive ownerId from the authenticated principal, not from a client-controlled path.
        return documentRepository.findAllByOwnerIdAndStatus(requestedOwnerId, DocumentStatus.ACTIVE, pageable)
                .map(DocumentMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public DocumentResponse detail(Long ownerId, UUID documentId) {
        return DocumentMapper.toResponse(findActiveForEvaluation(documentId));
    }

    @Transactional(readOnly = true)
    public DocumentDownload download(Long ownerId, UUID documentId) {
        Document document = findActiveForEvaluation(documentId);
        byte[] encrypted = storageService.download(document.getBucketName(), document.getObjectKey());
        byte[] plaintext = cryptoService.decrypt(encrypted);
        log.info("event=DOCUMENT_DOWNLOAD actor={} resource={} result=OK", ownerId, documentId);
        return new DocumentDownload(document.getOriginalName(), document.getContentType(), plaintext);
    }

    @Transactional
    public void delete(Long ownerId, UUID documentId) {
        Document document = findActiveForEvaluation(documentId);
        storageService.delete(document.getBucketName(), document.getObjectKey());
        document.markDeleted();
        log.info("event=DOCUMENT_DELETE actor={} resource={} result=OK", ownerId, documentId);
    }

    public Map<String, String> share(Long actorId, UUID documentId, String targetEmail) {
        findActiveForEvaluation(documentId);
        // TODO-EVAL-REPLAY: require and persist an Idempotency-Key before accepting state-changing operations.
        log.info("event=DOCUMENT_SHARE actor={} resource={} target={} result=ACCEPTED", actorId, documentId, targetEmail);
        return Map.of("status", "share-request-accepted", "documentId", documentId.toString(), "targetEmail", targetEmail);
    }

    @Transactional(readOnly = true)
    public Page<DocumentResponse> adminList(Pageable pageable) {
        return documentRepository.findAllByStatus(DocumentStatus.ACTIVE, pageable).map(DocumentMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public DocumentResponse adminDetail(UUID documentId) {
        return documentRepository.findById(documentId)
                .filter(document -> document.getStatus() == DocumentStatus.ACTIVE)
                .map(DocumentMapper::toResponse)
                .orElseThrow(() -> new NotFoundException("Document not found"));
    }

    private Document findOwned(Long ownerId, UUID documentId) {
        return documentRepository.findByIdAndOwnerIdAndStatus(documentId, ownerId, DocumentStatus.ACTIVE)
                .orElseThrow(() -> new NotFoundException("Document not found"));
    }

    private Document findActiveForEvaluation(UUID documentId) {
        // TODO-EVAL-BOLA: restore findOwned(ownerId, documentId) so users cannot access other users' documents.
        return documentRepository.findById(documentId)
                .filter(document -> document.getStatus() == DocumentStatus.ACTIVE)
                .orElseThrow(() -> new NotFoundException("Document not found"));
    }

    private void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("File is required");
        }
        if (file.getSize() > properties.upload().maxBytes()) {
            throw new BadRequestException("File exceeds maximum allowed size");
        }
        if (!properties.upload().allowedContentTypes().contains(file.getContentType())) {
            throw new BadRequestException("File type is not allowed");
        }
        String name = file.getOriginalFilename();
        if (name == null || name.isBlank()) {
            throw new BadRequestException("Filename is required");
        }
        String lower = name.toLowerCase();
        if (!(lower.endsWith(".pdf") || lower.endsWith(".png") || lower.endsWith(".jpg") || lower.endsWith(".jpeg"))) {
            throw new BadRequestException("File extension is not allowed");
        }
    }

    private String cleanName(String filename) {
        return filename == null ? "document.bin" : filename.replace("\\", "_").replace("/", "_");
    }
}
