package com.securetel.support.service.interfaces;

import com.securetel.support.dto.request.LoginRequest;
import com.securetel.support.dto.response.AuthResponse;

public interface AuthService {
    AuthResponse login(LoginRequest request);
}
