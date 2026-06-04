package com.artemis.web;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Request/response payloads. Bean Validation annotations enforce input rules. */
public class Dtos {

    public record RegisterRequest(
            @NotBlank @Size(min = 3, max = 50) String username,
            @NotBlank @Size(min = 8, max = 100) String password) { }

    public record LoginRequest(
            @NotBlank String username,
            @NotBlank String password) { }

    public record AuthResponse(String token, String tokenType, String username, String role) { }

    public record AccountRequest(
            @NotBlank @Size(max = 100) String accountName,
            @Min(0) long balanceCents) { }

    public record AccountResponse(
            Long id, String owner, String accountName, long balanceCents, String sha256) { }
}
