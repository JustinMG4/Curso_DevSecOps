package com.securebank.auth.application;

import com.securebank.auth.api.dto.LoginRequest;
import com.securebank.auth.api.dto.LoginResponse;
import com.securebank.common.exception.domain.InvalidCredentialsException;
import com.securebank.config.JwtProperties;
import com.securebank.security.ratelimit.RateLimitService;
import com.securebank.user.infrastructure.AppUser;
import com.securebank.user.infrastructure.AppUserRepository;
import java.time.Instant;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final JwtProperties jwtProperties;
    private final RateLimitService rateLimitService;

    public AuthService(AppUserRepository users, PasswordEncoder passwordEncoder, JwtEncoder jwtEncoder, JwtProperties jwtProperties, RateLimitService rateLimitService) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
        this.jwtProperties = jwtProperties;
        this.rateLimitService = rateLimitService;
    }

    public LoginResponse login(LoginRequest request, String clientIp) {
        rateLimitService.checkLogin(clientIp);
        AppUser user = users.findByUsername(request.username()).orElseThrow(() -> new InvalidCredentialsException("Invalid credentials"));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException("Invalid credentials");
        }
        Instant now = Instant.now();
        Instant expiresAt = now.plus(jwtProperties.ttl());
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(jwtProperties.issuer()).subject(user.getUsername()).issuedAt(now).expiresAt(expiresAt)
                .id(UUID.randomUUID().toString()).claim("scope", user.getScopes()).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        return new LoginResponse(token, "Bearer", jwtProperties.ttl().toSeconds());
    }
}
