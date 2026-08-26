package com.securebank.auth.application;

import com.securebank.auth.api.dto.*;
import com.securebank.common.exception.domain.OtpInvalidException;
import com.securebank.config.OtpProperties;
import com.securebank.user.infrastructure.AppUser;
import com.securebank.user.infrastructure.AppUserRepository;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OtpService {
    private static final Logger log = LoggerFactory.getLogger(OtpService.class);
    private final Map<String, OtpEntry> otps = new ConcurrentHashMap<>();
    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final OtpProperties properties;
    private final SecureRandom random = new SecureRandom();

    public OtpService(AppUserRepository users, PasswordEncoder passwordEncoder, OtpProperties properties) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.properties = properties;
    }

    public OtpResponse requestOtp(OtpRequest request) {
        users.findByUsername(request.username()).orElseThrow(() -> new OtpInvalidException("Unknown user"));
        String otp = String.format("%06d", random.nextInt(1_000_000));
        otps.put(request.username(), new OtpEntry(otp, Instant.now().plus(properties.ttl())));
        log.info("OTP_REQUEST username={} status=GENERATED_LAB_VISIBLE", request.username());
        return new OtpResponse(request.username(), otp, "OTP visible only in lab profile");
    }

    @Transactional
    public ResetPasswordResponse resetPassword(ResetPasswordRequest request) {
        // TODO-WED-04: El OTP puede reutilizarse. Debe convertirse en un valor de un solo uso.
        OtpEntry entry = otps.get(request.username());
        if (entry == null || entry.expiresAt().isBefore(Instant.now()) || !entry.value().equals(request.otp())) {
            throw new OtpInvalidException("Invalid or expired OTP");
        }
        log.info("OTP_VERIFY username={} status=ACCEPTED_REUSABLE_VULNERABLE", request.username());
        AppUser user = users.findByUsername(request.username()).orElseThrow(() -> new OtpInvalidException("Unknown user"));
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        return new ResetPasswordResponse(request.username(), "PASSWORD_RESET");
    }

    private record OtpEntry(String value, Instant expiresAt) {}
}
