package com.securedocs.document.model;

import com.securedocs.user.model.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "documents")
public class Document {
    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Column(name = "original_name", nullable = false)
    private String originalName;

    @Column(name = "bucket_name", nullable = false, length = 100)
    private String bucketName;

    @Column(name = "object_key", nullable = false, unique = true, length = 500)
    private String objectKey;

    @Column(name = "content_type", nullable = false, length = 120)
    private String contentType;

    @Column(name = "size_bytes", nullable = false)
    private long sizeBytes;

    @Column(name = "checksum_sha256", length = 64)
    private String checksumSha256;

    @Column(name = "encryption_algorithm", length = 50)
    private String encryptionAlgorithm;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private DocumentStatus status;

    @Column(name = "created_at", insertable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private OffsetDateTime updatedAt;

    protected Document() {}

    public Document(UUID id, User owner, String originalName, String bucketName, String objectKey,
                    String contentType, long sizeBytes, String checksumSha256, String encryptionAlgorithm) {
        this.id = id;
        this.owner = owner;
        this.originalName = originalName;
        this.bucketName = bucketName;
        this.objectKey = objectKey;
        this.contentType = contentType;
        this.sizeBytes = sizeBytes;
        this.checksumSha256 = checksumSha256;
        this.encryptionAlgorithm = encryptionAlgorithm;
        this.status = DocumentStatus.ACTIVE;
    }

    public UUID getId() { return id; }
    public User getOwner() { return owner; }
    public String getOriginalName() { return originalName; }
    public String getBucketName() { return bucketName; }
    public String getObjectKey() { return objectKey; }
    public String getContentType() { return contentType; }
    public long getSizeBytes() { return sizeBytes; }
    public String getChecksumSha256() { return checksumSha256; }
    public String getEncryptionAlgorithm() { return encryptionAlgorithm; }
    public DocumentStatus getStatus() { return status; }
    public OffsetDateTime getCreatedAt() { return createdAt; }

    public void markDeleted() {
        this.status = DocumentStatus.DELETED;
    }
}
