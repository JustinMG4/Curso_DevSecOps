package com.securebank.auth.application;

import com.securebank.auth.api.dto.*;
import com.securebank.common.exception.domain.OtpInvalidException;
import com.securebank.config.OtpProperties;
import com.securebank.security.ratelimit.RateLimitService;
import com.securebank.security.replay.TemporarySecurityStore;
import com.securebank.user.infrastructure.AppUser;
import com.securebank.user.infrastructure.AppUserRepository;
import java.security.SecureRandom;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OtpService {
    private static final Logger log = LoggerFactory.getLogger(OtpService.class);
    private final TemporarySecurityStore store;
    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final OtpProperties properties;
    private final RateLimitService rateLimitService;
    private final SecureRandom random = new SecureRandom();

    public OtpService(AppUserRepository users, PasswordEncoder passwordEncoder, OtpProperties properties, TemporarySecurityStore store, RateLimitService rateLimitService) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.properties = properties;
        this.store = store;
        this.rateLimitService = rateLimitService;
    }

    public OtpResponse requestOtp(OtpRequest request) {
        users.findByUsername(request.username()).orElseThrow(() -> new OtpInvalidException("Unknown user"));
        rateLimitService.checkOtp(request.username());
        String otp = String.format("%06d", random.nextInt(1_000_000));
        store.put(key(request.username()), otp, properties.ttl());
        log.info("OTP_REQUEST username={} status=GENERATED_STORED_REDIS", request.username());
        return new OtpResponse(request.username(), otp, "OTP visible only in lab profile");
    }

    @Transactional
    public ResetPasswordResponse resetPassword(ResetPasswordRequest request) {
        // FIX-WED-04: Redis consume el OTP con getAndDelete para hacerlo single-use.
        String otp = store.getAndDelete(key(request.username())).orElseThrow(() -> {
            log.info("OTP_VERIFY username={} status=REJECTED_INVALID_OR_EXPIRED", request.username());
            return new OtpInvalidException("Invalid or expired OTP");
        });
        if (!otp.equals(request.otp())) {
            log.info("OTP_VERIFY username={} status=REJECTED_INVALID_OR_EXPIRED", request.username());
            throw new OtpInvalidException("Invalid or expired OTP");
        }
        log.info("OTP_CONSUMED username={} status=ACCEPTED_SINGLE_USE", request.username());
        AppUser user = users.findByUsername(request.username()).orElseThrow(() -> new OtpInvalidException("Unknown user"));
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        return new ResetPasswordResponse(request.username(), "PASSWORD_RESET");
    }

    private String key(String username) { return "securebank:otp:" + username; }
}
