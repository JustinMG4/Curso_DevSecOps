package com.securedocs.security;

import com.securedocs.config.AppProperties;
import com.securedocs.secret.VaultSecretService;
import com.securedocs.user.model.Role;
import com.securedocs.user.model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
    private final AppProperties properties;
    private final VaultSecretService vaultSecretService;

    public JwtService(AppProperties properties, VaultSecretService vaultSecretService) {
        this.properties = properties;
        this.vaultSecretService = vaultSecretService;
    }

    public String generateToken(User user) {
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(properties.jwt().ttlMinutes() * 60);
        return Jwts.builder()
                .issuer(properties.jwt().issuer())
                .subject(user.getUsername())
                .id(UUID.randomUUID().toString())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .claim("userId", user.getId())
                .claim("role", user.getRole().name())
                .signWith(signingKey(), Jwts.SIG.HS256)
                .compact();
    }

    public Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(signingKey())
                .requireIssuer(properties.jwt().issuer())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public long expiresInSeconds() {
        return properties.jwt().ttlMinutes() * 60;
    }

    public AuthenticatedUser toPrincipal(Claims claims) {
        Number userId = claims.get("userId", Number.class);
        Role role = Role.valueOf(claims.get("role", String.class));
        return new AuthenticatedUser(userId.longValue(), claims.getSubject(), role);
    }

    private SecretKey signingKey() {
        String secret = vaultSecretService.get("jwt", "signing-secret");
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }
}
