package com.securedocs.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(Jwt jwt, Storage storage, Vault vault, Upload upload) {
    public record Jwt(String issuer, long ttlMinutes) {}
    public record Storage(String endpoint, String region, String bucket, boolean pathStyleAccess) {}
    public record Vault(
        String uri,
        String roleIdFile,
        String secretIdFile,
        String secretPrefix
    ) {}
    public record Upload(long maxBytes, List<String> allowedContentTypes) {}
}
