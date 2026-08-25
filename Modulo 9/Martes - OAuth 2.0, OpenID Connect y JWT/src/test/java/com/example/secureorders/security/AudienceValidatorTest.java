package com.example.secureorders.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;

class AudienceValidatorTest {
    private final AudienceValidator validator = new AudienceValidator(JwtValidationConfig.AUDIENCE);

    @Test
    void acceptsExpectedAudience() {
        assertThat(validator.validate(jwt(List.of("secure-orders-api"))).hasErrors()).isFalse();
    }

    @Test
    void rejectsWrongAudience() {
        assertThat(validator.validate(jwt(List.of("postman-pkce"))).hasErrors()).isTrue();
    }

    private Jwt jwt(List<String> audience) {
        Instant now = Instant.now();
        return new Jwt(
                "token",
                now,
                now.plusSeconds(300),
                Map.of("alg", "RS256"),
                Map.of("sub", "alice", "aud", audience, "scope", "orders.read")
        );
    }
}
