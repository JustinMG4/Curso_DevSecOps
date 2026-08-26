package com.securebank.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "securebank.otp")
public record OtpProperties(Duration ttl) {
}
