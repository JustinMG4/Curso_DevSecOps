package com.securebank.auth.api.dto;
public record LoginResponse(String accessToken, String tokenType, long expiresInSeconds) {}
