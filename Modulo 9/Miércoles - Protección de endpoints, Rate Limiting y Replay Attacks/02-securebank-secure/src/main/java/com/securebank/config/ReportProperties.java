package com.securebank.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "securebank.reports")
public record ReportProperties(Duration simulatedDelay, int maxConcurrent, Duration maxWait) {
}
