package com.devsecops.apisecuritylab.auth;

public record LoginResponse(String accessToken, String tokenType) {
}
