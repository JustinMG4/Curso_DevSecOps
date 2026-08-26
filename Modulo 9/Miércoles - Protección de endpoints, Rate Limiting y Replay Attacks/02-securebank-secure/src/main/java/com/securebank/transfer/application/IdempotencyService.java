package com.securebank.transfer.application;

import com.securebank.common.exception.domain.ReplayDetectedException;
import com.securebank.transfer.api.dto.TransferRequest;
import com.securebank.transfer.domain.IdempotencyRecord;
import com.securebank.transfer.infrastructure.IdempotencyRecordRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class IdempotencyService {
    private static final Logger log = LoggerFactory.getLogger(IdempotencyService.class);
    private final IdempotencyRecordRepository records;
    public IdempotencyService(IdempotencyRecordRepository records) { this.records = records; }
    public Optional<IdempotencyRecord> existing(String key, TransferRequest request) {
        if (key == null || key.isBlank()) throw new ReplayDetectedException("Idempotency-Key is required");
        Optional<IdempotencyRecord> existing = records.findByIdempotencyKey(key);
        existing.ifPresent(record -> {
            if (!record.getFingerprint().equals(fingerprint(request))) {
                log.info("IDEMPOTENCY key={} status=CONFLICT_DIFFERENT_FINGERPRINT", key);
                throw new ReplayDetectedException("Same Idempotency-Key cannot be used with a different request body");
            }
            log.info("IDEMPOTENCY key={} status=REPLAY_RETURN_EXISTING transactionId={}", key, record.getTransactionId());
        });
        if (existing.isEmpty()) log.info("IDEMPOTENCY key={} status=NEW action=EXECUTE_TRANSFER", key);
        return existing;
    }
    public IdempotencyRecord save(String key, TransferRequest request, String transactionId) {
        IdempotencyRecord record = records.save(new IdempotencyRecord(key, fingerprint(request), transactionId, Instant.now()));
        log.info("IDEMPOTENCY key={} status=SAVED transactionId={}", key, transactionId);
        return record;
    }
    private String fingerprint(TransferRequest request) {
        String canonical = request.sourceAccount() + "|" + request.destinationAccount() + "|" + request.amount().stripTrailingZeros().toPlainString();
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(canonical.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 unavailable", ex);
        }
    }
}
