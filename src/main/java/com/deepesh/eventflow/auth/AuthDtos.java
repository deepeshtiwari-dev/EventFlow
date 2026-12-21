package com.deepesh.eventflow.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthDtos {
    private AuthDtos() {}
    public record RegisterRequest(
            @NotBlank @Size(max = 80) String fullName,
            @Email @NotBlank @Size(max = 160) String email,
            @NotBlank @Size(min = 8, max = 72) String password) {}
    public record LoginRequest(@Email @NotBlank String email, @NotBlank String password) {}
    public record UserSummary(Long id, String fullName, String email, String role) {}
    public record AuthResponse(String accessToken, String tokenType, long expiresInMs, UserSummary user) {}
}
