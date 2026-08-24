package com.devsecops.apisecuritylab.security;

public record UserPrincipal(Long userId, String username, String role) {
}
