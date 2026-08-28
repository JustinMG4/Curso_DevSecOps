package com.securetel.support.service.impl;

import com.securetel.support.dto.request.LoginRequest;
import com.securetel.support.dto.response.AuthResponse;
import com.securetel.support.entity.User;
import com.securetel.support.security.jwt.JwtService;
import com.securetel.support.service.interfaces.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Override
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        User user = (User) authentication.getPrincipal();
        log.info("LOGIN_SUCCESS username={}", user.getUsername());
        return new AuthResponse(jwtService.generateToken(user), "Bearer", jwtService.expirationSeconds());
    }
}
