package com.securedocs.security.dto;

public record LoginResponse(String accessToken, String tokenType, long expiresInSeconds) {}
