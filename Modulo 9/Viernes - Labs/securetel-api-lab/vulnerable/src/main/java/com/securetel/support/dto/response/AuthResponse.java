package com.securetel.support.dto.response;

public record AuthResponse(String accessToken, String tokenType, long expiresIn) {
}
