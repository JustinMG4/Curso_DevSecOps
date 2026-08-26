package com.securebank.security.replay;

import java.time.Duration;
import java.util.Optional;

public interface TemporarySecurityStore {
    void put(String key, String value, Duration ttl);
    Optional<String> getAndDelete(String key);
    boolean setIfAbsent(String key, String value, Duration ttl);
}
