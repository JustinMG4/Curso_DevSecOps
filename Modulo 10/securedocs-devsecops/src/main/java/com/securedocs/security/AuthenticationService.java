package com.securedocs.security;

import com.securedocs.exception.ConflictException;
import com.securedocs.security.dto.LoginRequest;
import com.securedocs.security.dto.LoginResponse;
import com.securedocs.user.dto.RegisterUserRequest;
import com.securedocs.user.dto.UserResponse;
import com.securedocs.user.model.Role;
import com.securedocs.user.model.User;
import com.securedocs.user.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthenticationService {
    private static final Logger log = LoggerFactory.getLogger(AuthenticationService.class);

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthenticationService(AuthenticationManager authenticationManager, UserRepository userRepository,
                                 PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public UserResponse register(RegisterUserRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new ConflictException("Username already exists");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new ConflictException("Email already exists");
        }
        User user = userRepository.save(new User(
                request.username(), request.email(), passwordEncoder.encode(request.password()), Role.USER));
        return new UserResponse(user.getId(), user.getUsername(), user.getEmail(), user.getRole());
    }

    public LoginResponse login(LoginRequest request) {
        // TODO-EVAL-RATE-LIMIT: this controlled evaluation branch intentionally has no login throttling or lockout.
        var auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        User user = (User) auth.getPrincipal();
        log.info("event=AUTHENTICATION_SUCCESS actor={} result=OK", user.getId());
        return new LoginResponse(jwtService.generateToken(user), "Bearer", jwtService.expiresInSeconds());
    }
}
