package com.securebank.auth.api.dto;
import jakarta.validation.constraints.NotBlank;
public record OtpRequest(@NotBlank String username) {}
