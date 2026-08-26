package com.securebank.security.replay;

import com.securebank.common.exception.domain.ReplayDetectedException;
import com.securebank.config.SecurityControlProperties;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ReplayProtectionService {
    private static final Logger log = LoggerFactory.getLogger(ReplayProtectionService.class);
    private final TemporarySecurityStore store;
    private final SecurityControlProperties properties;
    public ReplayProtectionService(TemporarySecurityStore store, SecurityControlProperties properties) { this.store = store; this.properties = properties; }
    public void verifyNonce(String nonce, String timestamp) {
        // FIX-WED-05: timestamp reciente + nonce registrado con SET IF ABSENT en Redis.
        if (nonce == null || nonce.isBlank() || timestamp == null || timestamp.isBlank()) {
            log.info("REPLAY_NONCE nonce={} status=REJECTED_MISSING_NONCE_OR_TIMESTAMP", nonce);
            throw new ReplayDetectedException("Nonce and timestamp are required");
        }
        Instant requestTime;
        try {
            requestTime = Instant.parse(timestamp);
        } catch (DateTimeParseException ex) {
            log.info("REPLAY_NONCE nonce={} status=REJECTED_INVALID_TIMESTAMP", nonce);
            throw ex;
        }
        if (requestTime.isBefore(Instant.now().minus(properties.replay().maxRequestAge()))) {
            log.info("REPLAY_NONCE nonce={} status=REJECTED_OLD_TIMESTAMP", nonce);
            throw new ReplayDetectedException("Request timestamp is too old");
        }
        boolean stored = store.setIfAbsent("securebank:nonce:" + nonce, "used", properties.replay().maxRequestAge());
        if (!stored) {
            log.info("REPLAY_NONCE nonce={} status=REJECTED_REUSED", nonce);
            throw new ReplayDetectedException("Nonce was already used");
        }
        log.info("REPLAY_NONCE nonce={} status=ACCEPTED_STORED_REDIS", nonce);
    }
}
