package com.securebank.security.ratelimit;

import com.securebank.common.exception.domain.RateLimitExceededException;
import com.securebank.config.SecurityControlProperties;
import io.github.bucket4j.Bucket;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class RateLimitService {
    private static final Logger log = LoggerFactory.getLogger(RateLimitService.class);
    private final SecurityControlProperties properties;
    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    public RateLimitService(SecurityControlProperties properties) { this.properties = properties; }

    public void checkLogin(String clientIp) {
        // FIX-WED-01: Bucket4j Token Bucket limita login a 5 intentos/minuto/IP.
        check("login:" + clientIp, properties.loginRateLimit(), "Too many login attempts");
    }

    public void checkOtp(String username) {
        check("otp:" + username, properties.otpRateLimit(), "Too many OTP requests");
    }

    private void check(String key, SecurityControlProperties.RateLimit limit, String message) {
        Bucket bucket = buckets.computeIfAbsent(key, ignored -> Bucket.builder().addLimit(l -> l.capacity(limit.capacity()).refillGreedy(limit.capacity(), limit.duration())).build());
        boolean allowed = bucket.tryConsume(1);
        log.info("RATE_LIMIT key={} allowed={} remaining={}", key, allowed, bucket.getAvailableTokens());
        if (!allowed) throw new RateLimitExceededException(message);
    }
}
