package com.securedocs.user.dto;

import com.securedocs.user.model.Role;

public record UserResponse(Long id, String username, String email, Role role) {}
