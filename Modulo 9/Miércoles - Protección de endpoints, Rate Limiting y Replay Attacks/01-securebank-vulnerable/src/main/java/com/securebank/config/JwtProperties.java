package com.securebank.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "securebank.jwt")
public record JwtProperties(String issuer, String secret, Duration ttl) {
}
