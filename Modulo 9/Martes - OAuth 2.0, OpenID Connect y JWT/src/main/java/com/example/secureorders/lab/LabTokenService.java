package com.example.secureorders.lab;

import com.example.secureorders.security.JwtValidationConfig;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.context.annotation.Profile;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
@Profile("lab")
public class LabTokenService {
    private final JwtEncoder jwtEncoder;

    public LabTokenService(JwtEncoder jwtEncoder) {
        this.jwtEncoder = jwtEncoder;
    }

    public Map<String, String> allTokens() {
        return Map.of(
                "valid", token("alice", List.of(JwtValidationConfig.AUDIENCE), "orders.read orders.write orders.cancel", 30),
                "wrong-audience", token("alice", List.of("otra-api"), "orders.read orders.write", 30),
                "missing-read-scope", token("alice", List.of(JwtValidationConfig.AUDIENCE), "orders.write orders.cancel", 30),
                "missing-write-scope", token("alice", List.of(JwtValidationConfig.AUDIENCE), "orders.read orders.cancel", 30),
                "cancel-scope", token("alice", List.of(JwtValidationConfig.AUDIENCE), "orders.cancel", 30),
                "expired", token("alice", List.of(JwtValidationConfig.AUDIENCE), "orders.read", -30)
        );
    }

    private String token(String subject, List<String> audience, String scope, long lifetimeMinutes) {
        Instant now = Instant.now();
        Instant issuedAt = lifetimeMinutes < 0 ? now.minusSeconds(3600) : now;
        Instant expiresAt = now.plusSeconds(lifetimeMinutes * 60);
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(JwtValidationConfig.ISSUER)
                .subject(subject)
                .audience(audience)
                .issuedAt(issuedAt)
                .notBefore(issuedAt)
                .expiresAt(expiresAt)
                .id(UUID.randomUUID().toString())
                .claim("scope", scope)
                .build();
        JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
