package com.securebank.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "securebank.security")
public record SecurityControlProperties(RateLimit loginRateLimit, RateLimit otpRateLimit, Replay replay) {
    public record RateLimit(long capacity, Duration duration) {}
    public record Replay(Duration maxRequestAge) {}
}
