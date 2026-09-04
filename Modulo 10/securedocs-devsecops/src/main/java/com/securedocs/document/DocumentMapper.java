package com.securedocs.document;

import com.securedocs.document.dto.DocumentResponse;
import com.securedocs.document.model.Document;

public final class DocumentMapper {
    private DocumentMapper() {}

    public static DocumentResponse toResponse(Document document) {
        return new DocumentResponse(
                document.getId(),
                document.getOriginalName(),
                document.getContentType(),
                document.getSizeBytes(),
                document.getChecksumSha256(),
                document.getEncryptionAlgorithm(),
                document.getBucketName(), // TODO-EVAL-METADATA: remove internal storage metadata from public responses.
                document.getObjectKey(),
                document.getStatus(),
                document.getCreatedAt());
    }
}
