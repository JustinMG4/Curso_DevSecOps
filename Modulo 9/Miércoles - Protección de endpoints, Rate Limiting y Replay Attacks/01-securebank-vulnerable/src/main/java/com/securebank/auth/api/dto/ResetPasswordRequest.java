package com.securebank.auth.api.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public record ResetPasswordRequest(@NotBlank String username, @NotBlank String otp, @NotBlank @Size(min = 8) String newPassword) {}
